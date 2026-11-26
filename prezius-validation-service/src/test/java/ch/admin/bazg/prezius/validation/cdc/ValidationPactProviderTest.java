package ch.admin.bazg.prezius.validation.cdc;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.AllowOverridePactUrl;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetLastEditedEntitiesQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetFileCountPort;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetPositionPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteFormalExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteMaterialExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeletePositionContextPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteValidationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetFormalExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetMaterialExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetValidationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StoreComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StoreFormalExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StorePositionContextPort;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import ch.admin.bit.jeap.security.test.jws.JwsBuilder;
import ch.admin.bit.jeap.security.test.resource.configuration.JeapOAuth2IntegrationTestResourceConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ch.admin.bazg.prezius.validation.common.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.validation.common.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.validation.common.mocks.MockProfiles.MOCK_NOTIFICATION;
import static ch.admin.bazg.prezius.validation.common.mocks.MockProfiles.MOCK_RESTCLIENT;
import static ch.admin.bazg.prezius.validation.common.mocks.MockProfiles.TEST;
import static ch.admin.bazg.prezius.validation.domain.ExamStatus.CONFORM;
import static org.mockito.Mockito.when;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = {
                "jeap.security.oauth2.resourceserver.authorization-server.issuer=" + JwsBuilder.DEFAULT_ISSUER,
                "jeap.security.oauth2.resourceserver.authorization-server.jwk-set-uri=http://localhost:8081/prezius-validation/.well-known/jwks.json"
        }
)
@Import({JeapOAuth2IntegrationTestResourceConfiguration.class})
@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_RESTCLIENT, MOCK_JEAPRESTCLIENT, MOCK_NOTIFICATION})
@Provider("bazg-prezius-validation-scs")
@PactBroker(providerBranch = "master")
@AllowOverridePactUrl // Allow externally specified pact url to override other consumer version selectors.
@TestExecutionListeners(value = {TrustStorePropertyListener.class}, mergeMode = TestExecutionListeners.MergeMode.MERGE_WITH_DEFAULTS)
class ValidationPactProviderTest {

    private static final String ORDER_BUSINESS_ID = "orderBusinessId";
    private static final UUID ORDER_ID = UUID.fromString("45e23c27-3b64-4baa-8b5b-00273adf45c4");
    private static final UUID POSITION_UUID = UUID.fromString("f73a4b96-e131-4762-9e4b-1184dd8dfb14");

    @MockitoBean
    private GetFormalExamPort getFormalExamPort;
    @MockitoBean
    private GetMaterialExamPort getMaterialExamPort;
    @MockitoBean
    private GetValidationPort getValidationPort;
    @MockitoBean
    private GetPositionContextPort getPositionContextPort;
    @MockitoBean
    private GetComplaintPort getComplaintPort;
    @MockitoBean
    private GetFileCountPort getFileCountPort;
    @MockitoBean
    private GetOrderPort getOrderPort;
    @MockitoBean
    private GetPositionPort getPositionPort;
    @MockitoBean
    private GetLastEditedEntitiesQuery getLastEditedEntitiesQuery;
    @MockitoBean @SuppressWarnings("unused")
    private DeleteFormalExamPort ignoreDeleteFormalExamPort;
    @MockitoBean @SuppressWarnings("unused")
    private DeleteMaterialExamPort ignoreDeleteMaterialExamPort;
    @MockitoBean @SuppressWarnings("unused")
    private DeleteValidationPort ignoreDeleteValidationPort;
    @MockitoBean @SuppressWarnings("unused")
    private DeleteComplaintPort ignoreDeleteComplaintPort;
    @MockitoBean @SuppressWarnings("unused")
    private DeletePositionContextPort ignoreDeletePositionContextPort;
    @MockitoBean @SuppressWarnings("unused")
    private StorePositionContextPort ignoreStorePositionContextPort;
    @MockitoBean @SuppressWarnings("unused")
    private StoreFormalExamPort storeFormalExamPort;
    @MockitoBean @SuppressWarnings("unused")
    private StoreComplaintPort storeComplaintPort;

    private final FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    private final MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();
    private final ValidationGenerator validationGenerator = new ValidationGenerator();
    private final ComplaintGenerator complaintGenerator = new ComplaintGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();


    @BeforeEach
    void setUp(final PactVerificationContext context) {
        // If there are no pacts there will be no context.
        if (context != null) {
            context.setTarget(new HttpTestTarget("localhost", 8081, "/"));
        }
    }

    // This will verify this provider against all the pacts defined in the pact broker for this provider
    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void testPacts(final PactVerificationContext context) {
        // If there are no pacts there will be no context.
        if (context != null) {
            context.verifyInteraction();
        }
    }

    @State("A validation with status CONFORM and positionId f73a4b96-e131-4762-9e4b-1184dd8dfb14 exists for order with id orderBusinessId")
    @SuppressWarnings("unused")
    void getValidationForOrder() {
        final Validation validation = validationGenerator.generate(e -> e
                                                                           .positionContext(positionContextGenerator.generate(pc -> pc
                                                                                                                                      .positionId(POSITION_UUID)
                                                                                                                                      .orderId(ORDER_ID)
                                                                                                                                      .orderBusinessId(ORDER_BUSINESS_ID)
                                                                                                                             ))
                                                                           .status(CONFORM)
                                                                  );
        when(getOrderPort.getById(ORDER_ID)).thenReturn(generateOrder());
        when(this.getValidationPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(validation));
        when(getPositionContextPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(validation.getPositionContext()));
        when(getPositionContextPort.findAllByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(List.of(validation.getPositionContext()));
        when(getPositionContextPort.findControlOfficeByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(Optional.of(ControlOffice.BASC));
    }

    @State("A formalexams with status CONFORM and positionId f73a4b96-e131-4762-9e4b-1184dd8dfb14 exists for order with id orderBusinessId")
    @SuppressWarnings("unused")
    void getFormalExamsByOrderId() {
        final FormalExam formalExam = formalExamGenerator.generate(e -> e
                                                                           .positionContext(positionContextGenerator.generate(pc -> pc
                                                                                                                                      .positionId(POSITION_UUID)
                                                                                                                                      .orderId(ORDER_ID)
                                                                                                                                      .orderBusinessId(ORDER_BUSINESS_ID)
                                                                                                                             ))
                                                                           .status(CONFORM)
                                                                  );
        when(getOrderPort.getById(ORDER_ID)).thenReturn(generateOrder());
        when(getFormalExamPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(formalExam));
        when(getPositionContextPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(formalExam.getPositionContext()));
        when(getPositionContextPort.findAllByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(List.of(formalExam.getPositionContext()));
        when(getPositionContextPort.findControlOfficeByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(Optional.of(ControlOffice.BASC));
    }

    @State("A materialExam with status CONFORM and positionId f73a4b96-e131-4762-9e4b-1184dd8dfb14 exists for order with id orderBusinessId")
    @SuppressWarnings("unused")
    void getMaterialExamsByOrderId() {
        final MaterialExam materialExam = materialExamGenerator.generate(e -> e
                                                                                 .positionContext(positionContextGenerator.generate(pc -> pc
                                                                                                                                            .positionId(POSITION_UUID)
                                                                                                                                            .orderId(ORDER_ID)
                                                                                                                                            .orderBusinessId(ORDER_BUSINESS_ID)
                                                                                                                                   ))
                                                                                 .status(CONFORM)
                                                                        );
        when(getOrderPort.getById(ORDER_ID)).thenReturn(generateOrder());
        when(getMaterialExamPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(materialExam));
        when(getPositionContextPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(materialExam.getPositionContext()));
        when(getPositionContextPort.findAllByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(List.of(materialExam.getPositionContext()));
        when(getPositionContextPort.findControlOfficeByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(Optional.of(ControlOffice.BASC));
    }

    @State("A complaint with all exams and validations in status CONFORM and positionId f73a4b96-e131-4762-9e4b-1184dd8dfb14 exists for order with id orderBusinessId")
    @SuppressWarnings("unused")
    void getComplaintsByPositionIdAndOrderId() {
        final PositionContext positionContext = positionContextGenerator.generate(pc -> pc.positionId(POSITION_UUID).orderId(ORDER_ID).orderBusinessId(ORDER_BUSINESS_ID));
        final Complaint complaint = complaintGenerator.generate(e -> e
                                                                        .positionContext(positionContext)
                                                                        .immediateCompliance(true)
                                                                        .contestedPieceCount(null)
                                                                        .contestedBatchCount(null)
                                                               );
        final Validation validation = validationGenerator.generate(e -> e
                                                                           .positionContext(positionContext)
                                                                           .status(CONFORM)
                                                                  );
        final FormalExam formalExam = formalExamGenerator.generate(e -> e
                                                                           .positionContext(positionContext)
                                                                           .status(CONFORM)
                                                                  );
        final MaterialExam materialExam = materialExamGenerator.generate(e -> e
                                                                                 .positionContext(positionContext)
                                                                                 .status(CONFORM)
                                                                        );
        positionContext.updateComplaint(complaint);
        positionContext.updateValidation(validation);
        positionContext.updateFormalExam(formalExam);
        positionContext.updateMaterialExam(materialExam);
        when(getOrderPort.getById(ORDER_ID)).thenReturn(generateOrder());
        when(getComplaintPort.findAllByOrderIdsInAndImmediateCompliance(List.of(ORDER_ID), false)).thenReturn(List.of(complaint));
        when(this.getPositionContextPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(positionContext));
        when(this.getPositionContextPort.findAllByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(List.of(positionContext));
        when(getPositionContextPort.findControlOfficeByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(Optional.of(ControlOffice.BASC));
        when(getMaterialExamPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(materialExam));
        when(getFormalExamPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(formalExam));
        when(this.getValidationPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(validation));
        when(this.getFileCountPort.getFileCountForPosition(POSITION_UUID)).thenReturn(0);
    }

    @State("A complaint exists for order with id orderBusinessId")
    @SuppressWarnings("unused")
    void getComplaintsByOrderId() {
        final Complaint complaint = complaintGenerator.generate(e -> e);
        final var positionContext = positionContextGenerator.generate(pc -> pc
                                                                              .orderBusinessId(ORDER_BUSINESS_ID)
                                                                              .orderId(ORDER_ID)
                                                                              .positionId(POSITION_UUID)
                                                                              .complaint(complaint)
                                                                     );
        when(getPositionContextPort.findAllByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(List.of(positionContext));
        when(getPositionContextPort.findControlOfficeByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(Optional.of(ControlOffice.BASC));
        when(getPositionContextPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(positionContext));
        when(getOrderPort.getById(ORDER_ID)).thenReturn(generateOrder());
        final MaterialExam materialExam = materialExamGenerator.generate(e -> e.positionContext(positionContext));
        when(getMaterialExamPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(materialExam));
        final FormalExam formalExam = formalExamGenerator.generate(e -> e.positionContext(positionContext));
        when(getFormalExamPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(formalExam));
        final Validation validation = validationGenerator.generate(e -> e.positionContext(positionContext));
        when(this.getValidationPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(validation));
        when(this.getFileCountPort.getFileCountForPosition(POSITION_UUID)).thenReturn(0);
    }

    @State("A complaint with the positionId f73a4b96-e131-4762-9e4b-1184dd8dfb14 exists for order with id orderBusinessId")
    @SuppressWarnings("unused")
    void getComplaintsWithPositionIdByOrderId() {
        final var positionContext = positionContextGenerator.generate(pc -> pc
                                                                              .positionId(POSITION_UUID)
                                                                              .orderId(ORDER_ID)
                                                                              .orderBusinessId(ORDER_BUSINESS_ID)
                                                                              .complaint(complaintGenerator.generate())
                                                                     );
        when(getPositionContextPort.findAllByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(List.of(positionContext));
        when(getPositionContextPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(positionContext));
        final MaterialExam materialExam = materialExamGenerator.generate(e -> e.positionContext(positionContext));
        when(getMaterialExamPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(materialExam));
        final FormalExam formalExam = formalExamGenerator.generate(e -> e.positionContext(positionContext));
        when(getFormalExamPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(formalExam));
        final Validation validation = validationGenerator.generate(e -> e.positionContext(positionContext));
        when(this.getValidationPort.findAllByOrderId(ORDER_ID)).thenReturn(List.of(validation));
    }

    @State("Audit validation information for order 'orderBusinessId' exists")
    @SuppressWarnings("unused")
    void initStateAuditValidationInformationExist() {
        final FormalExam formalExam = formalExamGenerator.generate(fe ->
                                                                           fe.auditMetadata(new AuditMetadata(
                                                                                   UserAuditMetadata.ofUser("John", "Doe"),
                                                                                   LocalDateTime.of(2024, 3, 9, 9, 0, 0)
                                                                           )));
        final MaterialExam materialExam = materialExamGenerator.generate(me -> me
                                                                                 .auditMetadata(new AuditMetadata(
                                                                                         UserAuditMetadata.ofUser("Max", "Mustermann"),
                                                                                         LocalDateTime.of(2024, 3, 9, 9, 30, 0)
                                                                                 ))
                                                                        );
        final Validation validation = validationGenerator.generate(vd -> vd
                                                                           .auditMetadata(new AuditMetadata(
                                                                                   UserAuditMetadata.ofSystem(),
                                                                                   LocalDateTime.of(2024, 3, 9, 10, 10, 0)
                                                                           ))
                                                                  );
        final Complaint complaint = complaintGenerator.generate(cp -> cp
                                                                        .auditMetadata(new AuditMetadata(
                                                                                UserAuditMetadata.ofUser("Any", "Other"),
                                                                                LocalDateTime.of(2024, 3, 9, 11, 20, 0)
                                                                        ))
                                                               );
        when(getLastEditedEntitiesQuery.get(ORDER_BUSINESS_ID)).thenReturn(new GetLastEditedEntitiesQuery.LastModifiedEntitiesOutput(
                formalExam, materialExam, validation, complaint
        ));
        when(getLastEditedEntitiesQuery.get(ORDER_ID)).thenReturn(new GetLastEditedEntitiesQuery.LastModifiedEntitiesOutput(
                formalExam, materialExam, validation, complaint
        ));
    }

    private static Order generateOrder() {
        return Order.builder()
                    .orderBusinessId(ORDER_BUSINESS_ID)
                    .orderId(ORDER_ID)
                    .positions(List.of(Position.builder().id(POSITION_UUID).build()))
                    .build();
    }
}

package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.common.audit.AuditingConfig;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.validation.common.ITPersistenceBase;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Import(AuditingConfig.class)
class PositionContextJpaAdapterIT extends ITPersistenceBase {

    private final PositionContextJpaAdapter adapterUnderTest;
    private final PositionContextRepository positionContextRepository;
    private final FormalExamRepository formalExamRepository;
    private final MaterialExamRepository materialExamRepository;
    private final ValidationRepository validationRepository;
    private final ComplaintRepository complaintRepository;
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();
    private final FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    private final MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();
    private final ValidationGenerator validationGenerator = new ValidationGenerator();
    private final ComplaintGenerator complaintGenerator = new ComplaintGenerator();

    @Test
    void storeNew_whenIdDoesNotExist_thenCreatePositionContextWithSubentities() {
        final var newFormalExam = formalExamGenerator.generate();
        final var newMaterialExam = materialExamGenerator.generate();
        final var newValidation = validationGenerator.generate();
        final var positionContext = positionContextGenerator.generate(pc -> pc
                .formalExam(newFormalExam)
                .materialExam(newMaterialExam)
                .validation(newValidation)
        );

        final var result = adapterUnderTest.store(positionContext);

        final var foundPositionContext = positionContextRepository.findById(positionContext.getPositionId());
        assertThat(foundPositionContext).isPresent();
        assertThat(foundPositionContext.get().getPositionId()).usingRecursiveComparison().isEqualTo(positionContext.getPositionId());
        assertThat(result.getPositionId()).usingRecursiveComparison().isEqualTo(positionContext.getPositionId());
        assertThat(foundPositionContext.get().getFormalExam().getId()).isEqualTo(newFormalExam.getId());
        assertThat(foundPositionContext.get().getMaterialExam().getId()).isEqualTo(newMaterialExam.getId());
        assertThat(foundPositionContext.get().getValidation().getId()).isEqualTo(newValidation.getId());

        assertThat(formalExamRepository.count()).isEqualTo(1);
        final var foundFormalExam = formalExamRepository.findById(newFormalExam.getId()).orElseThrow();
        assertThat(foundFormalExam.getPositionContext().getPositionId()).isEqualTo(foundPositionContext.get().getPositionId());

        assertThat(materialExamRepository.count()).isEqualTo(1);
        final var foundMaterialExam = materialExamRepository.findById(newMaterialExam.getId()).orElseThrow();
        assertThat(foundMaterialExam.getPositionContext().getPositionId()).isEqualTo(foundPositionContext.get().getPositionId());

        assertThat(validationRepository.count()).isEqualTo(1);
        final var foundValidation = validationRepository.findById(newValidation.getId()).orElseThrow();
        assertThat(foundValidation.getPositionContext().getPositionId()).isEqualTo(foundPositionContext.get().getPositionId());

        assertThat(complaintRepository.count()).isZero();
    }

    @Test
    void store_whenIdDoesExistAndContainsSubEntities_thenAddSubEntitiesToExistingPositionContext() {
        final var positionId = UUID.randomUUID();
        final var storedPositionContext = this.storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .complaint(null))
        );
        final var newComplaint = complaintGenerator.generate(e -> e.positionContext(storedPositionContext));
        storedPositionContext.updateComplaint(newComplaint);

        adapterUnderTest.store(storedPositionContext);

        final var foundPositionContext = positionContextRepository.findById(positionId);
        assertThat(foundPositionContext).isPresent();
        assertThat(foundPositionContext.get()).usingRecursiveComparison().isEqualTo(storedPositionContext);
        assertThat(foundPositionContext.get().getFormalExam()).isNotNull();
        assertThat(foundPositionContext.get().getMaterialExam()).isNotNull();
        assertThat(foundPositionContext.get().getValidation()).isNotNull();
        assertThat(foundPositionContext.get().getComplaint()).isNotNull();
        assertThat(foundPositionContext.get().getComplaint().getId()).isEqualTo(newComplaint.getId());

        assertThat(formalExamRepository.count()).isEqualTo(1);
        assertThat(materialExamRepository.count()).isEqualTo(1);
        assertThat(validationRepository.count()).isEqualTo(1);

        assertThat(complaintRepository.count()).isEqualTo(1);
        final var foundComplaint = complaintRepository.findById(newComplaint.getId()).orElseThrow();
        assertThat(foundComplaint.getPositionContext().getPositionId()).isEqualTo(foundPositionContext.get().getPositionId());
    }

    @Test
    void delete_whenPositionContextExist_thenDelete() {
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate());

        adapterUnderTest.delete(storedPositionContext.getPositionId());

        assertThat(positionContextRepository.findById(storedPositionContext.getPositionId())).isEmpty();
        assertThat(positionContextRepository.findAll()).isEmpty();
    }

    @Test
    void delete_whenPositionContextDoesNotExist_thenDoNothing() {
        adapterUnderTest.delete(UUID.randomUUID());

        assertThat(positionContextRepository.count()).isZero();
    }

    @Test
    void findByPositionId_whenExists_thenReturn() {
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate());

        final var found = adapterUnderTest.findByPositionId(storedPositionContext.getPositionId());

        assertThat(found).isPresent();
        assertThat(found.get()).usingRecursiveComparison().isEqualTo(storedPositionContext);
    }

    @Test
    void findByPositionId_whenDoesNotExist_thenReturnEmpty() {
        final var found = adapterUnderTest.findByPositionId(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findControlOfficeByOrderBusinessId_whenMultiplePositionContextExistWithSameOffice_thenReturn() {
        final var expectedControlOffice = ControlOffice.CFEC;
        final var orderBusinessId = "ORDER_1";
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderBusinessId("OTHER")
                .controlOffice(ControlOffice.GDPC)
        ));
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderBusinessId(orderBusinessId)
                .controlOffice(expectedControlOffice)));
        storageHelper.store(positionContextGenerator.generate(p -> p
                .positionId(UUID.randomUUID())
                .orderBusinessId(orderBusinessId)
                .controlOffice(expectedControlOffice)));

        final var result = adapterUnderTest.findControlOfficeByOrderBusinessId(orderBusinessId);

        assertThat(result)
                .isPresent()
                .contains(expectedControlOffice);
    }

    @Test
    void findAllByOrderId_whenMultiplePositionContextExist_thenReturnAll() {
        final var orderId = UUID.randomUUID();
        final var positionContext1 = storageHelper.store(positionContextGenerator.generate(p -> p.orderId(orderId)));
        final var positionContext2 = storageHelper.store(positionContextGenerator.generate(p -> p.orderId(orderId)));
        final var positionContextOtherOrder = storageHelper.store(positionContextGenerator.generate(p -> p.orderId(UUID.randomUUID())));

        final var result = adapterUnderTest.findAllByOrderId(orderId);

        assertThat(result)
                .hasSize(2)
                .contains(positionContext1, positionContext2)
                .doesNotContain(positionContextOtherOrder);
    }

    @Test
    void findAllByOrderBusinessId_whenMultiplePositionContextExist_thenReturnAll() {
        final var orderBusinessId = "oid";
        final var positionContext1 = storageHelper.store(positionContextGenerator.generate(p -> p.orderBusinessId(orderBusinessId)));
        final var positionContext2 = storageHelper.store(positionContextGenerator.generate(p -> p.orderBusinessId(orderBusinessId)));
        final var positionContextOtherOrder = storageHelper.store(positionContextGenerator.generate(p -> p.orderId(UUID.randomUUID())));

        final var result = adapterUnderTest.findAllByOrderBusinessId(orderBusinessId);

        assertThat(result)
                .hasSize(2)
                .contains(positionContext1, positionContext2)
                .doesNotContain(positionContextOtherOrder);
    }

}
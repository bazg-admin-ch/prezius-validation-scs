package ch.admin.bazg.prezius.validation.application.service;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PositionContextAccessibilityServiceTest {

    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();
    @Mock
    private GetPositionContextPort getPositionContextPort;

    @InjectMocks
    private PositionContextAccessibilityService serviceUnderTest;

    @Test
    void getAccessiblePositionContexts_whenListContainsOrderOfNotAllowedOffice_thenFilterThemOut() {
        final var orderId1 = UUID.randomUUID();
        final var positionContext1 = positionContextGenerator.generate(pc -> pc.controlOffice(ControlOffice.BASC));
        final var positionContext2 = positionContextGenerator.generate(pc -> pc.controlOffice(ControlOffice.GDPC));
        final var positionContextNotAllowedTenant = positionContextGenerator.generate(pc -> pc.controlOffice(ControlOffice.CDFC));
        when(getPositionContextPort.findAllByOrderId(orderId1)).thenReturn(List.of(positionContext1, positionContext2));
        final var authInfo = new AuthorizationInfo(false, List.of(), List.of(Tenant.BAZG));

        final var result = serviceUnderTest.getAccessiblePositionContexts(orderId1, authInfo);

        assertThat(result)
                .hasSize(2)
                .contains(positionContext1, positionContext2)
                .doesNotContain(positionContextNotAllowedTenant);
    }

    @ParameterizedTest(name = "When authorizationInfo is {0} and allowed tenant is BAZG then throw exception?: {1}")
    @MethodSource("provideArguments")
    void validateAccessibility(final AuthorizationInfo authorizationInfo, final boolean expectedHasAccess) {
        final var positionContext = positionContextGenerator.generate(pc -> pc.controlOffice(ControlOffice.BASC));

        if (expectedHasAccess) {
            assertDoesNotThrow(() -> serviceUnderTest.validateAccessibility(positionContext, authorizationInfo));
        } else {
            assertThrows(AccessDeniedException.class, () -> serviceUnderTest.validateAccessibility(positionContext, authorizationInfo));
        }
    }

    private static Stream<Arguments> provideArguments() {
        return Stream.of(
                Arguments.of(new AuthorizationInfo(true, List.of(), List.of()), true),
                Arguments.of(new AuthorizationInfo(false, List.of(), List.of(Tenant.BAZG)), true),
                Arguments.of(new AuthorizationInfo(false, List.of(), List.of(Tenant.NE)), false),
                Arguments.of(new AuthorizationInfo(false, List.of(), List.of()), false));
    }

}


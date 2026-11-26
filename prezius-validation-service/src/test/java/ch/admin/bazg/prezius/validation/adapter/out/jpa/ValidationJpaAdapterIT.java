package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.common.ITPersistenceBase;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class ValidationJpaAdapterIT extends ITPersistenceBase {

    private final ValidationJpaAdapter adapterUnderTest;
    private final ValidationRepository validationRepository;

    private final ValidationGenerator validationGenerator = new ValidationGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    private static final UUID POSITION_ID = UUID.randomUUID();


    @Test
    void deleteAllByPositionId_whenValidationExist_thenDelete() {
        final var positionContextWithValidationToDelete = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .validation(null)
                .positionId(POSITION_ID)));
        final var positionContext2 = storageHelper.store(positionContextGenerator.generate(pc -> pc.validation(null)));
        final var validationToDelete = this.storageHelper.store(this.validationGenerator.generate(v -> v.positionContext(positionContextWithValidationToDelete)));
        final var validationOtherPosition = this.storageHelper.store(this.validationGenerator.generate(v -> v.positionContext(positionContext2)));

        adapterUnderTest.deleteByPositionId(positionContextWithValidationToDelete.getPositionId());

        final var foundValidations = this.validationRepository.findAll();
        assertThat(foundValidations)
                .hasSize(1)
                .map(Validation::getId)
                .contains(validationOtherPosition.getId())
                .doesNotContain(validationToDelete.getId());
    }

    @Test
    void findAllByOrderId_whenExists_thenReturnList() {
        final var orderBusinessId = "ORDER_123";
        final UUID orderId = UUID.randomUUID();
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId(orderBusinessId)
                .orderId(orderId)
                .validation(null)
        ));
        final var otherPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId("other")
                .validation(null)
        ));
        final var validationToFind = storageHelper.store(validationGenerator.generate(c -> c.positionContext(positionContext)));
        storageHelper.store(validationGenerator.generate(c -> c.positionContext(otherPositionContext)));

        final var foundValidations = adapterUnderTest.findAllByOrderId(orderId);

        assertThat(foundValidations).satisfiesExactly(validation -> assertThat(validation.getId()).isEqualTo(validationToFind.getId()));
    }

    @Test
    void findById_whenExists_thenReturnValidation() {
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc.validation(null)));
        final var validationToFind = storageHelper.store(validationGenerator.generate(c -> c.positionContext(positionContext)));

        final var foundValidation = adapterUnderTest.findById(validationToFind.getId());

        assertThat(foundValidation).isPresent();
        assertThat(foundValidation.get().getId()).isEqualTo(validationToFind.getId());
    }

    @Test
    void findById_whenNotExists_thenReturnEmpty() {
        final var foundValidation = adapterUnderTest.findById(UUID.randomUUID());

        assertThat(foundValidation).isEmpty();
    }

    @Test
    void findLastEditedByOrderBusinessId_whenMultipleValidationsExist_thenReturnLastModified() {
        final var olderPositionId = UUID.randomUUID();
        final var newerPositionId = UUID.randomUUID();
        final var orderBusinessId = "ORDER_XA";
        final var olderValidation = this.validationGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .positionId(olderPositionId)
                        .orderBusinessId(orderBusinessId)
                        .validation(olderValidation)
                )
        );
        final var newerValidation = validationGenerator.generate(v -> v.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId(orderBusinessId)
                .positionId(newerPositionId)
                .validation(newerValidation)
        ));

        final Optional<Validation> justFound = this.adapterUnderTest.findLastEditedByOrderBusinessId(orderBusinessId);
        assertThat(justFound).isPresent();
        assertThat(justFound.get().getPositionContext().getOrderBusinessId()).isEqualTo(newerValidation.getPositionContext().getOrderBusinessId());
        assertThat(justFound.get().getPositionContext().getPositionId()).isEqualTo(newerValidation.getPositionContext().getPositionId());
        assertThat(justFound.get().getAuditMetadata().getModifiedDate())
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isNotEqualTo(newerValidation.getAuditMetadata().getModifiedDate());
    }

    @Test
    void findLastEditedByOrderId_whenMultipleValidationsExist_thenReturnLastModified() {
        final var olderPositionId = UUID.randomUUID();
        final var newerPositionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var olderValidation = this.validationGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .positionId(olderPositionId)
                        .orderId(orderId)
                        .validation(olderValidation)
                )
        );
        final var newerValidation = validationGenerator.generate(v -> v.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .positionId(newerPositionId)
                .validation(newerValidation)
        ));

        final Optional<Validation> justFound = this.adapterUnderTest.findLastEditedByOrderId(orderId);
        assertThat(justFound).isPresent();
        assertThat(justFound.get().getPositionContext().getOrderBusinessId()).isEqualTo(newerValidation.getPositionContext().getOrderBusinessId());
        assertThat(justFound.get().getPositionContext().getPositionId()).isEqualTo(newerValidation.getPositionContext().getPositionId());
        assertThat(justFound.get().getAuditMetadata().getModifiedDate())
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isNotEqualTo(newerValidation.getAuditMetadata().getModifiedDate());
    }

}

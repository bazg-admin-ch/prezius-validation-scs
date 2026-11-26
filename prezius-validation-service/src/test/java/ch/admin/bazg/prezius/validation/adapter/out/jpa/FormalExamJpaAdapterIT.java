package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.common.ITPersistenceBase;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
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
class FormalExamJpaAdapterIT extends ITPersistenceBase {

    private final FormalExamJpaAdapter adapterUnderTest;
    private final FormalExamRepository formalExamRepository;

    private final FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    private static final UUID POSITION_ID = UUID.randomUUID();


    @Test
    void deleteAllByPositionId_whenFormalExamExist_thenDelete() {
        final var positionContextWithFormalExamToDelete = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .formalExam(null)
                .positionId(POSITION_ID)));
        final var positionContext2 = storageHelper.store(positionContextGenerator.generate(pc -> pc.formalExam(null)));
        final var formalExamToDelete = this.storageHelper.store(this.formalExamGenerator.generate(v -> v.positionContext(positionContextWithFormalExamToDelete)));
        final var formalExamOtherPosition = this.storageHelper.store(this.formalExamGenerator.generate(v -> v.positionContext(positionContext2)));

        adapterUnderTest.deleteByPositionId(positionContextWithFormalExamToDelete.getPositionId());

        final var foundFormalExams = this.formalExamRepository.findAll();
        assertThat(foundFormalExams)
                .hasSize(1)
                .map(FormalExam::getId)
                .contains(formalExamOtherPosition.getId())
                .doesNotContain(formalExamToDelete.getId());
    }

    @Test
    void findLastEditedByOrderId_whenMultipleFormalExamsExist_thenReturnLastModified() {
        final var olderPositionId = UUID.randomUUID();
        final var newerPositionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var olderFormalExam = this.formalExamGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .positionId(olderPositionId)
                        .orderId(orderId)
                        .formalExam(olderFormalExam)
                )
        );
        final var newerFormalExam = formalExamGenerator.generate(v -> v.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .positionId(newerPositionId)
                .formalExam(newerFormalExam)
        ));

        final Optional<FormalExam> justFound = this.adapterUnderTest.findLastEditedByOrderId(orderId);

        assertThat(justFound).isPresent();
        assertThat(justFound.get().getPositionContext().getOrderBusinessId()).isEqualTo(newerFormalExam.getPositionContext().getOrderBusinessId());
        assertThat(justFound.get().getPositionContext().getPositionId()).isEqualTo(newerFormalExam.getPositionContext().getPositionId());
        assertThat(justFound.get().getAuditMetadata().getModifiedDate())
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isNotEqualTo(newerFormalExam.getAuditMetadata().getModifiedDate());
    }

    @Test
    void findLastEditedByOrderBusinessId_whenMultipleFormalExamsExist_thenReturnLastModified() {
        final var olderPositionId = UUID.randomUUID();
        final var newerPositionId = UUID.randomUUID();
        final var orderBusinessId = "ORDER_XA";
        final var olderFormalExam = this.formalExamGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .positionId(olderPositionId)
                        .orderBusinessId(orderBusinessId)
                        .formalExam(olderFormalExam)
                )
        );
        final var newerFormalExam = formalExamGenerator.generate(v -> v.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId(orderBusinessId)
                .positionId(newerPositionId)
                .formalExam(newerFormalExam)
        ));

        final Optional<FormalExam> justFound = this.adapterUnderTest.findLastEditedFormalExamByOrderBusinessId(orderBusinessId);
        assertThat(justFound).isPresent();
        assertThat(justFound.get().getPositionContext().getOrderBusinessId()).isEqualTo(newerFormalExam.getPositionContext().getOrderBusinessId());
        assertThat(justFound.get().getPositionContext().getPositionId()).isEqualTo(newerFormalExam.getPositionContext().getPositionId());
        assertThat(justFound.get().getAuditMetadata().getModifiedDate())
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isNotEqualTo(newerFormalExam.getAuditMetadata().getModifiedDate());
    }

    @Test
    void findAllByOrderId_whenExists_thenReturnList() {
        final UUID orderId = UUID.randomUUID();
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                                                                                                  .orderId(orderId)
                                                                                                  .orderBusinessId("e1")
                                                                                                  .formalExam(null)
                                                                                         ));
        final var otherPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                                                                                                       .orderId(UUID.randomUUID())
                                                                                                       .orderBusinessId("e2")
                                                                                                       .formalExam(null)
                                                                                              ));
        final var formalExamToFind = storageHelper.store(formalExamGenerator.generate(c -> c.positionContext(positionContext)));
        storageHelper.store(formalExamGenerator.generate(c -> c.positionContext(otherPositionContext)));

        final var foundFormalExams = adapterUnderTest.findAllByOrderId(orderId);

        assertThat(foundFormalExams)
                .satisfiesExactly(formalExam -> assertThat(formalExam.getId()).isEqualTo(formalExamToFind.getId()));
    }

    @Test
    void findByPositionId_whenExists_thenReturnFormalExam() {
        final var positionId = UUID.randomUUID();
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .formalExam(null)));
        final var formalExam = storageHelper.store(formalExamGenerator.generate(c -> c.positionContext(positionContext)));

        final var foundFormalExam = adapterUnderTest.findByPositionId(positionId);

        assertThat(foundFormalExam)
                .isPresent()
                .map(FormalExam::getId)
                .contains(formalExam.getId());
    }

    @Test
    void findByPositionId_whenNoFormalExamExists_thenReturnEmpty() {
        final var positionId = UUID.randomUUID();

        final var foundFormalExam = adapterUnderTest.findByPositionId(positionId);

        assertThat(foundFormalExam)
                .isEmpty();
    }

    @Test
    void findById_whenExists_thenReturnFormalExam() {
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc.formalExam(null)));
        final var formalExamToFind = storageHelper.store(formalExamGenerator.generate(c -> c.positionContext(positionContext)));

        final var foundFormalExam = adapterUnderTest.findById(formalExamToFind.getId());

        assertThat(foundFormalExam).isPresent();
        assertThat(foundFormalExam.get().getId()).isEqualTo(formalExamToFind.getId());
    }

    @Test
    void findById_whenNotExists_thenReturnEmpty() {
        final var foundFormalExam = adapterUnderTest.findById(UUID.randomUUID());

        assertThat(foundFormalExam).isEmpty();
    }
}

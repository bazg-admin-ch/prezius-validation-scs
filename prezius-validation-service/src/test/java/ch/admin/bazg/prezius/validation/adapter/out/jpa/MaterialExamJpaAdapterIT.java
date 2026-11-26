package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.common.ITPersistenceBase;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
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
class MaterialExamJpaAdapterIT extends ITPersistenceBase {

    private final MaterialExamJpaAdapter adapterUnderTest;
    private final MaterialExamRepository materialExamRepository;

    private final MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    private static final UUID POSITION_ID = UUID.randomUUID();


    @Test
    void deleteAllByPositionId_whenMaterialExamExist_thenDelete() {
        final var positionContextWithMaterialExamToDelete = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .materialExam(null)
                .positionId(POSITION_ID)));
        final var positionContext2 = storageHelper.store(positionContextGenerator.generate(pc -> pc.materialExam(null)));
        final var materialExamToDelete = this.storageHelper.store(this.materialExamGenerator.generate(v -> v.positionContext(positionContextWithMaterialExamToDelete)));
        final var materialExamOtherPosition = this.storageHelper.store(this.materialExamGenerator.generate(v -> v.positionContext(positionContext2)));

        adapterUnderTest.deleteByPositionId(positionContextWithMaterialExamToDelete.getPositionId());

        final var foundMaterialExams = this.materialExamRepository.findAll();
        assertThat(foundMaterialExams)
                .hasSize(1)
                .map(MaterialExam::getId)
                .contains(materialExamOtherPosition.getId())
                .doesNotContain(materialExamToDelete.getId());
    }

    @Test
    void findAllByOrderId_whenExists_thenReturnList() {
        final UUID orderId = UUID.randomUUID();
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId("eee")
                .orderId(orderId)
                .materialExam(null)
        ));
        final var otherPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId("other")
                .materialExam(null)
        ));
        final var materialExamToFind = storageHelper.store(materialExamGenerator.generate(c -> c.positionContext(positionContext)));
        storageHelper.store(materialExamGenerator.generate(c -> c.positionContext(otherPositionContext)));

        final var foundMaterialExams = adapterUnderTest.findAllByOrderId(orderId);

        assertThat(foundMaterialExams)
                .satisfiesExactly(materialExam -> assertThat(materialExam.getId()).isEqualTo(materialExamToFind.getId()));
    }

    @Test
    void findById_whenExists_thenReturnMaterialExam() {
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc.materialExam(null)));
        final var materialExamToFind = storageHelper.store(materialExamGenerator.generate(c -> c.positionContext(positionContext)));

        final var foundMaterialExam = adapterUnderTest.findById(materialExamToFind.getId());

        assertThat(foundMaterialExam)
                .isPresent()
                .map(MaterialExam::getId)
                .contains(materialExamToFind.getId());
    }

    @Test
    void findById_whenNotExists_thenReturnEmpty() {
        final var foundMaterialExam = adapterUnderTest.findById(UUID.randomUUID());

        assertThat(foundMaterialExam).isEmpty();
    }

    @Test
    void findLastEditedByOrderBusinessId_whenMultipleMaterialExamsExist_thenReturnLastModified() {
        final var olderPositionId = UUID.randomUUID();
        final var newerPositionId = UUID.randomUUID();
        final var orderBusinessId = "ORDER_XA";
        final var olderMaterialExam = this.materialExamGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .positionId(olderPositionId)
                        .orderBusinessId(orderBusinessId)
                        .materialExam(olderMaterialExam)
                )
        );
        final var newerMaterialExam = materialExamGenerator.generate(v -> v.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId(orderBusinessId)
                .positionId(newerPositionId)
                .materialExam(newerMaterialExam)
        ));

        final Optional<MaterialExam> justFound = this.adapterUnderTest.findLastEditedMaterialExamByOrderBusinessId(orderBusinessId);
        assertThat(justFound).isPresent();
        assertThat(justFound.get().getPositionContext().getOrderBusinessId()).isEqualTo(newerMaterialExam.getPositionContext().getOrderBusinessId());
        assertThat(justFound.get().getPositionContext().getPositionId()).isEqualTo(newerMaterialExam.getPositionContext().getPositionId());
        assertThat(justFound.get().getAuditMetadata().getModifiedDate())
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isNotEqualTo(newerMaterialExam.getAuditMetadata().getModifiedDate());
    }

    @Test
    void findLastEditedByOrderId_whenMultipleMaterialExamsExist_thenReturnLastModified() {
        final var olderPositionId = UUID.randomUUID();
        final var newerPositionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var olderMaterialExam = this.materialExamGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .positionId(olderPositionId)
                        .orderId(orderId)
                        .materialExam(olderMaterialExam)
                )
        );
        final var newerMaterialExam = materialExamGenerator.generate(v -> v.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .positionId(newerPositionId)
                .materialExam(newerMaterialExam)
        ));

        final Optional<MaterialExam> justFound = this.adapterUnderTest.findLastEditedByOrderId(orderId);

        assertThat(justFound).isPresent();
        assertThat(justFound.get().getPositionContext().getOrderBusinessId()).isEqualTo(newerMaterialExam.getPositionContext().getOrderBusinessId());
        assertThat(justFound.get().getPositionContext().getPositionId()).isEqualTo(newerMaterialExam.getPositionContext().getPositionId());
        assertThat(justFound.get().getAuditMetadata().getModifiedDate())
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isNotEqualTo(newerMaterialExam.getAuditMetadata().getModifiedDate());
    }

}

package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.common.ITPersistenceBase;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class ComplaintJpaAdapterIT extends ITPersistenceBase {

    private final ComplaintJpaAdapter adapterUnderTest;
    private final ComplaintRepository complaintRepository;

    private final ComplaintGenerator complaintGenerator = new ComplaintGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    @Test
    void deleteById_whenComplaintExist_thenDelete() {
        final var complaintToDelete = this.storageHelper.store(this.complaintGenerator.generate(c -> c
                .positionContext(null)
        ));

        adapterUnderTest.deleteById(complaintToDelete.getId());

        assertThat(complaintRepository.count()).isZero();
    }

    @Test
    void findByPositionId_whenExists_thenReturnComplaint() {
        final var positionId = UUID.randomUUID();
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc.positionId(positionId)));
        final var complaint = storageHelper.store(complaintGenerator.generate(c -> c.positionContext(positionContext)));

        final var foundComplaint = adapterUnderTest.findByPositionId(positionId);

        assertThat(foundComplaint)
                .isPresent()
                .map(Complaint::getId)
                .contains(complaint.getId());
    }

    @Test
    void findByPositionId_whenNoComplaintExists_thenReturnEmpty() {
        final var positionId = UUID.randomUUID();

        final var foundComplaint = adapterUnderTest.findByPositionId(positionId);

        assertThat(foundComplaint)
                .isEmpty();
    }

    @Test
    void findLastEditedByOrderBusinessId_whenMultipleComplaintsExist_thenReturnLastModified() {
        final var olderPositionId = UUID.randomUUID();
        final var newerPositionId = UUID.randomUUID();
        final var orderBusinessId = "ORDER_XA";
        final var olderComplaint = this.complaintGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .positionId(olderPositionId)
                        .orderBusinessId(orderBusinessId)
                        .complaint(olderComplaint)
                )
        );
        final Complaint newerComplaint = complaintGenerator.generate(v -> v.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId(orderBusinessId)
                .positionId(newerPositionId)
                .complaint(newerComplaint)
        ));

        final Optional<Complaint> justFound = this.adapterUnderTest.findLastEditedComplaintByOrderBusinessId(orderBusinessId);
        assertThat(justFound).isPresent();
        assertThat(justFound.get().getPositionContext().getOrderBusinessId()).isEqualTo(newerComplaint.getPositionContext().getOrderBusinessId());
        assertThat(justFound.get().getPositionContext().getPositionId()).isEqualTo(newerComplaint.getPositionContext().getPositionId());
        assertThat(justFound.get().getAuditMetadata().getModifiedDate())
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isNotEqualTo(newerComplaint.getAuditMetadata().getModifiedDate());
    }

    @Test
    void findLastEditedByOrderId_whenMultipleComplaintsExist_thenReturnLastModified() {
        final var olderPositionId = UUID.randomUUID();
        final var newerPositionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var olderComplaint = this.complaintGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .positionId(olderPositionId)
                        .orderId(orderId)
                        .complaint(olderComplaint)
                )
        );
        final Complaint newerComplaint = complaintGenerator.generate(v -> v.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .positionId(newerPositionId)
                .complaint(newerComplaint)
        ));

        final Optional<Complaint> justFound = this.adapterUnderTest.findLastEditedByOrderId(orderId);

        assertThat(justFound).isPresent();
        assertThat(justFound.get().getPositionContext().getOrderBusinessId()).isEqualTo(newerComplaint.getPositionContext().getOrderBusinessId());
        assertThat(justFound.get().getPositionContext().getPositionId()).isEqualTo(newerComplaint.getPositionContext().getPositionId());
        assertThat(justFound.get().getAuditMetadata().getModifiedDate())
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isNotEqualTo(newerComplaint.getAuditMetadata().getModifiedDate());
    }

    @Test
    void findAllByOrderIdsInAndImmediateCompliance_whenComplaintsAreFoundByOrderIdAndImmediateCompliance_thenResultWillNotBeEmpty() {
        final var orderId = UUID.randomUUID();
        final var storedComplaint = this.complaintGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .orderId(orderId)
                        .complaint(storedComplaint)
                )
        );
        final List<Complaint> justFound = adapterUnderTest.findAllByOrderIdsInAndImmediateCompliance(
                List.of(orderId),
                storedComplaint.getImmediateCompliance());

        assertThat(justFound)
                .isNotEmpty()
                .map(Complaint::getId)
                .contains(storedComplaint.getId());
    }

    @Test
    void findAllByOrderIdsInAndImmediateCompliance_whenComplaintIsNotExisting_thenReturnAnEmptyResponse() {
        final var orderId = UUID.randomUUID();
        final var storedComplaint = this.complaintGenerator.generate(c -> c.positionContext(null));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .orderId(orderId)
                        .complaint(storedComplaint)
                )
        );
        final List<Complaint> justFound = adapterUnderTest.findAllByOrderIdsInAndImmediateCompliance(
                List.of(UUID.randomUUID()),
                storedComplaint.getImmediateCompliance());

        assertThat(justFound).isEmpty();
    }

    @Test
    void findAllByOrderIdsInAndImmediateCompliance_whenComplaintIsNotExistingWithImmediateCompliance_thenReturnAnEmptyResponse() {
        final var orderId = UUID.randomUUID();
        final var storedComplaint = this.complaintGenerator.generate(c -> c
                .positionContext(null)
                .immediateCompliance(false)
        );
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                        .orderId(orderId)
                        .complaint(storedComplaint)
                )
        );
        final List<Complaint> justFound = adapterUnderTest.findAllByOrderIdsInAndImmediateCompliance(
                List.of(UUID.randomUUID(), orderId),
                true);

        assertThat(justFound).isEmpty();
    }

    @Test
    void findById_whenExists_thenReturnComplaint() {
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc.complaint(null)));
        final var complaintToFind = storageHelper.store(complaintGenerator.generate(c -> c.positionContext(positionContext)));

        final var foundComplaint = adapterUnderTest.findById(complaintToFind.getId());

        assertThat(foundComplaint).isPresent();
        assertThat(foundComplaint.get().getId()).isEqualTo(complaintToFind.getId());
    }

    @Test
    void findById_whenNotExists_thenReturnEmpty() {
        final var foundComplaint = adapterUnderTest.findById(UUID.randomUUID());

        assertThat(foundComplaint).isEmpty();
    }

}
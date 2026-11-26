package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.validation.adapter.out.jpa.ComplaintRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.FormalExamRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.MaterialExamRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.PositionContextRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.ValidationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class StorageHelper {

    private final ComplaintRepository complaintRepository;
    private final FormalExamRepository formalExamRepository;
    private final MaterialExamRepository materialExamRepository;
    private final ValidationRepository validationRepository;
    private final PositionContextRepository positionContextRepository;

    @Transactional
    public PositionContext store(final PositionContext positionContext) {
        if (positionContext == null){
            return null;
        }

        final var storedPositionContext = this.storeChildEntities(positionContext);

        return positionContextRepository.save(storedPositionContext);
    }

    private PositionContext storeChildEntities(final PositionContext positionContext) {
        final FormalExam notStoredFormalExam = positionContext.getFormalExam();
        final MaterialExam notStoredMaterialExam = positionContext.getMaterialExam();
        final Validation notStoredValidation = positionContext.getValidation();
        final Complaint notStoredComplaint = positionContext.getComplaint();
        positionContext.updateFormalExam(null);
        positionContext.updateMaterialExam(null);
        positionContext.updateValidation(null);
        positionContext.updateComplaint(null);

        final PositionContext storedPositionContext = this.positionContextRepository.save(positionContext);
        this.storeFormalExamsWithPositionContext(notStoredFormalExam, storedPositionContext);
        this.storeMaterialExamsWithPositionContext(notStoredMaterialExam, storedPositionContext);
        this.storeValidationsWithPositionContext(notStoredValidation, storedPositionContext);
        this.storeComplaintsWithPositionContext(notStoredComplaint, storedPositionContext);

        return storedPositionContext;
    }

    private void storeFormalExamsWithPositionContext(final FormalExam notStoredFormalExam, final PositionContext storedPositionContext) {
        if (notStoredFormalExam == null) {
            return;
        }
        notStoredFormalExam.updatePositionContext(storedPositionContext);
        storedPositionContext.updateFormalExam(this.store(notStoredFormalExam));
    }

    private void storeMaterialExamsWithPositionContext(final MaterialExam notStoredMaterialExam, final PositionContext storedPositionContext) {
        if (notStoredMaterialExam == null) {
            return;
        }
        notStoredMaterialExam.updatePositionContext(storedPositionContext);
        storedPositionContext.updateMaterialExam(this.store(notStoredMaterialExam));
    }

    private void storeValidationsWithPositionContext(final Validation notStoredValidation, final PositionContext storedPositionContext) {
        if (notStoredValidation == null) {
            return;
        }
        notStoredValidation.updatePositionContext(storedPositionContext);
        storedPositionContext.updateValidation(this.store(notStoredValidation));
    }

    private void storeComplaintsWithPositionContext(final Complaint notStoredComplaint, final PositionContext storedPositionContext) {
        if (notStoredComplaint == null) {
            return;
        }
        notStoredComplaint.updatePositionContext(storedPositionContext);
        storedPositionContext.updateComplaint(this.store(notStoredComplaint));
    }

    @Transactional
    public Complaint store(final Complaint complaint) {
        if (complaint == null) {
            return null;
        }

        return this.complaintRepository.save(complaint);
    }

    @Transactional
    public FormalExam store(final FormalExam formalExam) {
        if (formalExam == null) {
            return null;
        }

        return this.formalExamRepository.save(formalExam);
    }

    @Transactional
    public MaterialExam store(final MaterialExam materialExam) {
        if(materialExam == null) {
            return null;
        }

        return this.materialExamRepository.save(materialExam);
    }

    @Transactional
    public Validation store(final Validation validation) {
        if(validation == null) {
            return null;
        }

        return this.validationRepository.save(validation);
    }

}

package ch.admin.bazg.prezius.validation.common;

import ch.admin.bazg.prezius.validation.adapter.out.jpa.ComplaintRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.FormalExamRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.MaterialExamRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.ValidationRepository;
import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public abstract class ApplicationMockTestBase {

    @Mock
    protected FormalExamRepository formalExamRepository;
    @Mock
    protected ValidationRepository validationRepository;
    @Mock
    protected ComplaintRepository complaintRepository;
    @Mock
    protected MaterialExamRepository materialExamRepository;

    protected final ComplaintGenerator complaintGenerator = new ComplaintGenerator();
    protected final FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    protected final MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();
    protected final ValidationGenerator validationGenerator = new ValidationGenerator();
}

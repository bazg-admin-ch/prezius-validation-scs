package ch.admin.bazg.prezius.validation.common;

import ch.admin.bazg.prezius.validation.adapter.out.jpa.ComplaintRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.FormalExamRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.MaterialExamRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.PositionContextRepository;
import ch.admin.bazg.prezius.validation.adapter.out.jpa.ValidationRepository;
import ch.admin.bazg.prezius.validation.domain.StorageHelper;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import ch.admin.bazg.prezius.validation.domain.valueobject.OrderGenerator;
import ch.admin.bazg.prezius.validation.domain.valueobject.PositionGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static ch.admin.bazg.prezius.validation.common.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.validation.common.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.validation.common.mocks.MockProfiles.TEST;

@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_JEAPRESTCLIENT})
@SpringBootTest(classes = ITMockConfiguration.class, properties = { "kafka.enabled=false" })
@Sql(scripts = {"/cleanup.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public abstract class ITBase {

    @Autowired
    protected ComplaintRepository complaintRepository;
    @Autowired
    protected FormalExamRepository formalExamRepository;
    @Autowired
    protected MaterialExamRepository materialExamRepository;
    @Autowired
    protected ValidationRepository validationRepository;
    @Autowired
    protected PositionContextRepository positionContextRepository;

    protected final ValidationGenerator validationGenerator = new ValidationGenerator();
    protected final ComplaintGenerator complaintGenerator = new ComplaintGenerator();
    protected final MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();
    protected final FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    protected final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();
    protected final OrderGenerator orderGenerator = new OrderGenerator();
    protected final PositionGenerator positionGenerator = new PositionGenerator();
    @Autowired
    protected StorageHelper storageHelper;

}


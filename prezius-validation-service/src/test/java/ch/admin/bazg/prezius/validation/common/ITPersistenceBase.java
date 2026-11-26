package ch.admin.bazg.prezius.validation.common;

import ch.admin.bazg.prezius.common.audit.AuditingConfig;
import ch.admin.bazg.prezius.validation.domain.StorageHelper;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.ServletSemanticAuthorization;
import jakarta.persistence.EntityManager;
import net.javacrumbs.shedlock.core.LockProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import static ch.admin.bazg.prezius.validation.common.mocks.MockProfiles.TEST;

@DataJpaTest
// Use to avoid replacing the connection url by the default url of EmbeddedDatabaseConnection.H2, so this way the NON_KEYWORDS property is working
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles({TEST})
@ComponentScan(basePackages = {
        "ch.admin.bazg.prezius.validation.generators",
        "ch.admin.bazg.prezius.validation.domain",
        "ch.admin.bazg.prezius.validation.common",
        "ch.admin.bazg.prezius.validation.adapter.out.jpa",
        "ch.admin.bit.jeap.db.tx" /* This is required since the TransactionaReadReplica Annotation is used*/})
@Sql(scripts = {"/cleanup.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Import(value = {PersistenceTestConfiguration.class, AuditingConfig.class})
@EnableTransactionManagement(proxyTargetClass = true)
public abstract class ITPersistenceBase {
    @MockitoBean
    public LockProvider lockProvider;

    @Autowired
    protected StorageHelper storageHelper;

    @Autowired
    protected EntityManager entityManager;

    @MockitoBean
    @SuppressWarnings("unused")
    private ServletSemanticAuthorization ignore;
}

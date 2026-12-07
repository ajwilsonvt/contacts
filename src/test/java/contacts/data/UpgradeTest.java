package contacts.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/** A database created by the earlier release keeps its rows when upgraded. */
class UpgradeTest {

    @Test
    void existingDataSurvivesTheBaselineAndNewMigrations() {
        DataSource database = new DriverManagerDataSource(
                "jdbc:h2:mem:upgrade;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V1__contacts.sql")).execute(database);
        JdbcTemplate jdbc = new JdbcTemplate(database);
        jdbc.update("INSERT INTO contact (name) VALUES ('Kept Person')");

        Flyway.configure().dataSource(database).locations("classpath:db/migration")
                .baselineOnMigrate(true).baselineVersion("1").load().migrate();

        assertEquals("Kept Person", jdbc.queryForObject("SELECT name FROM contact", String.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM hidden_link", Integer.class));
    }
}

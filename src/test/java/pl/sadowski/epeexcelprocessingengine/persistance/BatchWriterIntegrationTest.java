package pl.sadowski.epeexcelprocessingengine.persistance;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import pl.sadowski.epeexcelprocessingengine.processing.ExcelRecord;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class BatchWriterIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("excel_engine_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private BatchWriter batchWriter;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE excel_record RESTART IDENTITY");
    }

    @Test
    void shouldPersistRecordsAsJsonb() {

        // given
        List<ExcelRecord> records = List.of(
                new ExcelRecord(
                        1L,
                        "John Smith",
                        new BigDecimal("1500.50"),
                        LocalDate.of(2026, 12, 24)
                ),
                new ExcelRecord(
                        2L,
                        "Jane Doe",
                        new BigDecimal("2500.75"),
                        LocalDate.of(2026, 12, 23)
                )
        );

        // when
        batchWriter.write(records);

        // then
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM excel_record",
                Integer.class
        );

        assertThat(count).isEqualTo(2);

        String payload = jdbcTemplate.queryForObject(
                """
                        SELECT payload ->> 'name'
                        FROM excel_record
                        WHERE payload ->> 'id' = '1'
                        """,
                String.class
        );

        assertThat(payload).isEqualTo("John Smith");
    }

    @Test
    void shouldNotInsertAnythingWhenBatchIsEmpty() {

        // when
        batchWriter.write(List.of());

        // then
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM excel_record",
                Integer.class
        );

        assertThat(count).isZero();
    }

}
package pl.sadowski.epeexcelprocessingengine.processing;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import pl.sadowski.epeexcelprocessingengine.domain.ProcessingJob;
import pl.sadowski.epeexcelprocessingengine.persistance.JdbcProcessingJobRepository;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class ExcelProcessingIT {


    private static final Path INPUT_DIR =
            Path.of("target/test-input").toAbsolutePath();

    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:17-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);

        registry.add("app.dirs", () -> INPUT_DIR.toString());
    }

    @Autowired
    private ProcessingOrchestrator orchestrator;

    @Autowired
    private JdbcProcessingJobRepository processingJobRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        Files.createDirectories(INPUT_DIR);

        try (var paths = Files.list(INPUT_DIR)) {
            paths.forEach(path -> {
                try {
                    Files.delete(path);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }

        jdbcTemplate.execute(
                "TRUNCATE TABLE excel_record RESTART IDENTITY"
        );
    }

    @Test
    void shouldProcessExcelFilesAndSaveRecordsToDatabase() throws Exception {
        // given
        createExcelFile(INPUT_DIR.resolve("employees-1.xlsx"), 1, 3);
        createExcelFile(INPUT_DIR.resolve("employees-2.xlsx"), 4, 3);

        // when
        orchestrator.processPendingFiles();

        // then
        List<Long> savedIds = jdbcTemplate.queryForList(
                """
                SELECT (payload ->> 'id')::bigint
                FROM excel_record
                ORDER BY payload ->> 'id'
                """,
                Long.class
        );

        assertThat(savedIds)
                .containsExactly(1L, 2L, 3L, 4L, 5L, 6L);
    }

    private void createExcelFile(
            Path file,
            long firstId,
            int recordCount
    ) throws Exception {

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Employees");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("NAME");
            header.createCell(2).setCellValue("AMOUNT");
            header.createCell(3).setCellValue("CREATED_AT");

            for (int i = 0; i < recordCount; i++) {
                long id = firstId + i;

                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(id);
                row.createCell(1).setCellValue("Employee " + id);
                row.createCell(2).setCellValue(
                        BigDecimal.valueOf(id * 100L).doubleValue()
                );
                row.createCell(3).setCellValue(
                        LocalDate.of(2026, 1, 1).plusDays(i)
                                .atStartOfDay()
                );
            }

            try (OutputStream output = Files.newOutputStream(file)) {
                workbook.write(output);
            }
        }
    }

    @Test
    void shouldCreateProcessingJobOnlyOnceForSameHash() {
        // given
        Path file = Path.of("test-file.xlsx");
        String hash = "a".repeat(64);

        // when
        Optional<ProcessingJob> first =
                processingJobRepository.createIfAbsent(file, hash);

        Optional<ProcessingJob> second =
                processingJobRepository.createIfAbsent(file, hash);

        // then
        assertTrue(first.isPresent());
        assertTrue(second.isEmpty());

        assertEquals(first.get().id(),
                processingJobRepository.findByHash(hash).orElseThrow().id());
    }

    @Test
    void shouldAllowOnlyOneThreadToStartProcessingJob() throws Exception {
        // given
        String hash = "b".repeat(64);

        ProcessingJob job = processingJobRepository
                .createIfAbsent(Path.of("concurrent-test.xlsx"), hash)
                .orElseThrow();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            // when
            Callable<Boolean> task = () -> {
                ready.countDown();
                start.await();
                return processingJobRepository.tryStart(job.id());
            };

            Future<Boolean> first = executor.submit(task);
            Future<Boolean> second = executor.submit(task);

            assertTrue(ready.await(5, TimeUnit.SECONDS));

            start.countDown();

            boolean firstResult = first.get(5, TimeUnit.SECONDS);
            boolean secondResult = second.get(5, TimeUnit.SECONDS);

            // then
            assertNotEquals(firstResult, secondResult);

        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }
}

package pl.sadowski.epeexcelprocessingengine.persistance;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pl.sadowski.epeexcelprocessingengine.processing.ExcelRecord;
import tools.jackson.databind.ObjectMapper;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

@Repository
public class BatchWriter {
    private static final Logger log =
            LoggerFactory.getLogger(BatchWriter.class);

    private static final String INSERT_SQL = """
            INSERT INTO excel_record (payload)
            VALUES (?::jsonb);
            """;

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public BatchWriter(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void write(List<ExcelRecord> excelRecords) {

        if (excelRecords == null || excelRecords.isEmpty()) {
            return;
        }
        List<String> jsonPayload = excelRecords.stream()
                .map(this::toJson)
                .toList();

        int[] results = jdbcTemplate.batchUpdate(
                INSERT_SQL,
                new BatchPreparedStatementSetter() {

                    @Override
                    public void setValues(PreparedStatement ps, int i) throws SQLException {
                        ps.setString(1, jsonPayload.get(i));
                    }

                    @Override
                    public int getBatchSize() {
                        return jsonPayload.size();
                    }
                }
        );
        log.debug("Insert records count: {}", results.length);
    }

    private String toJson(ExcelRecord excelRecord) {
        try {
            return objectMapper.writeValueAsString(excelRecord);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Error serializing ExcelRecord", e);
        }
    }
}

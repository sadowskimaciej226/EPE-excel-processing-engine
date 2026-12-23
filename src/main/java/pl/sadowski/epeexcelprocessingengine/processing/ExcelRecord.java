package pl.sadowski.epeexcelprocessingengine.processing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExcelRecord(Long id,
                          String name,
                          BigDecimal amount,
                          LocalDate createdAt) {
}

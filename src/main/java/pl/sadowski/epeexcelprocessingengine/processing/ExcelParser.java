package pl.sadowski.epeexcelprocessingengine.processing;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import pl.sadowski.epeexcelprocessingengine.domain.ExcelRecord;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class ExcelParser {

    public List<ExcelRecord> parse(Path file) {

        List<ExcelRecord> records = new ArrayList<>();

        try (InputStream inputStream = Files.newInputStream(file);
            Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                ExcelRecord record = new ExcelRecord(
                        getLongValue(row.getCell(0)),
                        getStringValue(row.getCell(1)),
                        getBigDecimalValue(row.getCell(2)),
                        getLocalDateValue(row.getCell(3))
                );

                records.add(record);
            }

        } catch (IOException e) {
            throw new ExcelParsingException(
                    "Cannot parse Excel file: " + file,
                    e
            );
        }

        return records;
    }

    private Long getLongValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }

        return (long) cell.getNumericCellValue();
    }

    private String getStringValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }

        return cell.getStringCellValue();
    }

    private BigDecimal getBigDecimalValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }

        return BigDecimal.valueOf(cell.getNumericCellValue());
    }

    private LocalDate getLocalDateValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }

        return cell.getLocalDateTimeCellValue().toLocalDate();
    }
}

package pl.sadowski.epeexcelprocessingengine.persistance;

import org.springframework.stereotype.Component;
import pl.sadowski.epeexcelprocessingengine.processing.ExcelRecord;

import java.util.List;

@Component
public class BatchWriter {

    public void write(List<ExcelRecord> excelRecords) {}
}

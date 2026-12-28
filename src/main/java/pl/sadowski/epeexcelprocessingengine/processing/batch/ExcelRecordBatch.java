package pl.sadowski.epeexcelprocessingengine.processing.batch;

import pl.sadowski.epeexcelprocessingengine.domain.ExcelRecord;

import java.util.List;

public record ExcelRecordBatch (
        Long jobId,
        List<ExcelRecord> records
) implements BatchMessage{
    public ExcelRecordBatch {
        records = List.copyOf(records);
    }
}

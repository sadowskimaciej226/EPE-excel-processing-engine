package pl.sadowski.epeexcelprocessingengine.processing.batch;

public sealed interface BatchMessage permits ExcelRecordBatch, PoisonPill {

}

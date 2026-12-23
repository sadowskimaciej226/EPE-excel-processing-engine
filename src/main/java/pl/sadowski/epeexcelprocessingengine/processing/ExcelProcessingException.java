package pl.sadowski.epeexcelprocessingengine.processing;

class ExcelProcessingException extends RuntimeException {
    public ExcelProcessingException(String s, Throwable throwable) {
        super(s, throwable);
    }
}

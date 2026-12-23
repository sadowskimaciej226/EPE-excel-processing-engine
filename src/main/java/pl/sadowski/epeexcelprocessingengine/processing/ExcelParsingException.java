package pl.sadowski.epeexcelprocessingengine.processing;

import java.io.IOException;

class ExcelParsingException extends RuntimeException {
    public ExcelParsingException(String s, Throwable e) {
        super(s, e);
    }
}

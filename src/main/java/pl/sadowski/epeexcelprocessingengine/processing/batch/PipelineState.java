package pl.sadowski.epeexcelprocessingengine.processing.batch;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class PipelineState {

    private final AtomicBoolean failed  = new AtomicBoolean(false);

    public void markAsFailed() {
        failed.set(true);
    }

    public boolean isFailed() {
        return failed.get();
    }

    public void reset() {
        failed.set(false);
    }
}

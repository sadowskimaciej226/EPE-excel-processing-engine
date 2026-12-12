package pl.sadowski.epeexcelprocessingengine.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pl.sadowski.epeexcelprocessingengine.processing.ProcessingOrchestrator;

@Component
class ExcelScheduler {

    private final ProcessingOrchestrator processingOrchestrator;


    ExcelScheduler(ProcessingOrchestrator processingOrchestrator) {
        this.processingOrchestrator = processingOrchestrator;
    }

    @Scheduled(cron = "${app.processing.cron}")
    public void run() {
        processingOrchestrator.processPendingFiles();
    }
}

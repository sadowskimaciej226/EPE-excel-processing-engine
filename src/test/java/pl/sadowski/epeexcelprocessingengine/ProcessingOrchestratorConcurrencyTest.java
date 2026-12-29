package pl.sadowski.epeexcelprocessingengine;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.sadowski.epeexcelprocessingengine.discovery.FileDiscoveryService;
import pl.sadowski.epeexcelprocessingengine.processing.ProcessingOrchestrator;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessingOrchestratorConcurrencyTest {
//
//    @Mock
//    private FileDiscoveryService fileDiscoveryService;
//
//    @Mock
//    private ExcelProcessingWorker worker;
//
//    private ExecutorService executor;
//    private ProcessingOrchestrator processingOrchestrator;
//
//    @BeforeEach
//    void setUp() {
//        executor = new ThreadPoolExecutor(
//                4,
//                4,
//                0L,
//                TimeUnit.MILLISECONDS,
//                new ArrayBlockingQueue<>(20),
//                Thread.ofPlatform().factory(),
//                new ThreadPoolExecutor.CallerRunsPolicy()
//        );
//
//        processingOrchestrator = new ProcessingOrchestrator(fileDiscoveryService, worker, executor);
//    }
//
//    @AfterEach
//    void tearDown() {
//        executor.shutdown();
//    }
//
//    @Test
//    void shouldProcessFilesConcurrently() throws Exception {
//        //given
//        List<Path> files = IntStream.range(0,8)
//                .mapToObj(i -> Path.of("file-" + i + ".xlsx"))
//                .toList();
//
//        when(fileDiscoveryService.findExcelFiles()).thenReturn(files);
//
//        CountDownLatch workerStarted = new CountDownLatch(4);
//        CountDownLatch releaseWorker = new CountDownLatch(1);
//
//        doAnswer(invocation -> {
//            workerStarted.countDown();
//
//            boolean released = releaseWorker.await(5, TimeUnit.SECONDS);
//
//            if (!released) {
//                throw new AssertionError("Workers were not release in time");
//            }
//
//            return null;
//        }).when(worker).process(any(Path.class));
//
//        try (ExecutorService caller = Executors.newSingleThreadExecutor()) {
//            //when
//            Future<?> execution = caller.submit(processingOrchestrator::processPendingFiles);
//
//            //then
//            assertTrue(workerStarted.await(5, TimeUnit.SECONDS),
//                    "Four workers should start concurrently");
//
//            releaseWorker.countDown();
//
//            execution.get(5, TimeUnit.SECONDS);
//
//            verify(worker,times(8)).process(any(Path.class));
//        } finally {
//            releaseWorker.countDown();
//        }
//    }
//
//    @Test
//    void shouldNotStartSecondCycleWhileFirstIsRunning() throws Exception {
//        //given
//        List<Path> files = List.of(Path.of("file-1.xlsx"));
//
//        when(fileDiscoveryService.findExcelFiles()).thenReturn(files);
//
//        CountDownLatch workerStarted = new CountDownLatch(1);
//        CountDownLatch releaseWorker = new CountDownLatch(1);
//
//        doAnswer(invocation -> {
//            workerStarted.countDown();
//
//            boolean released = releaseWorker.await(5, TimeUnit.SECONDS);
//
//            if (!released) {
//                throw new AssertionError("Workers were not release in time");
//            }
//
//            return null;
//        }).when(worker).process(any(Path.class));
//
//        try (ExecutorService caller = Executors.newSingleThreadExecutor()) {
//            Future<?> firstExecution = caller.submit(processingOrchestrator::processPendingFiles);
//
//            assertTrue(workerStarted.await(5, TimeUnit.SECONDS), "First cycle should start processing");
//
//            processingOrchestrator.processPendingFiles();
//
//            verify(fileDiscoveryService, times(1)).findExcelFiles();
//            verify(worker, times(1)).process(any(Path.class));
//
//            releaseWorker.countDown();
//
//            firstExecution.get(5, TimeUnit.SECONDS);
//        } finally {
//            releaseWorker.countDown();
//        }
//    }
//
//    @Test
//    @Disabled
//    void shouldExecuteTaskOnCallerThreadWhenExecutorIsSaturated() throws Exception {
//        //given
//        List<Path> files = IntStream.range(0, 4)
//                .mapToObj(i -> Path.of("file-" + i + ".xlsx"))
//                .toList();
//
//        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
//                2,
//                2,
//                0L,
//                TimeUnit.MILLISECONDS,
//                new ArrayBlockingQueue<>(1),
//                Thread.ofPlatform().name("excel-worker", 0).factory(),
//                new ThreadPoolExecutor.CallerRunsPolicy()
//        );
//
//        ProcessingOrchestrator processingOrchestrator1 = new ProcessingOrchestrator(fileDiscoveryService, worker, threadPoolExecutor);
//
//        CountDownLatch workerStarted = new CountDownLatch(2);
//        CountDownLatch releaseWorker = new CountDownLatch(1);
//
//        String callerThreadName = "orchestrator-caller-thread";
//
//        doAnswer(invocation -> {
//            String threadName = Thread.currentThread().getName();
//
//            if (threadName.startsWith("excel-worker")) {
//                workerStarted.countDown();
//
//                if (!releaseWorker.await(5, TimeUnit.SECONDS)) {
//                    throw new AssertionError("Workers were not release in time");
//                }
//            }
//            return null;
//        }).when(worker).process(any(Path.class));
//
//        when(fileDiscoveryService.findExcelFiles()).thenReturn(files);
//
//        try (ExecutorService caller = Executors.newSingleThreadExecutor(Thread.ofPlatform().name(callerThreadName).factory())) {
//            Future<?> execution = caller.submit(processingOrchestrator::processPendingFiles);
//
//            assertTrue(workerStarted.await(5, TimeUnit.SECONDS), "First cycle should start processing");
//            // then
//            verify(worker, timeout(5000))
//                    .process(argThat(file ->
//                            Thread.currentThread().getName().equals(callerThreadName)
//                    ));
//
//            workerStarted.countDown();
//            execution.get(5, TimeUnit.SECONDS);
//
//        } finally {
//            releaseWorker.countDown();
//        }
//    }
}

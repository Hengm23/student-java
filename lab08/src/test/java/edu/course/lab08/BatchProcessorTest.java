package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class BatchProcessorTest {
    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @Test
    void preparationReturnsValuesInOrder() throws Exception {
        assertEquals(List.of(10, 20, 30), Preparation.run());
    }

    @Test
    void emptyInputProducesNoResults() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processSequentially(List.of(), x -> x).isEmpty());
            assertTrue(processor.processConcurrently(List.of(), x -> x, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void bothMethodsKeepInputAndIsolateErrors() throws InterruptedException {
        List<Integer> inputs = new ArrayList<>(List.of(5, 0, 2));
        TaskFunction<Integer, Integer> divide = x -> 10 / x;
        checkDivision(processor.processSequentially(inputs, divide));
        assertEquals(List.of(5, 0, 2), inputs);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            checkDivision(processor.processConcurrently(inputs, divide, executor));
            assertEquals(List.of(5, 0, 2), inputs);
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }

    private void checkDivision(List<TaskResult<Integer>> results) {
        assertEquals(3, results.size());
        for (int i = 0; i < results.size(); i++) {
            assertEquals(i, results.get(i).index());
        }
        assertTrue(results.get(0).isSuccess());
        assertEquals(2, results.get(0).value());
        assertFalse(results.get(1).isSuccess());
        assertInstanceOf(ArithmeticException.class, results.get(1).error());
        assertEquals(5, results.get(2).value());
    }

    @Test
    void keepsOrderWhenSecondTaskFinishesFirst() throws InterruptedException {
        CountDownLatch thirdStarted = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2, 3), x -> {
                        if (x == 1) {
                            thirdStarted.await();
                        } else if (x == 3) {
                            thirdStarted.countDown();
                        }
                        return x * 10;
                    }, executor);
            assertEquals(List.of(10, 20, 30), results.stream().map(TaskResult::value).toList());
        } finally {
            thirdStarted.countDown();
            executor.shutdown();
        }
    }

    @Test
    void countsValidTasksInIndependentFiles(@TempDir Path dir) throws Exception {
        String header = "id;title;category;estimatedHours;status\n";
        Path first = Files.writeString(dir.resolve("first.csv"), header
                + "1;Build;Java;2;READY\n2;Test;Java;3;DONE\n"
                + "bad row\n3;Fix;Java;0;READY\n4;Test;Java;x;DONE\n"
                + "5;;Java;1;READY\n6;Fix;Java;1;UNKNOWN\n");
        Path last = Files.writeString(dir.resolve("last.csv"), header);
        BatchProcessor<Path, Integer> files = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = files.processConcurrently(
                    List.of(first, dir.resolve("missing.csv"), last), new TaskFileCounter(), executor);
            assertEquals(2, results.get(0).value());
            assertInstanceOf(IOException.class, results.get(1).error());
            assertEquals(0, results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void interruptionWhileWaitingIsPropagated() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch gate = new CountDownLatch(1);
        try {
            Thread.currentThread().interrupt();
            assertThrows(InterruptedException.class, () ->
                    processor.processConcurrently(List.of(1), x -> {
                        gate.await();
                        return x;
                    }, executor));
        } finally {
            Thread.interrupted();
            gate.countDown();
            executor.shutdown();
        }
    }
}

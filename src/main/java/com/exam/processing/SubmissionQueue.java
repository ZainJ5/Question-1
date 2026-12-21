package com.exam.processing;

import com.exam.result.Result;
import com.exam.result.ResultService;
import com.exam.submission.Submission;
import com.exam.submission.SubmissionService;
import com.exam.submission.SubmissionStatus;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Producer-Consumer for exam submissions.
 * Producers (students / exam halls) call submit() to put submissions in the queue.
 * Consumer threads take them out, check them and start result generation.
 */
public class SubmissionQueue {

    // Special submission that tells a consumer to stop.
    private static final Submission STOP_SIGNAL = new Submission("STOP", "STOP", Map.of(), LocalDateTime.MIN);

    private final BlockingQueue<Submission> queue;
    private final SubmissionService submissionService;
    private final ResultService resultService;
    private final ExecutorService consumers;
    private final int consumerCount;
    private final Map<SubmissionStatus, Integer> statusCounts = new ConcurrentHashMap<>();
    private final Queue<CompletableFuture<Result>> pendingResults = new ConcurrentLinkedQueue<>();

    public SubmissionQueue(SubmissionService submissionService, ResultService resultService,
                           int queueCapacity, int consumerCount) {
        this.submissionService = submissionService;
        this.resultService = resultService;
        this.queue = new LinkedBlockingQueue<>(queueCapacity);
        this.consumerCount = consumerCount;
        this.consumers = Executors.newFixedThreadPool(consumerCount);
    }

    public void start() {
        for (int i = 0; i < consumerCount; i++) {
            consumers.submit(this::consumeSubmissions);
        }
    }

    /** Producer side: waits if the queue is full. */
    public void submit(Submission submission) throws InterruptedException {
        queue.put(submission);
    }

    /** Stops the consumers and waits until every result has been generated. */
    public void shutdown() throws InterruptedException {
        for (int i = 0; i < consumerCount; i++) {
            queue.put(STOP_SIGNAL);
        }
        consumers.shutdown();
        consumers.awaitTermination(10, TimeUnit.SECONDS);
        CompletableFuture.allOf(pendingResults.toArray(new CompletableFuture[0])).join();
    }

    public int countOf(SubmissionStatus status) {
        return statusCounts.getOrDefault(status, 0);
    }

    public int processedCount() {
        return statusCounts.values().stream().mapToInt(Integer::intValue).sum();
    }

    private void consumeSubmissions() {
        try {
            while (true) {
                Submission submission = queue.take();
                if (submission == STOP_SIGNAL) {
                    return;
                }
                handle(submission);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void handle(Submission submission) {
        SubmissionStatus status = submissionService.submit(submission);
        statusCounts.merge(status, 1, Integer::sum);
        if (status == SubmissionStatus.ACCEPTED) {
            pendingResults.add(resultService.generateResult(submission));
        }
    }
}

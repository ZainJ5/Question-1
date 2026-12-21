package com.exam.processing;

import com.exam.result.ResultService;
import com.exam.submission.Submission;
import com.exam.submission.SubmissionService;
import com.exam.submission.SubmissionStatus;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Processes many submissions at the same time on a thread pool.
 * For each submission: check it (async) -> if accepted, evaluate and save the result (async).
 */
public class ExamProcessingService {

    private final SubmissionService submissionService;
    private final ResultService resultService;
    private final ExecutorService executor;

    public ExamProcessingService(SubmissionService submissionService, ResultService resultService,
                                 int threadCount) {
        this.submissionService = submissionService;
        this.resultService = resultService;
        this.executor = Executors.newFixedThreadPool(threadCount);
    }

    public CompletableFuture<SubmissionStatus> process(Submission submission) {
        return CompletableFuture
                .supplyAsync(() -> submissionService.submit(submission), executor)
                .thenCompose(status -> status == SubmissionStatus.ACCEPTED
                        ? resultService.generateResult(submission).thenApply(result -> status)
                        : CompletableFuture.completedFuture(status));
    }

    /** Starts all submissions at once and completes when every one is finished. */
    public CompletableFuture<List<SubmissionStatus>> processAll(List<Submission> submissions) {
        List<CompletableFuture<SubmissionStatus>> futures = submissions.stream()
                .map(this::process)
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(done -> futures.stream().map(CompletableFuture::join).toList());
    }

    public void shutdown() throws InterruptedException {
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
    }
}

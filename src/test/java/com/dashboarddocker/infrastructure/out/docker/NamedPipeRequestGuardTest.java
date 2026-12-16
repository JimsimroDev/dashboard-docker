package com.dashboarddocker.infrastructure.out.docker;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

class NamedPipeRequestGuardTest {

    @Test
    void serializesRequestsWhileThePipeIsInUse() throws Exception {
        NamedPipeRequestGuard guard = new NamedPipeRequestGuard();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch firstRequestEntered = new CountDownLatch(1);
        CountDownLatch releaseFirstRequest = new CountDownLatch(1);
        CountDownLatch secondRequestAttempted = new CountDownLatch(1);
        CountDownLatch secondRequestEntered = new CountDownLatch(1);

        try {
            Future<String> firstRequest = executor.submit(() -> guard.execute(() -> {
                firstRequestEntered.countDown();
                await(releaseFirstRequest);
                return "first";
            }));

            assertThat(firstRequestEntered.await(5, TimeUnit.SECONDS)).isTrue();
            Future<String> secondRequest = executor.submit(() -> {
                secondRequestAttempted.countDown();
                return guard.execute(() -> {
                    secondRequestEntered.countDown();
                    return "second";
                });
            });

            assertThat(secondRequestAttempted.await(5, TimeUnit.SECONDS)).isTrue();
            assertThat(secondRequestEntered.await(200, TimeUnit.MILLISECONDS)).isFalse();

            releaseFirstRequest.countDown();
            assertThat(firstRequest.get(5, TimeUnit.SECONDS)).isEqualTo("first");
            assertThat(secondRequest.get(5, TimeUnit.SECONDS)).isEqualTo("second");
            assertThat(secondRequestEntered.getCount()).isZero();
        } finally {
            releaseFirstRequest.countDown();
            executor.shutdownNow();
        }
    }

    private static void await(CountDownLatch latch) throws IOException {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new IOException("Timed out waiting to release the first request");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while waiting to release the first request", exception);
        }
    }
}
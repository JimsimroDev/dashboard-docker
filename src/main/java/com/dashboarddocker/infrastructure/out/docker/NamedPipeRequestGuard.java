package com.dashboarddocker.infrastructure.out.docker;

import java.io.IOException;

final class NamedPipeRequestGuard {

    private final Object lock = new Object();

    <T> T execute(Request<T> request) throws IOException {
        synchronized (lock) {
            return request.execute();
        }
    }

    @FunctionalInterface
    interface Request<T> {
        T execute() throws IOException;
    }
}
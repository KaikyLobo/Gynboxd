package br.edu.pucgo.gynboxd.data;

import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

final class PendingRequest<T> implements HomeRepository.Request {
    private final HomeRepository.Callback<T> callback;
    private final Executor callbacks;
    private final AtomicBoolean finished = new AtomicBoolean();

    PendingRequest(HomeRepository.Callback<T> callback, Executor callbacks) {
        this.callback = callback;
        this.callbacks = callbacks;
    }

    @Override public void cancel() {
        finished.set(true);
    }

    boolean isFinished() {
        return finished.get();
    }

    void success(T value) {
        deliver(() -> callback.onSuccess(value));
    }

    void error(DataError.Kind kind, int status) {
        deliver(() -> callback.onError(new DataError(kind, status)));
    }

    private void deliver(Runnable task) {
        callbacks.execute(() -> {
            if (finished.compareAndSet(false, true)) task.run();
        });
    }
}

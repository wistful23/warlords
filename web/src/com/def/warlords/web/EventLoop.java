package com.def.warlords.web;

import org.teavm.interop.Async;
import org.teavm.interop.AsyncCallback;

import java.util.ArrayDeque;
import java.util.Deque;

class EventLoop {

    private final Deque<Runnable> queue = new ArrayDeque<>();

    private AsyncCallback<Void> waiter;

    private boolean running = true;
    private boolean secondaryLoopActive;

    void start() {
        new Thread(this::run).start();
    }

    void quit() {
        running = false;
        secondaryLoopActive = false;
        queue.clear();
        wakeUp();
    }

    void post(Runnable action) {
        if (!running) {
            return;
        }
        queue.addLast(action);
        wakeUp();
    }

    void startSecondaryLoop() {
        if (secondaryLoopActive) {
            throw new IllegalStateException("Secondary loop is already started");
        }
        secondaryLoopActive = true;
        while (running && secondaryLoopActive) {
            runNextTask();
        }
    }

    void stopSecondaryLoop() {
        if (!secondaryLoopActive) {
            throw new IllegalStateException("Secondary loop is not started");
        }
        secondaryLoopActive = false;
    }

    private void run() {
        while (running) {
            runNextTask();
        }
    }

    private void runNextTask() {
        while (running && queue.isEmpty()) {
            awaitTask();
        }
        final Runnable task = queue.pollFirst();
        if (running && task != null) {
            task.run();
        }
    }

    private void wakeUp() {
        if (waiter != null) {
            final AsyncCallback<Void> callback = waiter;
            waiter = null;
            callback.complete(null);
        }
    }

    @Async
    private native void awaitTask();

    private void awaitTask(AsyncCallback<Void> callback) {
        waiter = callback;
    }
}

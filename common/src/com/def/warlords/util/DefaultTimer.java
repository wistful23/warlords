package com.def.warlords.util;

public class DefaultTimer implements Timer {

    private static java.util.Timer timer;

    private final Runnable listener;

    private java.util.TimerTask timerTask;

    public DefaultTimer(Runnable listener) {
        this.listener = listener;
    }

    public static void release() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    @Override
    public void start(int delay) {
        stop();
        timerTask = new java.util.TimerTask() {
            @Override
            public void run() {
                listener.run();
            }
        };
        if (timer == null) {
            timer = new java.util.Timer();
        }
        timer.schedule(timerTask, delay, delay);
    }

    @Override
    public void stop() {
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
    }
}

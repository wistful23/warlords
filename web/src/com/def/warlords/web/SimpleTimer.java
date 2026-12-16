package com.def.warlords.web;

import com.def.warlords.util.Timer;
import org.teavm.jso.browser.Window;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class SimpleTimer implements Timer {

    private static final Set<SimpleTimer> activeTimers = new HashSet<>();

    private final Runnable listener;

    private Integer intervalId;

    public SimpleTimer(Runnable listener) {
        this.listener = listener;
    }

    public static void release() {
        for (final SimpleTimer timer : new ArrayList<>(activeTimers)) {
            timer.stop();
        }
    }

    @Override
    public void start(int delay) {
        stop();
        intervalId = Window.setInterval(listener::run, delay);
        activeTimers.add(this);
    }

    @Override
    public void stop() {
        if (intervalId != null) {
            activeTimers.remove(this);
            Window.clearInterval(intervalId);
            intervalId = null;
        }
    }
}

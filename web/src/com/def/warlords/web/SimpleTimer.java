package com.def.warlords.web;

import com.def.warlords.util.Timer;
import org.teavm.jso.browser.Window;

public class SimpleTimer implements Timer {

    private final Runnable listener;

    private Integer intervalId;

    public SimpleTimer(Runnable listener) {
        this.listener = listener;
    }

    @Override
    public void start(int delay) {
        stop();
        intervalId = Window.setInterval(listener::run, delay);
    }

    @Override
    public void stop() {
        if (intervalId != null) {
            Window.clearInterval(intervalId);
            intervalId = null;
        }
    }
}

package com.def.warlords.web;

import com.def.warlords.sound.Sound;
import org.teavm.jso.webaudio.AudioBuffer;
import org.teavm.jso.webaudio.AudioBufferSourceNode;
import org.teavm.jso.webaudio.AudioContext;

public class SimpleSound implements Sound {

    private final AudioContext context;
    private final AudioBuffer buffer;
    private final Runnable listener;

    private AudioBufferSourceNode source;
    private boolean finished;

    public SimpleSound(AudioContext context, AudioBuffer buffer, Runnable listener) {
        this.context = context;
        this.buffer = buffer;
        this.listener = listener;
    }

    @Override
    public void start() {
        if (source != null || finished) {
            return;
        }
        source = context.createBufferSource();
        source.setBuffer(buffer);
        source.connect(context.getDestination());
        source.setOnEnded(e -> finish(true));
        source.start();
    }

    @Override
    public void stop() {
        finish(false);
    }

    private void finish(boolean notifyListener) {
        if (finished) {
            return;
        }
        finished = true;
        if (source != null) {
            final AudioBufferSourceNode node = source;
            source = null;
            node.setOnEnded(null);
            try {
                node.stop();
            } catch (RuntimeException ignore) {
            }
            node.disconnect();
        }
        if (notifyListener) {
            listener.run();
        }
    }
}

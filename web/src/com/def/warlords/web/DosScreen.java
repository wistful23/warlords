package com.def.warlords.web;

import com.def.warlords.util.Timer;
import org.teavm.jso.canvas.CanvasRenderingContext2D;

import static com.def.warlords.control.common.Dimensions.*;

class DosScreen {

    private static final int TEXT_SIZE = 16;

    private static final int DELAY_CURSOR_ANIMATION = 200;

    private final Timer timer;

    private boolean showCursor = true;

    DosScreen(Runnable repaint) {
        this.timer = new SimpleTimer(() -> {
            showCursor = !showCursor;
            repaint.run();
        });
        timer.start(DELAY_CURSOR_ANIMATION);
    }

    void paint(CanvasRenderingContext2D context) {
        context.setFillStyle("#000000");
        context.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        context.setFont(TEXT_SIZE + "px \"DOS\", monospace");
        context.setFillStyle("#c0c0c0");
        context.fillText("Warlords Version 2.10  (c) Strategic Studies Group", 0, TEXT_SIZE);
        context.fillText("C:/GAMES/WARLORDS>" + (showCursor ? "_" : ""), 0, TEXT_SIZE * 3);
    }
}

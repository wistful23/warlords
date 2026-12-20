package com.def.warlords.web;

import com.def.warlords.control.MainController;
import com.def.warlords.game.model.DataInfo;
import com.def.warlords.graphics.BitmapImage;
import com.def.warlords.graphics.BitmapInfo;
import com.def.warlords.graphics.Graphics;
import com.def.warlords.gui.event.MouseEvent;
import com.def.warlords.platform.Platform;
import com.def.warlords.platform.PlatformHolder;
import com.def.warlords.sound.Sound;
import com.def.warlords.sound.SoundInfo;
import com.def.warlords.util.Timer;
import com.def.warlords.util.Util;
import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.dom.events.Event;
import org.teavm.jso.dom.events.Touch;
import org.teavm.jso.dom.events.TouchEvent;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.TextRectangle;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import static com.def.warlords.control.common.Dimensions.*;

public class MainView implements Platform {

    private final MainController controller = new MainController();

    private final EventLoop eventLoop = new EventLoop();
    private final Mouse mouse = new Mouse();
    private final Keyboard keyboard = new Keyboard();
    private final TouchInput touch = new TouchInput();

    private final AssetStore assets;
    private final HTMLCanvasElement canvas;
    private final CanvasRenderingContext2D context;
    private final Graphics graphics;

    private DosScreen dosScreen;

    private boolean paintScheduled;

    public MainView(AssetStore assets, HTMLCanvasElement canvas) {
        this.assets = assets;
        this.canvas = canvas;
        canvas.setWidth(SCREEN_WIDTH);
        canvas.setHeight(SCREEN_HEIGHT);
        this.context = (CanvasRenderingContext2D) canvas.getContext("2d");
        this.graphics = new SimpleGraphics(context);
    }

    public void start() {
        PlatformHolder.setPlatform(this);
        mouse.attach();
        keyboard.attach();
        touch.attach();
        eventLoop.start();
        post(controller::start);
    }

    @Override
    public void exit() {
        eventLoop.quit();
        SimpleTimer.release();
        PlatformHolder.setPlatform(null);
        dosScreen = new DosScreen(this::repaint);
        repaint();
    }

    @Override
    public InputStream openFileInputStream(String fileName) throws IOException {
        return FileStorage.openFileInputStream(fileName);
    }

    @Override
    public OutputStream openFileOutputStream(String fileName) throws IOException {
        return FileStorage.openFileOutputStream(fileName);
    }

    @Override
    public InputStream openDataInputStream(DataInfo dataInfo) throws IOException {
        return assets.openDataInputStream(dataInfo);
    }

    @Override
    public BitmapImage getBitmapImage(BitmapInfo bitmapInfo) throws IOException {
        return assets.getBitmapImage(bitmapInfo);
    }

    @Override
    public BitmapImage createBitmapImage(int width, int height) {
        return new SimpleBitmapImage(width, height);
    }

    @Override
    public Sound getSound(SoundInfo soundInfo, Runnable listener) throws IOException {
        return assets.getSound(soundInfo, () -> post(listener));
    }

    @Override
    public void startSecondaryLoop() {
        eventLoop.startSecondaryLoop();
    }

    @Override
    public void stopSecondaryLoop() {
        eventLoop.stopSecondaryLoop();
    }

    @Override
    public void invokeLater(Runnable action, int delay) {
        Window.setTimeout(() -> post(action), Math.max(0, delay));
    }

    @Override
    public Timer createTimer(Runnable listener) {
        return new SimpleTimer(listener);
    }

    @Override
    public boolean isVirtualKeyboardRequired() {
        return isCoarsePointer();
    }

    private void post(Runnable action) {
        eventLoop.post(() -> {
            repaint();
            action.run();
        });
    }

    private void repaint() {
        if (paintScheduled) {
            return;
        }
        paintScheduled = true;
        Window.requestAnimationFrame(timestamp -> {
            paintScheduled = false;
            paint();
        });
    }

    private void paint() {
        if (dosScreen != null) {
            dosScreen.paint(context);
            return;
        }
        controller.paint(graphics);
        mouse.paint(graphics);
    }

    private static int toCanvasX(double clientX, TextRectangle rect) {
        return rect.getWidth() > 0 ? (int) ((clientX - rect.getLeft()) * SCREEN_WIDTH / rect.getWidth()) : 0;
    }

    private static int toCanvasY(double clientY, TextRectangle rect) {
        return rect.getHeight() > 0 ? (int) ((clientY - rect.getTop()) * SCREEN_HEIGHT / rect.getHeight()) : 0;
    }

    @JSBody(script = "return window.matchMedia('(pointer: coarse)').matches;")
    private static native boolean isCoarsePointer();

    private final class Mouse {

        private SimpleMouseEvent event;
        private boolean released = true;

        void attach() {
            canvas.addEventListener("contextmenu", Event::preventDefault);
            canvas.onMouseDown(e -> {
                e.preventDefault();
                final SimpleMouseEvent mouseEvent = update(e);
                post(() -> controller.mousePressed(mouseEvent));
            });
            canvas.onMouseUp(e -> {
                e.preventDefault();
                final SimpleMouseEvent mouseEvent = update(e);
                post(() -> controller.mouseReleased(mouseEvent));
            });
            canvas.onMouseMove(e -> {
                final SimpleMouseEvent mouseEvent = update(e);
                if (!released) {
                    post(() -> controller.mouseDragged(mouseEvent));
                } else {
                    repaint();
                }
            });
            canvas.onMouseLeave(e -> {
                event = null;
                released = true;
                repaint();
            });
        }

        boolean isReleased() {
            return released;
        }

        void paint(Graphics g) {
            if (event != null) {
                controller.drawCursor(g, event);
            }
        }

        void updateKeyModifiers(int modifiers) {
            if (event != null) {
                event = new SimpleMouseEvent(event, modifiers);
            }
        }

        private SimpleMouseEvent update(org.teavm.jso.dom.events.MouseEvent e) {
            final TextRectangle rect = canvas.getBoundingClientRect();
            final int x = toCanvasX(e.getClientX(), rect);
            final int y = toCanvasY(e.getClientY(), rect);
            event = new SimpleMouseEvent(x, y, e);
            released = e.getButtons() == 0;
            return event;
        }
    }

    private final class Keyboard {

        void attach() {
            final Window window = Window.current();
            window.onKeyDown(e -> {
                final SimpleKeyEvent keyEvent = new SimpleKeyEvent(e);
                mouse.updateKeyModifiers(keyEvent.getModifiers());
                post(() -> controller.keyPressed(keyEvent, mouse.isReleased()));
            });
            window.onKeyUp(e -> {
                mouse.updateKeyModifiers(SimpleKeyEvent.getModifiers(e));
                repaint();
            });
        }
    }

    private final class TouchInput {

        private static final long DOUBLE_TAP_TIMEOUT_MS = 300;

        private Integer touchId;
        private long lastUpEventTime;
        private int clickCount;

        void attach() {
            canvas.onTouchStart(e -> {
                e.preventDefault();
                if (touchId != null || e.getChangedTouches().getLength() == 0) {
                    return;
                }
                final Touch touch = e.getChangedTouches().get(0);
                touchId = touch.getIdentifier();
                if (Util.uptimeMillis() - lastUpEventTime < DOUBLE_TAP_TIMEOUT_MS) {
                    ++clickCount;
                } else {
                    clickCount = 1;
                }
                final MouseEvent mouseEvent = toMouseEvent(touch, clickCount);
                post(() -> controller.mousePressed(mouseEvent));
            });
            canvas.onTouchMove(e -> {
                e.preventDefault();
                final Touch touch = findTouch(e);
                if (touch == null) {
                    return;
                }
                final MouseEvent mouseEvent = toMouseEvent(touch, 0);
                post(() -> controller.mouseDragged(mouseEvent));
            });
            canvas.onTouchEnd(e -> {
                e.preventDefault();
                final Touch touch = findTouch(e);
                if (touch == null) {
                    return;
                }
                touchId = null;
                lastUpEventTime = Util.uptimeMillis();
                final MouseEvent mouseEvent = toMouseEvent(touch, 0);
                post(() -> controller.mouseReleased(mouseEvent));
            });
            canvas.onTouchCancel(e -> {
                e.preventDefault();
                final Touch touch = findTouch(e);
                if (touch == null) {
                    return;
                }
                touchId = null;
                final MouseEvent mouseEvent = toMouseEvent(touch, 0);
                post(() -> controller.mouseReleased(mouseEvent));
            });
        }

        private Touch findTouch(TouchEvent e) {
            if (touchId == null) {
                return null;
            }
            final JSArrayReader<Touch> touches = e.getChangedTouches();
            for (int i = 0; i < touches.getLength(); ++i) {
                final Touch touch = touches.get(i);
                if (touch.getIdentifier() == touchId) {
                    return touch;
                }
            }
            return null;
        }

        private MouseEvent toMouseEvent(Touch touch, int count) {
            final TextRectangle rect = canvas.getBoundingClientRect();
            return new MouseEvent(toCanvasX(touch.getClientX(), rect), toCanvasY(touch.getClientY(), rect), count);
        }
    }
}

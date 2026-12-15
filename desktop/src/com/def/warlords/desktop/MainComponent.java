package com.def.warlords.desktop;

import com.def.warlords.control.MainController;
import com.def.warlords.game.model.DataInfo;
import com.def.warlords.graphics.BitmapImage;
import com.def.warlords.graphics.BitmapInfo;
import com.def.warlords.graphics.Graphics;
import com.def.warlords.platform.Platform;
import com.def.warlords.platform.PlatformHolder;
import com.def.warlords.sound.Sound;
import com.def.warlords.sound.SoundInfo;
import com.def.warlords.util.Util;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.EventQueue;
import java.awt.Point;
import java.awt.SecondaryLoop;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import static com.def.warlords.control.common.Dimensions.*;

/**
 * @author wistful23
 * @version 1.23
 */
public class MainComponent extends JComponent implements Platform {

    private final MainController controller = new MainController();

    private final Mouse mouse = new Mouse();

    private SecondaryLoop secondaryLoop;

    static {
        ImageIO.setUseCache(false);
    }

    public MainComponent() {
        setSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        setFocusable(true);
        addKeyListener(new Keyboard());
    }

    public void start() {
        PlatformHolder.setPlatform(this);
        controller.start();
    }

    @Override
    public void exit() {
        System.exit(0);
    }

    @Override
    public InputStream openFileInputStream(String fileName) throws IOException {
        return new FileInputStream(fileName);
    }

    @Override
    public OutputStream openFileOutputStream(String fileName) throws IOException {
        return new FileOutputStream(fileName);
    }

    @Override
    public InputStream openDataInputStream(DataInfo dataInfo) throws IOException {
        return getResourceAsStream(dataInfo.getFileName());
    }

    @Override
    public BitmapImage getBitmapImage(BitmapInfo bitmapInfo) throws IOException {
        final BufferedImage image = ImageIO.read(getResourceAsStream("img/" + bitmapInfo.getFileName()));
        if (image == null) {
            throw new FileNotFoundException("Image is not found: " + bitmapInfo);
        }
        return new SimpleBitmapImage(image);
    }

    @Override
    public BitmapImage createBitmapImage(int width, int height) {
        return new SimpleBitmapImage(width, height);
    }

    @Override
    public Sound getSound(SoundInfo soundInfo, Runnable listener) throws IOException {
        final SimpleSound sound = new SimpleSound();
        sound.init(getResourceAsStream("sound/" + soundInfo.getFileName()), listener, this::repaint);
        return sound;
    }

    private InputStream getResourceAsStream(String fileName) throws IOException {
        final InputStream in = getClass().getResourceAsStream("/" + fileName);
        if (in == null) {
            throw new FileNotFoundException("Resource is not found: " + fileName);
        }
        return in;
    }

    @Override
    public void startSecondaryLoop() {
        if (secondaryLoop != null) {
            throw new IllegalStateException("Secondary loop is already started");
        }
        secondaryLoop = getToolkit().getSystemEventQueue().createSecondaryLoop();
        if (!secondaryLoop.enter()) {
            throw new IllegalStateException("Cannot start secondary loop");
        }
    }

    @Override
    public void stopSecondaryLoop() {
        if (secondaryLoop == null) {
            throw new IllegalStateException("Secondary loop is not started");
        }
        if (!secondaryLoop.exit()) {
            throw new IllegalStateException("Cannot stop secondary loop");
        }
        secondaryLoop = null;
    }

    @Override
    public void invokeLater(Runnable action, int delay) {
        if (delay > 0) {
            final Timer timer = new Timer(delay, (ActionEvent e) -> {
                repaint();
                action.run();
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            EventQueue.invokeLater(action);
            repaint();
        }
    }

    @Override
    public boolean isVirtualKeyboardRequired() {
        return false;
    }

    @Override
    public void paint(java.awt.Graphics g) {
        final Graphics graphics = new SimpleGraphics(g);
        controller.paint(graphics);
        mouse.paint(graphics);
    }

    private final class Mouse extends MouseAdapter {

        private static final long MIN_PAINT_INTERVAL_MS = 16;

        private static final int BUTTON_DOWN_MASK =
                MouseEvent.BUTTON1_DOWN_MASK | MouseEvent.BUTTON2_DOWN_MASK | MouseEvent.BUTTON3_DOWN_MASK;

        private SimpleMouseEvent event;
        private boolean released = true;

        private long lastPaintTime = 0;

        private Mouse() {
            final BufferedImage emptyImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
            setCursor(getToolkit().createCustomCursor(emptyImage, new Point(), ""));
            addMouseListener(this);
            addMouseMotionListener(this);
        }

        public boolean isReleased() {
            return released;
        }

        public void paint(Graphics g) {
            if (event == null) {
                return;
            }
            controller.drawCursor(g, event);
        }

        public void updateKeyModifiers(int modifiers) {
            if (event != null) {
                event = new SimpleMouseEvent(event, modifiers);
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            repaint();
            controller.mousePressed(update(e));
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            repaint();
            controller.mouseReleased(update(e));
        }

        @Override
        public void mouseExited(MouseEvent e) {
            repaint();
            event = null;
            released = true;
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            repaintOnMove();
            controller.mouseDragged(update(e));
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            repaintOnMove();
            update(e);
        }

        private SimpleMouseEvent update(MouseEvent e) {
            released = (e.getModifiersEx() & BUTTON_DOWN_MASK) == 0;
            event = new SimpleMouseEvent(e);
            return event;
        }

        private void repaintOnMove() {
            final long now = Util.uptimeMillis();
            if (now - lastPaintTime >= MIN_PAINT_INTERVAL_MS) {
                lastPaintTime = now;
                repaint();
            }
        }
    }

    private final class Keyboard extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {
            repaint();
            mouse.updateKeyModifiers(e.getModifiersEx());
            controller.keyPressed(new SimpleKeyEvent(e), mouse.isReleased());
        }

        @Override
        public void keyReleased(KeyEvent e) {
            repaint();
            mouse.updateKeyModifiers(e.getModifiersEx());
        }
    }
}

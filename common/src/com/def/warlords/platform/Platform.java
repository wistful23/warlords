package com.def.warlords.platform;

import com.def.warlords.graphics.BitmapImage;
import com.def.warlords.sound.Sound;
import com.def.warlords.util.DefaultTimer;
import com.def.warlords.util.Timer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Platform-specific features.
 *
 * @author wistful23
 * @version 1.23
 */
public interface Platform {

    void exit();

    InputStream getResourceAsStream(String fileName) throws IOException;

    InputStream openFileInputStream(String fileName) throws IOException;
    OutputStream openFileOutputStream(String fileName) throws IOException;

    BitmapImage getBitmapImage(String fileName) throws IOException;
    BitmapImage createBitmapImage(int width, int height);

    Sound getSound(String fileName, Runnable listener) throws IOException;

    void startSecondaryLoop();
    void stopSecondaryLoop();

    void invokeLater(Runnable action, int delay);

    default Timer createTimer(Runnable listener) {
        return new DefaultTimer(listener);
    }

    boolean isVirtualKeyboardRequired();
}

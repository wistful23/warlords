package com.def.warlords.platform;

import com.def.warlords.graphics.BitmapImage;
import com.def.warlords.sound.Sound;

import java.io.IOException;
import java.io.InputStream;

/**
 * Platform-specific features.
 *
 * @author wistful23
 * @version 1.23
 */
public interface Platform {

    void exit();

    String getAppDirPath();

    InputStream getResourceAsStream(String fileName) throws IOException;

    BitmapImage getBitmapImage(String fileName) throws IOException;
    BitmapImage createBitmapImage(int width, int height);

    Sound getSound(String fileName, Runnable listener) throws IOException;

    void startSecondaryLoop();
    void stopSecondaryLoop();

    void invokeLater(Runnable action, int delay);

    boolean isVirtualKeyboardRequired();
}

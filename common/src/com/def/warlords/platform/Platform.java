package com.def.warlords.platform;

import com.def.warlords.game.model.DataInfo;
import com.def.warlords.graphics.BitmapImage;
import com.def.warlords.graphics.BitmapInfo;
import com.def.warlords.sound.Sound;
import com.def.warlords.sound.SoundInfo;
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

    InputStream openFileInputStream(String fileName) throws IOException;
    OutputStream openFileOutputStream(String fileName) throws IOException;

    InputStream openDataInputStream(DataInfo dataInfo) throws IOException;

    BitmapImage getBitmapImage(BitmapInfo bitmapInfo) throws IOException;
    BitmapImage createBitmapImage(int width, int height);

    Sound getSound(SoundInfo soundInfo, Runnable listener) throws IOException;

    void startSecondaryLoop();
    void stopSecondaryLoop();

    void invokeLater(Runnable action, int delay);

    default Timer createTimer(Runnable listener) {
        return new DefaultTimer(listener);
    }

    boolean isVirtualKeyboardRequired();
}

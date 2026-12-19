package com.def.warlords.web;

import com.def.warlords.game.model.DataInfo;
import com.def.warlords.graphics.BitmapImage;
import com.def.warlords.graphics.BitmapInfo;
import com.def.warlords.sound.Sound;
import com.def.warlords.sound.SoundInfo;
import org.teavm.jso.ajax.XMLHttpRequest;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLImageElement;
import org.teavm.jso.typedarrays.ArrayBuffer;
import org.teavm.jso.typedarrays.Int8Array;
import org.teavm.jso.webaudio.AudioBuffer;
import org.teavm.jso.webaudio.AudioContext;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

public class AssetStore {

    public interface LoadListener {
        void onProgress(int loaded, int total);
        void onComplete();
        void onError(String message);
    }

    private static final String DATA_PREFIX = "data/";

    private static final int TOTAL_COUNT = DataInfo.COUNT + BitmapInfo.COUNT + SoundInfo.COUNT;

    private final byte[][] dataFiles = new byte[DataInfo.COUNT][];
    private final SimpleBitmapImage[] images = new SimpleBitmapImage[BitmapInfo.COUNT];
    private final AudioBuffer[] sounds = new AudioBuffer[SoundInfo.COUNT];

    private final AudioContext audioContext = createAudioContext();

    private int loadedCount;
    private boolean failed;

    public void load(LoadListener listener) {
        loadedCount = 0;
        failed = false;
        for (final DataInfo info : DataInfo.values()) {
            loadData(info, listener);
        }
        for (final BitmapInfo info : BitmapInfo.values()) {
            loadImage(info, listener);
        }
        for (final SoundInfo info : SoundInfo.values()) {
            loadSound(info, listener);
        }
    }

    public InputStream openDataInputStream(DataInfo dataInfo) throws IOException {
        final byte[] data = dataFiles[dataInfo.ordinal()];
        if (data == null) {
            throw new FileNotFoundException("Data is not found: " + dataInfo);
        }
        return new ByteArrayInputStream(data);
    }

    public BitmapImage getBitmapImage(BitmapInfo bitmapInfo) throws IOException {
        final SimpleBitmapImage image = images[bitmapInfo.ordinal()];
        if (image == null) {
            throw new FileNotFoundException("Image is not found: " + bitmapInfo);
        }
        return image;
    }

    public Sound getSound(SoundInfo soundInfo, Runnable listener) throws IOException {
        if (audioContext == null) {
            return null;
        }
        final AudioBuffer buffer = sounds[soundInfo.ordinal()];
        if (buffer == null) {
            throw new FileNotFoundException("Sound is not found: " + soundInfo);
        }
        return new SimpleSound(audioContext, buffer, listener);
    }

    private void loadData(DataInfo dataInfo, LoadListener listener) {
        final XMLHttpRequest xhr = new XMLHttpRequest();
        xhr.open("GET", DATA_PREFIX + dataInfo.getFileName(), true);
        xhr.setResponseType("arraybuffer");
        xhr.onLoad(e -> {
            if (isHttpSuccess(xhr)) {
                final ArrayBuffer buffer = (ArrayBuffer) xhr.getResponse();
                dataFiles[dataInfo.ordinal()] = new Int8Array(buffer).copyToJavaArray();
                onAssetLoaded(listener);
            } else {
                onAssetFailed("Failed to load data: " + dataInfo + " (HTTP " + xhr.getStatus() + ")", listener);
            }
        });
        xhr.onError(e -> onAssetFailed("Network error loading data: " + dataInfo, listener));
        xhr.send();
    }

    private void loadImage(BitmapInfo bitmapInfo, LoadListener listener) {
        final HTMLImageElement img = (HTMLImageElement) HTMLDocument.current().createElement("img");
        img.addEventListener("load", e -> {
            images[bitmapInfo.ordinal()] = new SimpleBitmapImage(img);
            onAssetLoaded(listener);
        });
        img.addEventListener("error", e -> onAssetFailed("Failed to load image: " + bitmapInfo, listener));
        img.setSrc(DATA_PREFIX + "img/" + bitmapInfo.getFileName());
    }

    private void loadSound(SoundInfo soundInfo, LoadListener listener) {
        if (audioContext == null) {
            onAssetLoaded(listener);
            return;
        }
        final XMLHttpRequest xhr = new XMLHttpRequest();
        xhr.open("GET", DATA_PREFIX + "sound/" + soundInfo.getFileName(), true);
        xhr.setResponseType("arraybuffer");
        xhr.onLoad(e -> {
            if (isHttpSuccess(xhr)) {
                final ArrayBuffer buffer = (ArrayBuffer) xhr.getResponse();
                audioContext.decodeAudioData(buffer, decoded -> {
                    sounds[soundInfo.ordinal()] = decoded;
                    onAssetLoaded(listener);
                }, error -> onAssetFailed("Failed to decode sound: " + soundInfo, listener));
            } else {
                onAssetFailed("Failed to load sound: " + soundInfo + " (HTTP " + xhr.getStatus() + ")", listener);
            }
        });
        xhr.onError(e -> onAssetFailed("Network error loading sound: " + soundInfo, listener));
        xhr.send();
    }

    private void onAssetLoaded(LoadListener listener) {
        if (failed) {
            return;
        }
        ++loadedCount;
        listener.onProgress(loadedCount, TOTAL_COUNT);
        if (loadedCount == TOTAL_COUNT) {
            listener.onComplete();
        }
    }

    private void onAssetFailed(String message, LoadListener listener) {
        if (failed) {
            return;
        }
        failed = true;
        listener.onError(message);
    }

    private static AudioContext createAudioContext() {
        try {
            return new AudioContext();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static boolean isHttpSuccess(XMLHttpRequest xhr) {
        final int status = xhr.getStatus();
        return status >= 200 && status < 300;
    }
}

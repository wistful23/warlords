package com.def.warlords.web;

import com.def.warlords.util.Logger;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public class Main {

    public static void main(String[] args) {
        final HTMLDocument document = HTMLDocument.current();
        final HTMLCanvasElement canvas = (HTMLCanvasElement) document.getElementById("canvas");
        final HTMLElement startButton = document.getElementById("start");
        startButton.onClick(e -> {
            startButton.setHidden(true);
            canvas.setHidden(false);
            final AssetStore assets = new AssetStore();
            assets.load(new AssetStore.LoadListener() {
                @Override
                public void onProgress(int loaded, int total) {
                }

                @Override
                public void onComplete() {
                    new MainView(assets, canvas).start();
                }

                @Override
                public void onError(String message) {
                    Logger.error(message);
                }
            });
        });
    }
}

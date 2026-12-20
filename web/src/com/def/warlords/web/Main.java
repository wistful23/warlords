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
        final HTMLElement progressBar = document.getElementById("progress");
        final HTMLElement progressFill = document.getElementById("progress-fill");
        final HTMLElement errorLabel = document.getElementById("error");
        startButton.onClick(e -> {
            startButton.setHidden(true);
            progressBar.setHidden(false);
            final AssetStore assets = new AssetStore();
            assets.load(new AssetStore.LoadListener() {
                @Override
                public void onProgress(int loaded, int total) {
                    progressFill.getStyle().setProperty("width", (loaded * 100 / total) + "%");
                }

                @Override
                public void onComplete() {
                    progressBar.setHidden(true);
                    canvas.setHidden(false);
                    new MainView(assets, canvas).start();
                }

                @Override
                public void onError(String message) {
                    Logger.error(message);
                    progressBar.setHidden(true);
                    errorLabel.setTextContent(message);
                    errorLabel.setHidden(false);
                }
            });
        });
    }
}

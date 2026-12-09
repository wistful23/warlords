package com.def.warlords.web;

import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLDocument;

import static com.def.warlords.control.common.Dimensions.*;

public class Main {

    public static void main(String[] args) {
        final HTMLCanvasElement canvas =
                (HTMLCanvasElement) HTMLDocument.current().getElementById("canvas");
        canvas.setWidth(SCREEN_WIDTH);
        canvas.setHeight(SCREEN_HEIGHT);
        final CanvasRenderingContext2D ctx = (CanvasRenderingContext2D) canvas.getContext("2d");
        ctx.setFillStyle("#0000ff");
        ctx.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
    }
}

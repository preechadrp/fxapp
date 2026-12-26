package com.example.fxapp;

import javafx.application.Application;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

/**
 * App 1: JavaFX window with a WebView that opens App 2 (fxwebapp)
 * and exposes {@link FxBridge} to JavaScript as {@code window.fxBridge}.
 */
public class MainApp extends Application {

    /** Default URL of App 2; override with -Dweb.url=... */
    private static final String DEFAULT_URL = "http://localhost:8080/";

    /**
     * Keep a strong reference to the bridge. JSObject.setMember holds only a weak
     * reference, so a bridge created inline would be garbage collected and the
     * calls from JavaScript would silently stop working.
     */
    private FxBridge bridge;

    @Override
    public void start(Stage stage) {
        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();
        bridge = new FxBridge(stage);

        // Inject the bridge every time a page finishes loading (each load gets a new window object).
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("fxBridge", bridge);
                // Tell the page that the bridge is ready (optional hook used by the web page).
                engine.executeScript("if (window.onFxBridgeReady) { window.onFxBridgeReady(); }");
            } else if (newState == Worker.State.FAILED) {
                engine.loadContent("""
                        <html><body style="font-family:sans-serif;padding:24px">
                        <h2>Cannot open %s</h2>
                        <p>Start fxwebapp first (mvn spring-boot:run), then press F5.</p>
                        </body></html>""".formatted(url()));
            }
        });

        // F5 = reload
        Scene scene = new Scene(webView, 900, 600);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.F5) {
                engine.load(url());
            }
        });

        stage.setTitle("fxapp - JavaFX WebView");
        stage.setScene(scene);
        stage.show();

        engine.load(url());
    }

    private static String url() {
        return System.getProperty("web.url", DEFAULT_URL);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

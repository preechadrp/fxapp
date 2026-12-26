package com.example.fxapp;

import javafx.application.Application;
import javafx.concurrent.Worker;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSException;
import netscape.javascript.JSObject;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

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

        // Toolbar: send a message from Java to the web page (Java -> JavaScript)
        TextField fxMessage = new TextField("hello fxwebapp");
        fxMessage.setPrefColumnCount(30);
        Label sendStatus = new Label();
        Button sendToWebBtn = new Button("ส่งไปยังเว็บ");
        Runnable sendToWeb = () -> sendStatus.setText(sendToWeb(engine, fxMessage.getText()));
        sendToWebBtn.setOnAction(e -> sendToWeb.run());
        fxMessage.setOnAction(e -> sendToWeb.run());   // Enter in the text field

        HBox toolbar = new HBox(8, new Label("ข้อความถึงเว็บ:"), fxMessage, sendToWebBtn, sendStatus);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(8));
        toolbar.setStyle("-fx-background-color: #eceff1;");

        BorderPane root = new BorderPane(webView);
        root.setTop(toolbar);

        // F5 = reload
        Scene scene = new Scene(root, 900, 600);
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

    /**
     * Calls the page's JavaScript function {@code window.receiveFromFx(text)}.
     * Uses JSObject.call instead of building a script string, so quotes or
     * other characters in the text cannot break (or inject into) the script.
     * Must run on the FX thread; here it is called from button handlers, which already are.
     */
    private static String sendToWeb(WebEngine engine, String text) {
        try {
            Object ready = engine.executeScript("typeof window.receiveFromFx === 'function'");
            if (!Boolean.TRUE.equals(ready)) {
                return "หน้าเว็บยังไม่พร้อม (ไม่พบ receiveFromFx)";
            }
            JSObject window = (JSObject) engine.executeScript("window");
            window.call("receiveFromFx", text);
            return "ส่งแล้ว";
        } catch (JSException e) {
            return "ส่งไม่สำเร็จ: " + e.getMessage();
        }
    }

    /**
     * URL of App 2, first match wins:
     * <ol>
     *   <li>system property {@code -Dweb.url=...}</li>
     *   <li>{@code web.url} in {@code fxapp.properties} next to the jar (or the classes folder)</li>
     *   <li>{@link #DEFAULT_URL}</li>
     * </ol>
     */
    private static String url() {
        String fromSystem = System.getProperty("web.url");
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem.trim();
        }
        Path config = appDir().resolve("fxapp.properties");
        if (Files.isRegularFile(config)) {
            Properties props = new Properties();
            try (Reader reader = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
                props.load(reader);
                String fromFile = props.getProperty("web.url");
                if (fromFile != null && !fromFile.isBlank()) {
                    return fromFile.trim();
                }
            } catch (IOException e) {
                System.err.println("[fxapp] cannot read " + config + ": " + e.getMessage());
            }
        }
        return DEFAULT_URL;
    }

    /** Folder that holds fxapp.jar (or target/classes when run from the IDE / exec:exec). */
    private static Path appDir() {
        try {
            Path location = Path.of(MainApp.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return Files.isDirectory(location) ? location : location.getParent();
        } catch (Exception e) {
            return Path.of("").toAbsolutePath();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

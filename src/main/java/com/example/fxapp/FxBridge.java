package com.example.fxapp;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

/**
 * Object exposed to JavaScript as {@code window.fxBridge}.
 * The class and the methods called from JavaScript must be public.
 *
 * <p>Calls from JavaScript run on the JavaFX Application Thread, the same thread that
 * paints the WebView. Long work done there freezes the page (no spinner, no repaint),
 * so the work runs on a background thread and the result goes back through a callback.
 */
public class FxBridge {

    private final Stage owner;

    public FxBridge(Stage owner) {
        this.owner = owner;
    }

    /**
     * Called from JavaScript:
     * <pre>window.fxBridge.showMessage("hello fxapp", function (reply, error) { ... })</pre>
     * Returns immediately; {@code callback} is called later with (reply, null) or (null, error).
     */
    public void showMessage(String message, JSObject callback) {
        System.out.println("[fxapp] received from web: " + message);

        // Background thread: the FX thread stays free, so the page can show its spinner.
        Thread.startVirtualThread(() -> {
            try {
                // Simulate long-running work
                Thread.sleep(3000L);

                String reply = "fxapp ได้รับข้อความแล้ว: " + message;

                // JSObject and UI may only be touched on the FX thread.
                Platform.runLater(() -> {
                    callback.call("call", null, reply, null);   // hide spinner, show reply
                    showPopup(message);
                });
            } catch (Exception e) {
                Platform.runLater(() -> callback.call("call", null, null, String.valueOf(e.getMessage())));
            }
        });
    }

    private void showPopup(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(owner);
        alert.setTitle("fxapp");
        alert.setHeaderText("ข้อความจาก fxwebapp");
        alert.setContentText(message);
        alert.showAndWait();
    }
}

package com.example.fxapp;

/**
 * Main class of the runnable jar.
 *
 * <p>When the main class itself extends {@code javafx.application.Application} and JavaFX is
 * on the classpath (not the module path), Java refuses to start with
 * "JavaFX runtime components are missing". Starting from a plain class avoids that check.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        MainApp.main(args);
    }
}

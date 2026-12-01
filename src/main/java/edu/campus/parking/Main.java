package edu.campus.parking;

import edu.campus.parking.app.ConsoleDemo;
import edu.campus.parking.app.ParkingApp;
import javafx.application.Application;

import java.util.Arrays;

/**
 * Runnable entry point.
 * <ul>
 *   <li>no arguments: starts the JavaFX GUI</li>
 *   <li>{@code --console}: runs the scripted demonstration that exercises all six patterns</li>
 * </ul>
 * This class deliberately does not extend {@link Application}, so the app also starts when
 * JavaFX is on the class path (e.g. running Main directly from NetBeans).
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--console")) {
            new ConsoleDemo(System.out).run();
        } else {
            Application.launch(ParkingApp.class, args);
        }
    }
}

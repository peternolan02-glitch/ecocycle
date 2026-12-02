/*
 * EcoCycle - SDG 12 Responsible Consumption and Production
 *
 * Author  : Peter Nolan (24338893)   (launcher)
 * Package : ecocycle
 * Purpose : The single entry point of the application. It opens the main menu.
 */
package ecocycle;

import javax.swing.SwingUtilities;

/**
 * The single entry point of the application.
 */
public class EcoCycleApp {

    /**
     * Starts the program by opening the main menu on Swing's Event Dispatch
     * Thread, which is the thread where all Swing windows must be created.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenuGUI().setVisible(true));
    }
}

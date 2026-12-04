package it.polimi.ingsw.galaxytrucker.network;

import it.polimi.ingsw.galaxytrucker.view.tui.TUI;
import it.polimi.ingsw.galaxytrucker.view.GUIMain;
import javafx.application.Application;

import java.util.Scanner;

/**
 * Entry point for launching the Galaxy Trucker client.
 * <p>
 * At startup, the user is prompted to choose between a textual user interface (TUI)
 * or a graphical user interface (GUI). If no input or an invalid option is provided,
 * the TUI is launched by default.
 * </p>
 *
 * @author boccolini
 * @author teobotti
 */
public class StartClient {

    /**
     * Starts the Galaxy Trucker client application.
     * <p>
     * Prompts the user to choose between TUI and GUI. Based on the input,
     * either {@link TUI} or {@link GUIMain} is launched.
     * </p>
     *
     * @param args command-line arguments (ignored)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to Galaxy Trucker!");
        System.out.println("Choose an interface:");
        System.out.println("1) TUI (default)");
        System.out.println("2) GUI");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "", "1" -> {
                TUI tui = new TUI();
                tui.startTUI();
            }
            case "2" -> Application.launch(GUIMain.class);
            default -> System.out.println("Invalid choice. Please restart and enter 1 or 2.");
        }
    }
}

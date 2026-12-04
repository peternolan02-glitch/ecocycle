/*
 * EcoCycle - SDG 12 Responsible Consumption and Production
 *
 * Author  : Jamie Stackpoole (25130340)   (main menu)
 * Author  : Peter Nolan (24338893)   (EcoCycleApp launcher, below)
 * Purpose : The main menu plus the tiny launcher that opens it. They share a
 *           file because the launcher's whole job is to show this screen.
 *
 * NOTE ON OUR FILE LAYOUT
 *   We keep the number of files small on purpose (14 files for the whole
 *   project). Java allows only one public class per file, so classes that
 *   belong together share a file - the extra classes are package-private,
 *   because nothing outside their own package ever uses them.
 */
package ecocycle;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import footprint.FootprintMenuGUI;
import footprint.FootprintManager;
import marketplace.MarketplaceManager;
import marketplace.MarketplaceMenuGUI;
import recycling.RecycleMenuGUI;
import recycling.WasteManager;

/**
 * The landing screen. Opens the section menu of whichever button is pressed.
 *
 * <p>The three managers are static so there is exactly one of each while the
 * application runs. If they were normal fields, going back to the main menu
 * would create fresh empty managers and the user's data would disappear.</p>
 */
public class MainMenuGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Section A data, alive for the whole application run. */
    private static final WasteManager WASTE_MANAGER = new WasteManager();

    /** Section B data, alive for the whole application run. */
    private static final FootprintManager FOOTPRINT_MANAGER = new FootprintManager();

    /** Section C data, alive for the whole application run. */
    private static final MarketplaceManager MARKET_MANAGER = new MarketplaceManager();

    /** Builds the main menu window. */
    public MainMenuGUI() {
        super("EcoCycle - Main Menu");
        setSize(650, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.PANEL_BG);

        getContentPane().add(
                AppTheme.createHeader("EcoCycle",
                        "Waste less. Measure your impact. Reuse what you have. - SDG 12"),
                BorderLayout.NORTH);

        /* The three section buttons plus Exit, stacked in a column. */
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 8, 8));
        buttonPanel.setBackground(AppTheme.PANEL_BG);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 70, 20, 70));

        JButton recyclingButton = AppTheme.createButton("1. Waste & Recycling Tracker");
        JButton footprintButton = AppTheme.createButton("2. Carbon Footprint Logger");
        JButton marketButton = AppTheme.createButton("3. Reuse Marketplace");
        JButton exitButton = AppTheme.createButton("Exit");

        recyclingButton.addActionListener(e ->
                openSection(new RecycleMenuGUI(WASTE_MANAGER)));
        footprintButton.addActionListener(e ->
                openSection(new FootprintMenuGUI(FOOTPRINT_MANAGER)));
        marketButton.addActionListener(e ->
                openSection(new MarketplaceMenuGUI(MARKET_MANAGER)));
        exitButton.addActionListener(e -> dispose());

        buttonPanel.add(recyclingButton);
        buttonPanel.add(footprintButton);
        buttonPanel.add(marketButton);
        buttonPanel.add(exitButton);

        getContentPane().add(buttonPanel, BorderLayout.CENTER);
    }

    /**
     * Opens another screen and closes this one, so only one window is on
     * screen at a time.
     *
     * @param nextScreen the window to show
     */
    private void openSection(JFrame nextScreen) {
        nextScreen.setVisible(true);
        dispose();
    }
}

// EcoCycleApp - package-private launcher: all it does is open the menu above.
/**
 * The single entry point of the application.
 */
class EcoCycleApp {

    /**
     * Starts the program by opening the main menu.
     *
     * <p>invokeLater runs the code on Swing's Event Dispatch Thread, which is
     * the thread where all Swing windows must be created.</p>
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenuGUI().setVisible(true));
    }
}

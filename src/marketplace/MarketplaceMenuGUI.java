/*
 * EcoCycle - SDG 12 Responsible Consumption and Production
 * Checkpoint 3 - working section
 *
 * Author  : Peter Nolan (24338893)
 * Package : marketplace  (Section C)
 * Purpose : Section C's three screens in one file: the section menu first,
 *           then the two forms it opens. They hand control to each other, so
 *           they belong together. Only the menu is public - the forms are
 *           package-private because only this section uses them.
 */
package marketplace;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import ecocycle.AppTheme;
import ecocycle.MainMenuGUI;
import java.awt.FlowLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.util.ArrayList;

/**
 * Menu for Section C (Reuse Marketplace).
 */
public class MarketplaceMenuGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Shared by every screen in this section. */
    private final MarketplaceManager manager;

    /**
     * Builds the section menu with a brand new manager. MainMenuGUI uses the
     * other constructor instead, so data survives going back to the main menu.
     */
    public MarketplaceMenuGUI() {
        this(new MarketplaceManager());
    }

    /**
     * Builds the section menu around a manager that already exists.
     *
     * @param manager the manager to share with every screen in this section
     */
    public MarketplaceMenuGUI(MarketplaceManager manager) {
        super("EcoCycle - Reuse Marketplace");
        this.manager = manager;
        loadOnFirstOpen();

        setSize(700, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.PANEL_BG);

        getContentPane().add(
                AppTheme.createHeader("Section C - Reuse Marketplace",
                        "Owner: Peter Nolan - donate or swap instead of throwing away"),
                BorderLayout.NORTH);

        /* The six section buttons, stacked in a column. */
        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 8, 8));
        buttonPanel.setBackground(AppTheme.PANEL_BG);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(18, 70, 18, 70));

        JButton postButton = AppTheme.createButton("1. Post a Listing");
        JButton browseButton = AppTheme.createButton("2. Browse / Search / Delete");
        JButton claimButton = AppTheme.createButton("3. Claim / Swap Requests");
        JButton mineButton = AppTheme.createButton("4. My Listings");
        JButton saveButton = AppTheme.createButton("5. Save to File");
        JButton loadButton = AppTheme.createButton("6. Load from File");

        postButton.addActionListener(e -> {
            new PostListingFormGUI(manager).setVisible(true);
            dispose();
        });
        browseButton.addActionListener(e -> {
            new BrowseListingFormGUI(manager).setVisible(true);
            dispose();
        });
        claimButton.addActionListener(e -> AppTheme.showReport(this,
                "Still Available", manager.getAvailableReport()));
        mineButton.addActionListener(e -> {
            String owner = JOptionPane.showInputDialog(this,
                    "Show listings posted by:");
            if (owner != null && !owner.trim().isEmpty()) {
                AppTheme.showReport(this, "My Listings",
                        manager.getMyListingsReport(owner.trim()));
            }
        });
        saveButton.addActionListener(e -> saveToFile());
        loadButton.addActionListener(e -> loadFromFile());

        buttonPanel.add(postButton);
        buttonPanel.add(browseButton);
        buttonPanel.add(claimButton);
        buttonPanel.add(mineButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(loadButton);

        getContentPane().add(buttonPanel, BorderLayout.CENTER);

        JButton backButton = AppTheme.createButton("< Back to Main Menu");
        backButton.addActionListener(e -> {
            new MainMenuGUI().setVisible(true);
            dispose();
        });
        JPanel bottom = new JPanel();
        bottom.setBackground(AppTheme.PANEL_BG);
        bottom.add(backButton);
        getContentPane().add(bottom, BorderLayout.SOUTH);
    }

    /**
     * Loads the saved file the first time the section opens. With no file
     * yet (or an empty one) a few demo listings are added, so the screens
     * are not blank during the demo.
     */
    private void loadOnFirstOpen() {
        if (manager.size() > 0) {
            return;
        }
        try {
            manager.loadFromFile(MarketplaceManager.DEFAULT_FILE);
        } catch (IOException ex) {
            // no file yet, which is normal on the first run
        }
        if (manager.size() == 0) {
            loadSampleData();
        }
    }

    /** Adds a few listings so the screens are not empty when the app starts. */
    private void loadSampleData() {
        manager.addListing(new DonationListing("Mia", "Oak desk", "Furniture",
                "Used", "Apartment D02"));
        manager.addListing(new SwapListing("Tom", "Python books (set of 6)",
                "Books", "Like new", "Any board games"));
        manager.addListing(new DonationListing("Mia", "Desk lamp", "Electronics",
                "Used", "Apartment D02"));
    }

    /** Writes every listing to the text file and tells the user what happened. */
    private void saveToFile() {
        try {
            int written = manager.saveToFile(MarketplaceManager.DEFAULT_FILE);
            JOptionPane.showMessageDialog(this,
                    "Saved " + written + " listings to\n"
                            + new File(MarketplaceManager.DEFAULT_FILE).getAbsolutePath(),
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save the file:\n" + ex.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Reads the text file back into the collection, after confirming. */
    private void loadFromFile() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Loading replaces everything currently on screen. Continue?",
                "Confirm load", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int loaded = manager.loadFromFile(MarketplaceManager.DEFAULT_FILE);
            String message = "Loaded " + loaded + " listings from\n"
                    + new File(MarketplaceManager.DEFAULT_FILE).getAbsolutePath();
            JOptionPane.showMessageDialog(this, message,
                    "Loaded", JOptionPane.INFORMATION_MESSAGE);
        } catch (FileNotFoundException ex) {
            JOptionPane.showMessageDialog(this,
                    "There is no saved file yet.\nPost some listings and press "
                            + "\"Save to File\" first.",
                    "Nothing to load", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not read the file:\n" + ex.getMessage(),
                    "Load failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// PostListingFormGUI - package-private form screen of this section (see the file header).
/**
 * Form used to post a new donation or swap listing.
 */
class PostListingFormGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    /** The manager this form adds listings to. */
    private final MarketplaceManager manager;

    /** The input fields, in the order they appear on screen. */
    private final JTextField ownerField = new JTextField(14);
    private final JComboBox<String> kindCombo = new JComboBox<String>(
            new String[]{"Donate", "Swap"});
    private final JTextField titleField = new JTextField(18);
    private final JComboBox<String> categoryCombo = new JComboBox<String>(
            new String[]{"Furniture", "Electronics", "Books", "Clothing", "Other"});
    private final JComboBox<String> conditionCombo = new JComboBox<String>(
            new String[]{"New", "Like new", "Used", "For parts"});
    private final JTextField pickupField = new JTextField(16);
    private final JTextField wantedField = new JTextField(16);

    /** Shows what has been posted so far in this session. */
    private final DefaultListModel<String> listModel = new DefaultListModel<String>();
    private final JList<String> listingList = new JList<String>(listModel);
    private final JLabel countLabel = new JLabel();

    /** Builds the post-listing form around a manager that already has data. */
    public PostListingFormGUI(MarketplaceManager manager) {
        super("EcoCycle - Post a Listing");
        this.manager = manager;

        setSize(700, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.PANEL_BG);

        getContentPane().add(
                AppTheme.createHeader("Post a Listing",
                        "Section C - offer an item for donation or swap"),
                BorderLayout.NORTH);

        /* The form: one row per field, label on the left, input on the right. */
        JPanel form = AppTheme.formPanel();
        AppTheme.addFormRow(form, "Your name:", ownerField);
        AppTheme.addFormRow(form, "Listing type:", kindCombo);
        AppTheme.addFormRow(form, "Item title:", titleField);
        AppTheme.addFormRow(form, "Category:", categoryCombo);
        AppTheme.addFormRow(form, "Condition:", conditionCombo);
        AppTheme.addFormRow(form, "Pickup area:", pickupField);
        AppTheme.addFormRow(form, "Wanted in return:", wantedField);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(AppTheme.PANEL_BG);
        center.add(form, BorderLayout.NORTH);
        center.add(createButtonPanel(), BorderLayout.CENTER);
        getContentPane().add(center, BorderLayout.CENTER);

        /* The list of everything already posted. */
        listingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listingList.setVisibleRowCount(4);

        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(AppTheme.PANEL_BG);
        south.setBorder(BorderFactory.createEmptyBorder(0, 30, 10, 30));
        south.add(countLabel, BorderLayout.NORTH);
        south.add(new JScrollPane(listingList), BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);

        refreshList();
    }

    /** The Post / Clear / Back buttons under the form fields. */
    private JPanel createButtonPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        buttons.setBackground(AppTheme.PANEL_BG);

        JButton saveButton = AppTheme.createButton("Post Listing");
        JButton clearButton = AppTheme.createButton("Clear");
        JButton backButton = AppTheme.createButton("< Back to Section Menu");

        saveButton.addActionListener(e -> saveListing());
        clearButton.addActionListener(e -> clearFields());
        backButton.addActionListener(e -> {
            new MarketplaceMenuGUI(manager).setVisible(true);
            dispose();
        });

        buttons.add(saveButton);
        buttons.add(clearButton);
        buttons.add(backButton);
        return buttons;
    }

    /**
     * Reads the fields, creates the correct object and stores it. A blank
     * required field or a rejected value ends up in showError(), so the app
     * never crashes and the user always gets a useful message.
     */
    private void saveListing() {
        String owner = ownerField.getText().trim();
        String title = titleField.getText().trim();

        if (owner.isEmpty() || title.isEmpty()) {
            showError("Please fill in your name and the item title.");
            return;
        }

        String category = (String) categoryCombo.getSelectedItem();
        String condition = (String) conditionCombo.getSelectedItem();

        try {
            Listing listing;
            if ("Donate".equals(kindCombo.getSelectedItem())) {
                listing = new DonationListing(owner, title, category, condition,
                        pickupField.getText().trim());
            } else {
                listing = new SwapListing(owner, title, category, condition,
                        wantedField.getText().trim());
            }
            manager.addListing(listing);
            persist();
            refreshList();
            clearFields();
            JOptionPane.showMessageDialog(this,
                    "Posted " + listing.getId() + "\n" + listing.getListingSummary(),
                    "Posted", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    /** Empties every input field. */
    private void clearFields() {
        ownerField.setText("");
        titleField.setText("");
        pickupField.setText("");
        wantedField.setText("");
        kindCombo.setSelectedIndex(0);
        categoryCombo.setSelectedIndex(0);
        conditionCombo.setSelectedIndex(0);
    }

    /** Rebuilds the list from the manager so it always matches the data. */
    private void refreshList() {
        listModel.clear();
        for (Listing listing : manager.getAllListings()) {
            listModel.addElement(listing.toString());
        }
        countLabel.setText("Posted so far (" + manager.size() + "):");
    }

    /** Shows a message to the user. */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Cannot post", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Writes the current listings to the default file so that additions
     * survive a restart. Only reports a failure - success is a side-effect of
     * saving.
     */
    private void persist() {
        try {
            manager.saveToFile(MarketplaceManager.DEFAULT_FILE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save changes:\n" + ex.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// BrowseListingFormGUI - package-private form screen of this section (see the file header).
/**
 * Screen used to browse, search, claim and delete listings.
 */
class BrowseListingFormGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    /** The manager holding the listings. */
    private final MarketplaceManager manager;

    /** The rows currently shown on screen. */
    private final DefaultListModel<String> listModel = new DefaultListModel<String>();
    private final JList<String> listingList = new JList<String>(listModel);
    private final JLabel captionLabel = new JLabel();

    /** What to search by, and the word to search for. */
    private final JComboBox<String> searchByCombo = new JComboBox<String>(
            new String[]{"Keyword", "Category", "Status"});
    private final JTextField searchField = new JTextField(14);

    /** Builds the browse / search / delete screen. */
    public BrowseListingFormGUI(MarketplaceManager manager) {
        super("EcoCycle - Browse / Search / Delete");
        this.manager = manager;

        setSize(750, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.PANEL_BG);

        getContentPane().add(
                AppTheme.createHeader("Browse / Search / Delete",
                        "Section C - find something to reuse instead of buying new"),
                BorderLayout.NORTH);

        listingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        /* Top: the search row, then a caption explaining what is on screen. */
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchRow.setBackground(AppTheme.PANEL_BG);
        searchRow.setBorder(BorderFactory.createEmptyBorder(12, 26, 6, 26));
        searchRow.add(new JLabel("Search by:"));
        searchRow.add(searchByCombo);
        searchRow.add(searchField);

        captionLabel.setBorder(BorderFactory.createEmptyBorder(6, 30, 2, 30));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(AppTheme.PANEL_BG);
        topPanel.add(searchRow, BorderLayout.NORTH);
        topPanel.add(captionLabel, BorderLayout.SOUTH);

        JPanel centre = new JPanel(new BorderLayout(5, 5));
        centre.setBackground(AppTheme.PANEL_BG);
        centre.add(topPanel, BorderLayout.NORTH);
        centre.add(new JScrollPane(listingList), BorderLayout.CENTER);
        getContentPane().add(centre, BorderLayout.CENTER);

        /* Bottom: the action buttons. */
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        actions.setBackground(AppTheme.PANEL_BG);

        JButton browseButton = AppTheme.createButton("Browse All");
        JButton searchButton = AppTheme.createButton("Search");
        JButton claimButton = AppTheme.createButton("Claim Selected");
        JButton mineButton = AppTheme.createButton("My Listings");
        JButton deleteButton = AppTheme.createButton("Delete");
        JButton backButton = AppTheme.createButton("< Back to Section Menu");

        browseButton.addActionListener(e -> browseAll());
        searchButton.addActionListener(e -> search());
        claimButton.addActionListener(e -> claimSelected());
        mineButton.addActionListener(e -> showMyListings());
        deleteButton.addActionListener(e -> deleteSelected());
        backButton.addActionListener(e -> {
            new MarketplaceMenuGUI(manager).setVisible(true);
            dispose();
        });

        actions.add(browseButton);
        actions.add(searchButton);
        actions.add(claimButton);
        actions.add(mineButton);
        actions.add(deleteButton);
        actions.add(backButton);
        getContentPane().add(actions, BorderLayout.SOUTH);

        browseAll();
    }

    /** Fills the list with every listing the manager holds. */
    private void browseAll() {
        fill(manager.getAllListings(),
                "Showing all " + manager.size() + " listings ("
                        + manager.getAvailableCount() + " still available)");
    }

    /** Searches using whichever field the drop-down has selected. */
    private void search() {
        String by = (String) searchByCombo.getSelectedItem();
        String term = searchField.getText().trim();

        if (term.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Type something to search for first.",
                    "Nothing to search", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Listing> found;
        if ("Category".equals(by)) {
            found = manager.searchByCategory(term);
        } else if ("Status".equals(by)) {
            found = manager.searchByStatus(term);
        } else {
            found = manager.searchByKeyword(term);
        }
        fill(found, found.size() + " result(s) for " + by.toLowerCase()
                + " = '" + term + "'");
    }

    /** Marks the highlighted listing as claimed, then shows the new board. */
    private void claimSelected() {
        String selected = listingList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a listing first.",
                    "Nothing selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        /* The id is always the first part of the line, e.g. "L001 - ...". */
        String id = selected.split(" - ")[0];

        if (manager.claimListing(id)) {
            AppTheme.showReport(this, "Claimed",
                    id + " is now marked as Claimed.\n\n"
                            + manager.getAvailableReport());
            browseAll();
            persist();
        } else {
            JOptionPane.showMessageDialog(this,
                    id + " has already been claimed by somebody else.",
                    "Cannot claim", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Asks for an owner name and shows only their listings. */
    private void showMyListings() {
        String owner = JOptionPane.showInputDialog(this, "Show listings posted by:");
        if (owner != null && !owner.trim().isEmpty()) {
            AppTheme.showReport(this, "My Listings",
                    manager.getMyListingsReport(owner.trim()));
        }
    }

    /** Deletes the listing the user has highlighted, after checking with them. */
    private void deleteSelected() {
        String selected = listingList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a listing first.",
                    "Nothing selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = selected.split(" - ")[0];

        int answer = JOptionPane.showConfirmDialog(this,
                "Delete listing " + id + "?\n" + selected,
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        if (manager.deleteById(id)) {
            browseAll();
            persist();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Could not find " + id + " any more.",
                    "Delete failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Puts a list of listings into the JList and updates the caption. */
    private void fill(ArrayList<Listing> entries, String caption) {
        listModel.clear();
        for (Listing listing : entries) {
            listModel.addElement(listing.toString());
        }
        if (entries.isEmpty()) {
            listModel.addElement("(nothing to show)");
        }
        captionLabel.setText(caption);
    }

    /**
     * Writes the current listings to the default file so that deletions
     * survive a restart. Only reports a failure - success is a side-effect of
     * saving.
     */
    private void persist() {
        try {
            manager.saveToFile(MarketplaceManager.DEFAULT_FILE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save changes:\n" + ex.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}

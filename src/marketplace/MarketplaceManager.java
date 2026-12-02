/*
 * EcoCycle - SDG 12 Responsible Consumption and Production
 * Checkpoint 3 - working section
 *
 * Author  : Peter Nolan (24338893)
 * Package : marketplace  (Section C)
 * Purpose : Holds every Listing object in an ArrayList and provides the
 *           Add / Display / Search / Delete operations plus claiming.
 */
package marketplace;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;

/**
 * The collection manager for Section C: it owns the ArrayList of listings.
 */
public class MarketplaceManager {

    /** Where the listings are saved when the user does not choose a name. */
    public static final String DEFAULT_FILE =
            "data" + File.separator + "listings.txt";

    /** The in-memory store of listings. */
    private final ArrayList<Listing> listings = new ArrayList<Listing>();

    /* ---------------------------------------------------------------------
       ADD, DISPLAY, SEARCH, DELETE  (the four operations every section has)
       --------------------------------------------------------------------- */

    /** Adds a listing to the collection. */
    public void addListing(Listing listing) {
        listings.add(listing);
    }

    /** Builds the text shown by the Browse All button, one line per listing. */
    public String displayAll() {
        if (listings.isEmpty()) {
            return "No listings posted yet.";
        }
        StringBuilder out = new StringBuilder();
        for (Listing listing : listings) {
            out.append(listing.toString()).append(System.lineSeparator());
        }
        return out.toString();
    }

    /** Searches the title and owner for a word, ignoring case and spaces. */
    public ArrayList<Listing> searchByKeyword(String keyword) {
        ArrayList<Listing> found = new ArrayList<Listing>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return found;
        }
        String wanted = keyword.trim().toLowerCase();
        for (Listing listing : listings) {
            String haystack = (listing.getTitle() + " " + listing.getOwner())
                    .toLowerCase();
            if (haystack.contains(wanted)) {
                found.add(listing);
            }
        }
        return found;
    }

    /** Matches the category exactly, ignoring case and surrounding spaces. */
    public ArrayList<Listing> searchByCategory(String category) {
        ArrayList<Listing> found = new ArrayList<Listing>();
        if (category == null) {
            return found;
        }
        String wanted = category.trim();
        for (Listing listing : listings) {
            if (listing.getCategory().equalsIgnoreCase(wanted)) {
                found.add(listing);
            }
        }
        return found;
    }

    /** Matches the status exactly, e.g. "Available" or "Claimed". */
    public ArrayList<Listing> searchByStatus(String status) {
        ArrayList<Listing> found = new ArrayList<Listing>();
        if (status == null) {
            return found;
        }
        String wanted = status.trim();
        for (Listing listing : listings) {
            if (listing.getStatus().equalsIgnoreCase(wanted)) {
                found.add(listing);
            }
        }
        return found;
    }

    /**
     * The listings of one person - what the My Listings button shows. Case
     * is ignored, so the name need not be typed exactly.
     */
    public ArrayList<Listing> getListingsByOwner(String owner) {
        ArrayList<Listing> found = new ArrayList<Listing>();
        if (owner == null) {
            return found;
        }
        String wanted = owner.trim();
        for (Listing listing : listings) {
            if (listing.getOwner().equalsIgnoreCase(wanted)) {
                found.add(listing);
            }
        }
        return found;
    }

    /**
     * Looks for one listing by its id, e.g. L001.
     *
     * @return the listing, or null if there is no match
     */
    public Listing findById(String id) {
        if (id == null) {
            return null;
        }
        String wanted = id.trim();
        for (Listing listing : listings) {
            if (listing.getId().equalsIgnoreCase(wanted)) {
                return listing;
            }
        }
        return null;
    }

    /**
     * Deletes one listing by its id.
     *
     * @return true if something was removed, false if no id matched
     */
    public boolean deleteById(String id) {
        Listing target = findById(id);
        if (target == null) {
            return false;
        }
        return listings.remove(target);
    }

    /**
     * Marks a listing as taken. False means the id was unknown or the item
     * had already been claimed.
     */
    public boolean claimListing(String id) {
        Listing target = findById(id);
        if (target == null) {
            return false;
        }
        return target.claim();
    }

    /* ---------------------------------------------------------------------
       NUMBERS AND REPORTS
       --------------------------------------------------------------------- */

    /** The number of listings stored. */
    public int size() {
        return listings.size();
    }

    /**
     * A copy of every listing, so the GUI cannot change the collection
     * without going through addListing / deleteById.
     */
    public ArrayList<Listing> getAllListings() {
        return new ArrayList<Listing>(listings);
    }

    /** The number of listings that are still Available. */
    public int getAvailableCount() {
        return searchByStatus(Listing.STATUS_AVAILABLE).size();
    }

    /**
     * Counts the listings of one type.
     *
     * @param type "Donation" or "Swap"
     */
    public int countByType(String type) {
        if (type == null) {
            return 0;
        }
        String wanted = type.trim();
        int count = 0;
        for (Listing listing : listings) {
            if (listing.getType().equalsIgnoreCase(wanted)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Builds the text shown by the My Listings button. It calls
     * getListingSummary() on every listing, so one loop makes both donation
     * and swap lines without testing the type.
     */
    public String getMyListingsReport(String owner) {
        ArrayList<Listing> mine = getListingsByOwner(owner);
        if (mine.isEmpty()) {
            return "No listings posted by '" + owner + "' yet.";
        }
        StringBuilder out = new StringBuilder();
        for (Listing listing : mine) {
            out.append(listing.getId()).append(" - ")
                    .append(listing.getListingSummary())
                    .append(" - ").append(listing.getStatus())
                    .append(System.lineSeparator());
        }
        return out.toString();
    }

    /** Builds the text shown by the Claim / Swap Requests button. */
    public String getAvailableReport() {
        ArrayList<Listing> open = searchByStatus(Listing.STATUS_AVAILABLE);
        if (open.isEmpty()) {
            return "Everything has been claimed already.";
        }
        StringBuilder out = new StringBuilder();
        for (Listing listing : open) {
            out.append(listing.getId()).append(" - ")
                    .append(listing.getListingSummary())
                    .append(" - owner: ").append(listing.getOwner())
                    .append(System.lineSeparator());
        }
        return out.toString();
    }

    /* ---------------------------------------------------------------------
       FILE INPUT AND OUTPUT
       --------------------------------------------------------------------- */

    /**
     * Writes every listing to a text file, one per line.
     *
     * @param path where to write the file
     * @return how many listings were written
     * @throws IOException if the file cannot be written
     */
    public int saveToFile(String path) throws IOException {
        File file = new File(path);
        File folder = file.getParentFile();
        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }

        PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(file)));
        try {
            out.println("# EcoCycle marketplace - saved " + new Date());
            out.println("# id|type|owner|title|category|condition|status|extra");
            for (Listing listing : listings) {
                out.println(listing.toFileRecord());
            }
        } finally {
            out.close();
        }
        return listings.size();
    }

    /**
     * Replaces the collection with the listings from a file. A line that
     * cannot be understood is skipped and the rest of the file still loads.
     *
     * @param path the file to read
     * @throws FileNotFoundException if there is no file at that path
     * @throws IOException           if the file cannot be read
     */
    public int loadFromFile(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            throw new FileNotFoundException("No file at " + file.getAbsolutePath());
        }

        listings.clear();

        BufferedReader in = new BufferedReader(new FileReader(file));
        try {
            String line;
            while ((line = in.readLine()) != null) {
                String text = line.trim();
                if (text.isEmpty() || text.startsWith("#")) {
                    continue;   // blank lines and comments are not listings
                }
                Listing listing = Listing.fromFileRecord(text);
                if (listing != null) {
                    listings.add(listing);
                }
            }
        } finally {
            in.close();
        }
        return listings.size();
    }
}

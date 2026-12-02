/*
 * EcoCycle - SDG 12 Responsible Consumption and Production
 * Checkpoint 3 - working section
 *
 * Author  : Peter Nolan (24338893)
 * Package : marketplace  (Section C)
 * Purpose : The whole listing family in one file - the abstract parent
 *           first, then its two kinds. Only the parent is public; the
 *           subclasses below are package-private because nothing outside
 *           this package ever builds them. That is how our file count stays
 *           small.
 */
package marketplace;

import ecocycle.RecordIO;
import ecocycle.Tradable;

/**
 * Abstract base class for an item offered for reuse.
 */
public abstract class Listing implements Tradable {

    /** Available means somebody can still take it. */
    public static final String STATUS_AVAILABLE = "Available";

    /** Claimed means somebody has already taken it. */
    public static final String STATUS_CLAIMED = "Claimed";

    /** Unique id, e.g. L001. */
    private final String id;

    /** Name of the person offering the item. */
    private final String owner;

    /** Name of the item. */
    private final String title;

    /** Category the item sits in. */
    private final String category;

    /** Condition of the item. */
    private final String condition;

    /** Either Available or Claimed. */
    private String status;

    /** Running number used to build the ids. */
    private static int idCounter = 1;

    /**
     * Builds a listing with an automatically generated id.
     *
     * @throws IllegalArgumentException if owner, title, category or condition is blank
     */
    protected Listing(String owner, String title, String category, String condition) {
        this(null, owner, title, category, condition, STATUS_AVAILABLE);
    }

    /**
     * Rebuilds a listing read from the text file, so it keeps the id and the
     * status it had before the application was closed.
     *
     * @param id     the id from the file, or null to generate a new one
     * @param status Available or Claimed
     * @throws IllegalArgumentException if owner, title, category or condition is blank
     */
    Listing(String id, String owner, String title, String category,
            String condition, String status) {
        if (isBlank(owner)) {
            throw new IllegalArgumentException("Owner cannot be blank.");
        }
        if (isBlank(title)) {
            throw new IllegalArgumentException("Item title cannot be blank.");
        }
        if (isBlank(category)) {
            throw new IllegalArgumentException("Category cannot be blank.");
        }
        if (isBlank(condition)) {
            throw new IllegalArgumentException("Condition cannot be blank.");
        }
        if (id == null || id.trim().isEmpty()) {
            this.id = String.format("L%03d", idCounter++);
        } else {
            this.id = id.trim();
            moveCounterPast(this.id);
        }
        this.owner = owner.trim();
        this.title = title.trim();
        this.category = category.trim();
        this.condition = condition.trim();
        /* Only trust a status we recognise; anything else starts as Available. */
        if (STATUS_CLAIMED.equalsIgnoreCase(status)) {
            this.status = STATUS_CLAIMED;
        } else {
            this.status = STATUS_AVAILABLE;
        }
    }

    /**
     * Moves the id counter past an id just read from a file, so a new listing
     * can never be given an id that is already in the file.
     */
    private static void moveCounterPast(String id) {
        String digits = id.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return;
        }
        try {
            int number = Integer.parseInt(digits);
            if (number >= idCounter) {
                idCounter = number + 1;
            }
        } catch (NumberFormatException ex) {
            // an id we cannot read as a number is simply left alone
        }
    }

    /** True if the text is null, empty or only spaces. */
    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    /** The unique id, e.g. L001. */
    public String getId() {
        return id;
    }

    /** Who is offering the item. */
    public String getOwner() {
        return owner;
    }

    /** The name of the item. */
    public String getTitle() {
        return title;
    }

    /** The category of the item. */
    public String getCategory() {
        return category;
    }

    /** The condition of the item. */
    public String getCondition() {
        return condition;
    }

    /** Either "Available" or "Claimed". */
    public String getStatus() {
        return status;
    }

    /** True while nobody has claimed the item. */
    public boolean isAvailable() {
        return STATUS_AVAILABLE.equals(status);
    }

    /**
     * Marks this listing as taken - the Tradable method. The check lives in
     * the parent so an item can only be claimed once, whichever kind it is.
     *
     * @return true if the claim worked, false if it was already claimed
     */
    @Override
    public boolean claim() {
        if (!isAvailable()) {
            return false;
        }
        status = STATUS_CLAIMED;
        return true;
    }

    /**
     * Puts the item back on the market.
     *
     * @return true only if the listing was Claimed
     */
    public boolean release() {
        if (!STATUS_CLAIMED.equals(status)) {
            return false;
        }
        status = STATUS_AVAILABLE;
        return true;
    }

    /**
     * Which kind of listing this is, e.g. "Donation". Each subclass answers
     * for itself - that is polymorphism.
     */
    public abstract String getType();

    /** One line describing the donation or swap terms, unique per subclass. */
    public abstract String getListingSummary();

    /** One readable line for the JList in the GUI. */
    @Override
    public String toString() {
        return String.format("%s - %s - %s - %s - %s - %s",
                id, title, category, condition, getType(), status);
    }

    /** Puts the id counter back to 1 so each demo run starts at L001. */
    public static void resetIdCounter() {
        idCounter = 1;
    }

    /**
     * One line for the text file: the fields every listing shares, which
     * each subclass extends with its own extra fields.
     */
    public String toFileRecord() {
        return RecordIO.join(id, getType(), owner, title, category,
                condition, status);
    }

    /**
     * Rebuilds a listing from one file line; null means the line is damaged,
     * so the manager counts it and carries on with the rest of the file.
     *
     * @param line one line read from the file
     * @return the listing, or null if it cannot be understood
     */
    public static Listing fromFileRecord(String line) {
        String[] parts = RecordIO.split(line);
        if (parts.length < 7) {
            return null;
        }
        try {
            if ("Donation".equalsIgnoreCase(parts[1]) && parts.length >= 8) {
                return new DonationListing(parts[0], parts[2], parts[3],
                        parts[4], parts[5], parts[6], parts[7]);
            }
            if ("Swap".equalsIgnoreCase(parts[1]) && parts.length >= 8) {
                return new SwapListing(parts[0], parts[2], parts[3], parts[4],
                        parts[5], parts[6], parts[7]);
            }
            return null;
        } catch (IllegalArgumentException ex) {
            /* a blank required field in the file - treat the line as damaged */
            return null;
        }
    }
}

// DonationListing - package-private: kept in the same file as its parent above.
/**
 * A donation listing: an item given away for free.
 */
class DonationListing extends Listing {

    /** The area the owner is willing to drop the item off in. */
    private final String pickupArea;

    /**
     * Builds a donation listing with an automatically generated id.
     *
     * @throws IllegalArgumentException if the pickup area is blank
     */
    public DonationListing(String owner, String title, String category,
                           String condition, String pickupArea) {
        this(null, owner, title, category, condition, Listing.STATUS_AVAILABLE,
                pickupArea);
    }

    /**
     * Rebuilds a donation listing read from the text file.
     *
     * @throws IllegalArgumentException if the pickup area is blank
     */
    DonationListing(String id, String owner, String title, String category,
                    String condition, String status, String pickupArea) {
        super(id, owner, title, category, condition, status);
        if (pickupArea == null || pickupArea.trim().isEmpty()) {
            throw new IllegalArgumentException("Pickup area cannot be blank.");
        }
        this.pickupArea = pickupArea.trim();
    }

    /** Where the owner can drop the item off. */
    public String getPickupArea() {
        return pickupArea;
    }

    /** Called "Donation" everywhere in the app and the file. */
    @Override
    public String getType() {
        return "Donation";
    }

    /** A donation is free, so the summary just repeats the pickup area. */
    @Override
    public String getListingSummary() {
        return getTitle() + " - free to collect from " + pickupArea
                + " (" + getCondition().toLowerCase() + ")";
    }

    /** Adds the pickup area, the one field only a donation has. */
    @Override
    public String toFileRecord() {
        return super.toFileRecord()
                + RecordIO.SEPARATOR + pickupArea;
    }
}

// SwapListing - package-private: kept in the same file as its parent above.
/**
 * A swap listing: an item offered in exchange for something else.
 */
class SwapListing extends Listing {

    /** What the owner would accept in exchange. */
    private final String wantedInReturn;

    /**
     * Builds a swap listing with an automatically generated id.
     *
     * @throws IllegalArgumentException if the wanted field is blank
     */
    public SwapListing(String owner, String title, String category,
                       String condition, String wantedInReturn) {
        this(null, owner, title, category, condition, Listing.STATUS_AVAILABLE,
                wantedInReturn);
    }

    /**
     * Rebuilds a swap listing read from the text file.
     *
     * @throws IllegalArgumentException if the wanted field is blank
     */
    SwapListing(String id, String owner, String title, String category,
                String condition, String status, String wantedInReturn) {
        super(id, owner, title, category, condition, status);
        if (wantedInReturn == null || wantedInReturn.trim().isEmpty()) {
            throw new IllegalArgumentException("Wanted in return cannot be blank.");
        }
        this.wantedInReturn = wantedInReturn.trim();
    }

    /** What the owner would accept in exchange. */
    public String getWantedInReturn() {
        return wantedInReturn;
    }

    /** Called "Swap" everywhere in the app and the file. */
    @Override
    public String getType() {
        return "Swap";
    }

    /** A swap is not free, so the summary repeats the wanted item. */
    @Override
    public String getListingSummary() {
        return getTitle() + " - swap for " + wantedInReturn
                + " (" + getCondition().toLowerCase() + ")";
    }

    /** Adds the wanted in return field, the one field only a swap has. */
    @Override
    public String toFileRecord() {
        return super.toFileRecord()
                + RecordIO.SEPARATOR + wantedInReturn;
    }
}

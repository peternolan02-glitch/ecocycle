/*
 * EcoCycle - SDG 12 Responsible Consumption and Production
 *
 * Author  : Peter Nolan (24338893)
 * Package : ecocycle  (shared helper)
 * Purpose : A shared contract for anything on the marketplace that another
 *           user can take off the board. Both listing types implement it, so
 *           the manager can claim either one without knowing which it holds.
 */
package ecocycle;

/**
 * Anything that can be claimed by another user.
 */
public interface Tradable {

    /**
     * Marks this item as taken.
     *
     * @return true if the claim succeeded, false if it was already claimed
     */
    boolean claim();
}

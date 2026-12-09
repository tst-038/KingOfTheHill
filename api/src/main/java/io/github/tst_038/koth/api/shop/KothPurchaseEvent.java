package io.github.tst_038.koth.api.shop;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A player bought an entry from the shop and it was fully delivered. It fires only after full
 * delivery: not when the player is too poor, not for a refund, and not for a partial delivery.
 * Admin {@code points give/take} fires nothing. Synchronous, on the server thread. Not cancellable.
 *
 * <p>The ordering promise for round, hill and points events does not cover this event.
 */
public final class KothPurchaseEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final String entryId;
    private final int cost;
    private final long balance;

    /**
     * Creates the event for a delivered purchase.
     *
     * @param player the buyer
     * @param entryId the id of the shop entry that was bought
     * @param cost what the entry cost
     * @param balance the buyer's balance after the spend
     */
    public KothPurchaseEvent(Player player, String entryId, int cost, long balance) {
        this.player = player;
        this.entryId = entryId;
        this.cost = cost;
        this.balance = balance;
    }

    /**
     * The buyer.
     *
     * @return the buyer
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * The id of the shop entry that was bought.
     *
     * @return the entry id
     */
    public String getEntryId() {
        return entryId;
    }

    /**
     * What the entry cost.
     *
     * @return the cost
     */
    public int getCost() {
        return cost;
    }

    /**
     * The buyer's balance after the spend.
     *
     * @return the balance
     */
    public long getBalance() {
        return balance;
    }

    /**
     * The handler list for this event.
     *
     * @return the handler list
     */
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /**
     * The handler list for this event.
     *
     * @return the handler list
     */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}

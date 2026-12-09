package io.github.tst_038.koth.api.hill;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A player captured the hill. Every capture has exactly one hold end for its holder, before the
 * round ends. Within one second the events come in this order: the hold end with the reason the
 * previous holder is gone, the hold end {@code OVERTAKEN} for an overtake, the capture, then the
 * points. Events fired by a listener come after all events already queued. Synchronous, on the
 * server thread. Not cancellable.
 *
 * <p>The capture second counts 0 held seconds, and a dead holder keeps the hill. The player is
 * usually online; {@link #getPlayer()} is empty when they are not, so use {@link #getPlayerId()} to
 * find them.
 */
public final class KothHillCaptureEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID roundId;
    private final UUID playerId;
    private final Optional<Player> player;
    private final Optional<UUID> previousHolderId;

    /**
     * Creates the event for a capture of the hill.
     *
     * @param roundId the id shared by every event of this round
     * @param playerId the player who captured the hill
     * @param player the capturing player, if online
     * @param previousHolderId who held the hill before, empty when it was free
     */
    public KothHillCaptureEvent(UUID roundId, UUID playerId, Optional<Player> player,
            Optional<UUID> previousHolderId) {
        this.roundId = roundId;
        this.playerId = playerId;
        this.player = player;
        this.previousHolderId = previousHolderId;
    }

    /**
     * The id shared by every event of this round.
     *
     * @return the round id
     */
    public UUID getRoundId() {
        return roundId;
    }

    /**
     * The player who captured the hill.
     *
     * @return the capturing player's id
     */
    public UUID getPlayerId() {
        return playerId;
    }

    /**
     * The capturing player, if online.
     *
     * @return the player
     */
    public Optional<Player> getPlayer() {
        return player;
    }

    /**
     * Who held the hill before, empty when the hill was free.
     *
     * @return the previous holder's id
     */
    public Optional<UUID> getPreviousHolderId() {
        return previousHolderId;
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

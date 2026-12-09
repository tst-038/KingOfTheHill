package io.github.tst_038.koth.api.hill;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A player stopped holding the hill. Every capture has exactly one hold end for its holder, before
 * the round ends. Within one second the events come in this order: the hold end with the reason the
 * previous holder is gone, the hold end {@code OVERTAKEN} for an overtake, the capture, then the
 * points. At round end the hold end {@code ROUND_ENDED} comes before the round end. Events fired by
 * a listener come after all events already queued. Synchronous, on the server thread. Not
 * cancellable.
 *
 * <p>The held seconds count seconds as owner, on or off the hill: the capture second counts 0 and
 * contested seconds count. A dead holder keeps the hill, so death does not produce a hold end.
 */
public final class KothHoldEndEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID roundId;
    private final UUID playerId;
    private final Optional<Player> player;
    private final long heldSeconds;
    private final Reason reason;

    /**
     * Creates the event for the end of a hold.
     *
     * @param roundId the id shared by every event of this round
     * @param playerId the player who held the hill
     * @param player the player, if online
     * @param heldSeconds seconds held as owner, the capture second counting 0
     * @param reason why the hold ended
     */
    public KothHoldEndEvent(UUID roundId, UUID playerId, Optional<Player> player, long heldSeconds, Reason reason) {
        this.roundId = roundId;
        this.playerId = playerId;
        this.player = player;
        this.heldSeconds = heldSeconds;
        this.reason = reason;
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
     * The player who held the hill.
     *
     * @return the player's id
     */
    public UUID getPlayerId() {
        return playerId;
    }

    /**
     * The player, if online.
     *
     * @return the player
     */
    public Optional<Player> getPlayer() {
        return player;
    }

    /**
     * How long the player held the hill: seconds as owner, on or off the hill, the capture second
     * counting 0.
     *
     * @return the held seconds
     */
    public long getHeldSeconds() {
        return heldSeconds;
    }

    /**
     * Why the hold ended.
     *
     * @return the reason
     */
    public Reason getReason() {
        return reason;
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

    /** Why a hold ended. New constants may be added in minor versions, so switch with a default. */
    public enum Reason {
        /** Another player took the hill. */
        OVERTAKEN,
        /** The player left with {@code /koth leave}. */
        LEFT,
        /** Staff kicked the player with {@code /kotha kick}. */
        KICKED,
        /** A ban covering the hill applies to the player, whether sent out at once or found at the next second. */
        BANNED,
        /** The player went offline. */
        QUIT,
        /** The player left the world another way. */
        WORLD_CHANGED,
        /** The player is now in a MiniGami match. */
        MATCH_JOINED,
        /** The round ended, for any round-end reason. */
        ROUND_ENDED
    }
}

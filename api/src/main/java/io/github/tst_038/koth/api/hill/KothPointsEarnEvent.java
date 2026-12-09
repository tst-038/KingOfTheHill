package io.github.tst_038.koth.api.hill;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A player earned points for holding the hill. Within one second the events come in this order:
 * the hold end with the reason the previous holder is gone, the hold end {@code OVERTAKEN} for an
 * overtake, the capture, then the points. Events fired by a listener come after all events already
 * queued. Synchronous, on the server thread. Not cancellable.
 *
 * <p>The event carries no balance: the wallet is credited asynchronously. Admin {@code points
 * give/take} fires nothing. The player is usually online; {@link #getPlayer()} is empty when they
 * are not, so use {@link #getPlayerId()} to find them.
 */
public final class KothPointsEarnEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID roundId;
    private final UUID playerId;
    private final Optional<Player> player;
    private final long points;
    private final long roundPoints;

    /**
     * Creates the event for points earned by holding the hill.
     *
     * @param roundId the id shared by every event of this round
     * @param playerId the player who earned the points
     * @param player the player, if online
     * @param points the points earned in this interval
     * @param roundPoints the player's running total for the round, including this interval
     */
    public KothPointsEarnEvent(UUID roundId, UUID playerId, Optional<Player> player, long points, long roundPoints) {
        this.roundId = roundId;
        this.playerId = playerId;
        this.player = player;
        this.points = points;
        this.roundPoints = roundPoints;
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
     * The player who earned the points.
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
     * The points earned in this interval.
     *
     * @return the interval points
     */
    public long getPoints() {
        return points;
    }

    /**
     * The player's running total for the round, including this interval.
     *
     * @return the round total
     */
    public long getRoundPoints() {
        return roundPoints;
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

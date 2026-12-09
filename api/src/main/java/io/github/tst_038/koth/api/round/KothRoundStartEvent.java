package io.github.tst_038.koth.api.round;

import java.time.Instant;
import java.util.UUID;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A round of King of the Hill started. Exactly one {@link KothRoundEndEvent} follows with the same
 * round id, unless the server shuts down first: on shutdown, plugins that depend on KingOfTheHill
 * are disabled before it, so they miss the end events. Treat a missing end as an abandoned round.
 * Synchronous, on the server thread. Not cancellable.
 */
public final class KothRoundStartEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID roundId;
    private final Instant ends;
    private final boolean forced;

    /**
     * Creates the event for a round that just started.
     *
     * @param roundId the id shared by every event of this round
     * @param ends when the round is scheduled to end
     * @param forced whether staff started the round by hand
     */
    public KothRoundStartEvent(UUID roundId, Instant ends, boolean forced) {
        this.roundId = roundId;
        this.ends = ends;
        this.forced = forced;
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
     * When the round is scheduled to end.
     *
     * @return the scheduled end
     */
    public Instant getEnds() {
        return ends;
    }

    /**
     * Whether staff started the round with {@code /kotha start} rather than the schedule.
     *
     * @return whether staff started the round
     */
    public boolean isForced() {
        return forced;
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

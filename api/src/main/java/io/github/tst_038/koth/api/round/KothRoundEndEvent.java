package io.github.tst_038.koth.api.round;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A round of King of the Hill ended. There is exactly one end for each {@link KothRoundStartEvent},
 * with the same round id; a missing end means the server shut down, and the round was abandoned.
 * Synchronous, on the server thread. Not cancellable.
 *
 * <p>At round end, the hold end for the holder ({@link
 * io.github.tst_038.koth.api.hill.KothHoldEndEvent.Reason#ROUND_ENDED ROUND_ENDED}) comes before
 * this event. The ordering promise covers round, hill and points events only.
 *
 * <p>The standings are ranked by points, then held seconds, then captures, then player id. The
 * winner is the single top scorer with more than 0 points: it is empty on a tie and when nobody
 * scored.
 */
public final class KothRoundEndEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID roundId;
    private final Reason reason;
    private final List<KothStanding> standings;
    private final Optional<UUID> winnerId;

    /**
     * Creates the event for a round that just ended.
     *
     * @param roundId the id shared by every event of this round
     * @param reason why the round ended
     * @param standings every participant, ranked best first
     * @param winnerId the winner, empty on a tie or when nobody scored
     */
    public KothRoundEndEvent(UUID roundId, Reason reason, List<KothStanding> standings, Optional<UUID> winnerId) {
        this.roundId = roundId;
        this.reason = reason;
        this.standings = List.copyOf(standings);
        this.winnerId = winnerId;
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
     * Why the round ended.
     *
     * @return the reason
     */
    public Reason getReason() {
        return reason;
    }

    /**
     * Every player who took part, ranked best first; empty when nobody did.
     *
     * @return the immutable standings
     */
    public List<KothStanding> getStandings() {
        return standings;
    }

    /**
     * The winner: the single top scorer with more than 0 points, empty on a tie or when nobody
     * scored.
     *
     * @return the winner id
     */
    public Optional<UUID> getWinnerId() {
        return winnerId;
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

    /** Why a round ended. New constants may be added in minor versions, so switch with a default. */
    public enum Reason {
        /** The round reached its scheduled end, or the forced length ran out. */
        SCHEDULE,
        /** Staff stopped the round. */
        STOPPED,
        /** The server is shutting down. */
        SHUTDOWN
    }
}

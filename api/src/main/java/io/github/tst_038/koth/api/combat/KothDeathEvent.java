package io.github.tst_038.koth.api.combat;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A player died during a round of King of the Hill and the death counted. It fires exactly when the
 * death stat counts, and the killer is present exactly when the kill stat counts, so it also covers
 * deaths with no killer. Synchronous, on the server thread. Not cancellable.
 *
 * <p>The ordering promise for round, hill and points events does not cover this event, and a death
 * does not end a hold: a dead holder keeps the hill.
 */
public final class KothDeathEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID roundId;
    private final Player victim;
    private final Optional<Player> killer;

    /**
     * Creates the event for a counted death.
     *
     * @param roundId the id of the round the death counted for
     * @param victim the player who died
     * @param killer the player who killed them, empty when no kill counted
     */
    public KothDeathEvent(UUID roundId, Player victim, Optional<Player> killer) {
        this.roundId = roundId;
        this.victim = victim;
        this.killer = killer;
    }

    /**
     * The id of the round the death counted for.
     *
     * @return the round id
     */
    public UUID getRoundId() {
        return roundId;
    }

    /**
     * The player who died.
     *
     * @return the victim
     */
    public Player getVictim() {
        return victim;
    }

    /**
     * The player who killed them, empty when no kill counted.
     *
     * @return the killer
     */
    public Optional<Player> getKiller() {
        return killer;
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

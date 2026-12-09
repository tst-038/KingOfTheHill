package io.github.tst_038.koth.round;

import io.github.tst_038.koth.api.hill.KothHillCaptureEvent;
import io.github.tst_038.koth.api.hill.KothHoldEndEvent;
import io.github.tst_038.koth.api.hill.KothPointsEarnEvent;
import io.github.tst_038.koth.api.round.KothRoundEndEvent;
import io.github.tst_038.koth.api.round.KothRoundStartEvent;
import io.github.tst_038.koth.api.round.KothStanding;
import io.github.tst_038.koth.standing.Standing;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

/**
 * Turns what a {@link Round} did into the published events and calls them on the server. Events fired from a listener
 * are queued behind the ones already on their way. Server thread only.
 */
final class RoundNotifier {

    private final Server server;
    private final Queue<Event> queue = new ArrayDeque<>();
    private boolean draining;

    RoundNotifier(Server server) {
        this.server = server;
    }

    void started(UUID round, Instant ends, boolean forced) {
        fire(new KothRoundStartEvent(round, ends, forced));
    }

    void round(UUID round, List<RoundEvent> events) {
        for (var event : events) {
            queue.add(api(round, event));
        }
        drain();
    }

    private Event api(UUID round, RoundEvent event) {
        return switch (event) {
            case RoundEvent.Captured captured -> new KothHillCaptureEvent(round, captured.player(),
                    online(captured.player()), captured.previous());
            case RoundEvent.Released released -> new KothHoldEndEvent(round, released.hold().holder(),
                    online(released.hold().holder()), released.hold().seconds(), reason(released.why()));
            case RoundEvent.Earned earned -> new KothPointsEarnEvent(round, earned.player(),
                    online(earned.player()), earned.points(), earned.roundTotal());
            case RoundEvent.Ended ended -> new KothRoundEndEvent(round, reason(ended.why()),
                    ended.standings().stream().map(RoundNotifier::standing).toList(), ended.winner());
        };
    }

    private Optional<Player> online(UUID player) {
        return Optional.ofNullable(server.getPlayer(player));
    }

    private static KothStanding standing(Standing standing) {
        return new KothStanding(standing.player(), standing.points(), standing.captures(), standing.heldSeconds());
    }

    private static KothHoldEndEvent.Reason reason(HoldEnd why) {
        return switch (why) {
            case OVERTAKEN -> KothHoldEndEvent.Reason.OVERTAKEN;
            case LEFT -> KothHoldEndEvent.Reason.LEFT;
            case KICKED -> KothHoldEndEvent.Reason.KICKED;
            case BANNED -> KothHoldEndEvent.Reason.BANNED;
            case QUIT -> KothHoldEndEvent.Reason.QUIT;
            case WORLD_CHANGED -> KothHoldEndEvent.Reason.WORLD_CHANGED;
            case MATCH_JOINED -> KothHoldEndEvent.Reason.MATCH_JOINED;
            case ROUND_ENDED -> KothHoldEndEvent.Reason.ROUND_ENDED;
        };
    }

    private static KothRoundEndEvent.Reason reason(RoundEnd why) {
        return switch (why) {
            case SCHEDULE -> KothRoundEndEvent.Reason.SCHEDULE;
            case STOPPED -> KothRoundEndEvent.Reason.STOPPED;
            case SHUTDOWN -> KothRoundEndEvent.Reason.SHUTDOWN;
        };
    }

    private void fire(Event event) {
        queue.add(event);
        drain();
    }

    private void drain() {
        if (draining) {
            return;
        }
        draining = true;
        try {
            for (Event next; (next = queue.poll()) != null; ) {
                server.getPluginManager().callEvent(next);
            }
        } finally {
            draining = false;
            queue.clear();
        }
    }
}

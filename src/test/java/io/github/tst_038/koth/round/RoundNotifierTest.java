package io.github.tst_038.koth.round;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.tst_038.koth.api.hill.KothHillCaptureEvent;
import io.github.tst_038.koth.api.hill.KothHoldEndEvent;
import io.github.tst_038.koth.api.hill.KothPointsEarnEvent;
import io.github.tst_038.koth.api.round.KothRoundEndEvent;
import io.github.tst_038.koth.api.round.KothRoundStartEvent;
import io.github.tst_038.koth.api.round.KothStanding;
import io.github.tst_038.koth.hill.Hold;
import io.github.tst_038.koth.standing.Standing;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.Test;

class RoundNotifierTest {

    private static final UUID ALICE = UUID.randomUUID();
    private static final UUID BOB = UUID.randomUUID();
    private static final UUID CAROL = UUID.randomUUID();

    private final UUID roundId = UUID.randomUUID();
    private final List<Event> fired = new ArrayList<>();
    private final Set<UUID> online = new HashSet<>(Set.of(ALICE, BOB));
    private final Map<UUID, Player> players = new HashMap<>();
    private Consumer<Event> onFired = event -> { };
    private final RoundNotifier notifier = new RoundNotifier(server());

    private Player player(UUID id) {
        return players.computeIfAbsent(id, key -> (Player) Proxy.newProxyInstance(Player.class.getClassLoader(),
                new Class<?>[] {Player.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "getUniqueId" -> key;
                    case "getName" -> key.equals(ALICE) ? "Alice" : key.equals(BOB) ? "Bob" : "Carol";
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    default -> throw new UnsupportedOperationException(method.getName());
                }));
    }

    private PluginManager pluginManager() {
        return (PluginManager) Proxy.newProxyInstance(PluginManager.class.getClassLoader(),
                new Class<?>[] {PluginManager.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "callEvent" -> {
                        var event = (Event) args[0];
                        fired.add(event);
                        onFired.accept(event);
                        yield null;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private Server server() {
        return (Server) Proxy.newProxyInstance(Server.class.getClassLoader(), new Class<?>[] {Server.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getPlayer" -> online.contains(args[0]) ? player((UUID) args[0]) : null;
                    case "getPluginManager" -> pluginManager();
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private Event only() {
        assertEquals(1, fired.size(), fired.toString());
        return fired.getFirst();
    }

    @Test
    void startedCarriesTheRoundEndAndWhetherStaffStartedIt() {
        var ends = Instant.parse("2026-12-09T12:00:00Z");

        notifier.started(roundId, ends, true);

        var event = assertInstanceOf(KothRoundStartEvent.class, only());
        assertEquals(roundId, event.getRoundId());
        assertEquals(ends, event.getEnds());
        assertTrue(event.isForced());
    }

    @Test
    void aCaptureCarriesBothPlayers() {
        var alice = player(ALICE);

        notifier.round(roundId, List.of(new RoundEvent.Captured(ALICE, Optional.of(BOB))));

        var event = assertInstanceOf(KothHillCaptureEvent.class, only());
        assertEquals(roundId, event.getRoundId());
        assertEquals(ALICE, event.getPlayerId());
        assertSame(alice, event.getPlayer().orElseThrow());
        assertEquals(Optional.of(BOB), event.getPreviousHolderId());
    }

    @Test
    void aPlayerWhoIsOfflineIsLeftOut() {
        online.remove(ALICE);

        notifier.round(roundId, List.of(new RoundEvent.Captured(ALICE, Optional.empty())));

        assertTrue(assertInstanceOf(KothHillCaptureEvent.class, only()).getPlayer().isEmpty());
    }

    @Test
    void everyHoldEndReasonMapsToTheApiReason() {
        for (var why : HoldEnd.values()) {
            fired.clear();

            notifier.round(roundId, List.of(new RoundEvent.Released(new Hold(ALICE, 9), why)));

            var event = assertInstanceOf(KothHoldEndEvent.class, only());
            assertEquals(roundId, event.getRoundId());
            assertEquals(ALICE, event.getPlayerId());
            assertEquals(9, event.getHeldSeconds());
            assertEquals(why.name(), event.getReason().name(), why.toString());
            assertSame(player(ALICE), event.getPlayer().orElseThrow());
        }
    }

    @Test
    void earnedCarriesBothTotals() {
        var alice = player(ALICE);

        notifier.round(roundId, List.of(new RoundEvent.Earned(ALICE, 4, 11)));

        var event = assertInstanceOf(KothPointsEarnEvent.class, only());
        assertEquals(roundId, event.getRoundId());
        assertEquals(ALICE, event.getPlayerId());
        assertSame(alice, event.getPlayer().orElseThrow());
        assertEquals(4, event.getPoints());
        assertEquals(11, event.getRoundPoints());
    }

    @Test
    void everyRoundEndReasonMapsToTheApiReasonAndTheStandings() {
        var standings = List.of(new Standing(ALICE, 10, 2, 7), new Standing(BOB, 3, 1, 2));
        for (var why : RoundEnd.values()) {
            fired.clear();

            notifier.round(roundId, List.of(new RoundEvent.Ended(why, standings, Optional.of(ALICE))));

            var event = assertInstanceOf(KothRoundEndEvent.class, only());
            assertEquals(roundId, event.getRoundId());
            assertEquals(why.name(), event.getReason().name(), why.toString());
            assertEquals(List.of(new KothStanding(ALICE, 10, 2, 7), new KothStanding(BOB, 3, 1, 2)),
                    event.getStandings());
            assertEquals(Optional.of(ALICE), event.getWinnerId());
        }
    }

    @Test
    void aBatchIsFiredInItsOwnOrder() {
        notifier.round(roundId, List.of(
                new RoundEvent.Released(new Hold(ALICE, 1), HoldEnd.OVERTAKEN),
                new RoundEvent.Captured(BOB, Optional.of(ALICE)),
                new RoundEvent.Earned(BOB, 2, 2)));

        assertEquals(3, fired.size());
        assertInstanceOf(KothHoldEndEvent.class, fired.get(0));
        assertInstanceOf(KothHillCaptureEvent.class, fired.get(1));
        assertInstanceOf(KothPointsEarnEvent.class, fired.get(2));
    }

    @Test
    void aListenerThatFiresMoreEventsSeesThemAfterTheQueuedOnes() {
        var once = new AtomicBoolean();
        onFired = event -> {
            if (once.compareAndSet(false, true)) {
                notifier.round(roundId, List.of(new RoundEvent.Earned(CAROL, 1, 1)));
            }
        };

        notifier.round(roundId, List.of(
                new RoundEvent.Captured(ALICE, Optional.empty()),
                new RoundEvent.Earned(BOB, 2, 2)));

        assertEquals(3, fired.size());
        assertEquals(ALICE, assertInstanceOf(KothHillCaptureEvent.class, fired.get(0)).getPlayerId());
        assertEquals(BOB, assertInstanceOf(KothPointsEarnEvent.class, fired.get(1)).getPlayerId());
        assertEquals(CAROL, assertInstanceOf(KothPointsEarnEvent.class, fired.get(2)).getPlayerId());
    }
}

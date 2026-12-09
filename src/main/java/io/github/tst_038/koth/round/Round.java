package io.github.tst_038.koth.round;

import io.github.tst_038.koth.hill.Hill;
import io.github.tst_038.koth.hill.Hold;
import io.github.tst_038.koth.standing.Standings;
import io.github.tst_038.koth.stats.KothStats;
import io.github.tst_038.koth.stats.StatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.random.RandomGenerator;
import org.bukkit.DyeColor;

/**
 * One run of KOTH: the hill, what happens on it each second, and the points and stats it brings. It knows the
 * world only through {@link Ground}. Server thread only.
 */
final class Round {

    private final Hill hill;
    private final DyeColor neutral;
    private final Ground ground;
    private final StatBuffer stats;
    private final RandomGenerator random;
    private final Standings standings = new Standings();
    private Optional<DyeColor> colour = Optional.empty();
    private Optional<String> holderName = Optional.empty();

    Round(Hill hill, DyeColor neutral, Ground ground, StatBuffer stats, RandomGenerator random) {
        this.hill = hill;
        this.neutral = neutral;
        this.ground = ground;
        this.stats = stats;
        this.random = random;
    }

    void begin() {
        ground.paint(neutral);
    }

    /** One second: a holder who is gone drops the hill, then whoever stands on it takes it or earns from it. */
    List<RoundEvent> second() {
        List<RoundEvent> events = null;
        var holder = hill.holder();
        if (holder.isPresent()) {
            var gone = ground.gone(holder.get());
            if (gone.isPresent()) {
                events = new ArrayList<>();
                drop(holder.get(), gone.get(), events);
            }
        }
        var onPoint = ground.onPoint();
        var tick = hill.tick(onPoint);
        var overtaken = tick.overtaken();
        if (overtaken.isPresent()) {
            if (events == null) {
                events = new ArrayList<>();
            }
            var hold = overtaken.get();
            standings.addHeld(hold);
            events.add(new RoundEvent.Released(hold, HoldEnd.OVERTAKEN));
        }
        var captured = tick.captured();
        if (captured.isPresent()) {
            if (events == null) {
                events = new ArrayList<>();
            }
            var player = captured.get();
            var name = ground.nameOf(player);
            holderName = Optional.of(name);
            var dye = randomOther(colour, random);
            colour = Optional.of(dye);
            ground.paint(dye);
            ground.captured(name);
            stats.add(player, KothStats.CAPTURES, 1);
            standings.addCapture(player);
            events.add(new RoundEvent.Captured(player, overtaken.map(Hold::holder)));
        }
        var earner = tick.earner();
        if (earner.isPresent()) {
            if (events == null) {
                events = new ArrayList<>();
            }
            var player = earner.get();
            var earned = tick.earned();
            ground.credit(player, earned);
            stats.add(player, KothStats.POINTS, earned);
            events.add(new RoundEvent.Earned(player, earned, standings.addPoints(player, earned)));
        }
        ground.show(bar(onPoint));
        return events == null ? List.of() : events;
    }

    private HillBar bar(List<UUID> onPoint) {
        if (onPoint.size() > 1) {
            return new HillBar.Contested();
        }
        var taker = hill.taker();
        if (taker.isPresent()) {
            return new HillBar.Capturing(ground.nameOf(taker.get()), hill.progress(), hill.captureSeconds());
        }
        return holderName.<HillBar>map(HillBar.Holding::new).orElseGet(HillBar.Free::new);
    }

    /** The player is being sent away: if they hold the hill, it is free at once, not when the next second sees them gone. */
    List<RoundEvent> leave(UUID player, HoldEnd why) {
        if (hill.holder().filter(player::equals).isEmpty()) {
            return List.of();
        }
        var events = new ArrayList<RoundEvent>();
        drop(player, why, events);
        return events;
    }

    private void drop(UUID holder, HoldEnd why, List<RoundEvent> events) {
        hill.drop().ifPresent(hold -> {
            standings.addHeld(hold);
            events.add(new RoundEvent.Released(hold, why));
        });
        ground.dropped(holderName.orElseGet(() -> ground.nameOf(holder)));
        holderName = Optional.empty();
        colour = Optional.empty();
        ground.paint(neutral);
    }

    List<RoundEvent> end(RoundEnd why) {
        var events = new ArrayList<RoundEvent>();
        hill.drop().ifPresent(hold -> {
            standings.addHeld(hold);
            events.add(new RoundEvent.Released(hold, HoldEnd.ROUND_ENDED));
        });
        ground.paint(neutral);
        events.add(new RoundEvent.Ended(why, standings.ranked(), standings.winner()));
        return events;
    }

    /** A random colour other than {@code current}; any colour when there is none. */
    static DyeColor randomOther(Optional<DyeColor> current, RandomGenerator random) {
        var others = Arrays.stream(DyeColor.values()).filter(dye -> !current.equals(Optional.of(dye))).toList();
        return others.get(random.nextInt(others.size()));
    }

    Optional<UUID> holder() {
        return hill.holder();
    }

    /** The holder's name as it was when they took the hill. */
    Optional<String> holderName() {
        return holderName;
    }

    Optional<UUID> taker() {
        return hill.taker();
    }

    int progress() {
        return hill.progress();
    }

    long heldSeconds() {
        return hill.heldSeconds();
    }
}

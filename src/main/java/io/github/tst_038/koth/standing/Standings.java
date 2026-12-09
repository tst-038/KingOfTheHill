package io.github.tst_038.koth.standing;

import io.github.tst_038.koth.hill.Hold;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** The running standings of one round. Server thread only. */
public final class Standings {

    private static final class Tally {
        long points;
        int captures;
        long heldSeconds;
    }

    private final Map<UUID, Tally> tallies = new HashMap<>();

    /** Adds points and returns the player's new total. */
    public long addPoints(UUID player, long points) {
        var tally = tallies.computeIfAbsent(player, ignored -> new Tally());
        tally.points += points;
        return tally.points;
    }

    public void addCapture(UUID player) {
        tallies.computeIfAbsent(player, ignored -> new Tally()).captures++;
    }

    public void addHeld(Hold hold) {
        tallies.computeIfAbsent(hold.holder(), ignored -> new Tally()).heldSeconds += hold.seconds();
    }

    /** The standing of everyone this round saw, best first; the player id breaks the last tie. */
    public List<Standing> ranked() {
        return tallies.entrySet().stream()
                .map(entry -> new Standing(entry.getKey(), entry.getValue().points, entry.getValue().captures, entry.getValue().heldSeconds))
                .sorted(Comparator.comparingLong(Standing::points).reversed()
                        .thenComparing(Comparator.comparingLong(Standing::heldSeconds).reversed())
                        .thenComparing(Comparator.comparingInt(Standing::captures).reversed())
                        .thenComparing(Standing::player))
                .toList();
    }

    /** The single top scorer with more than 0 points; empty on a tie or when nobody scored. */
    public Optional<UUID> winner() {
        var ranked = ranked();
        if (ranked.isEmpty()) {
            return Optional.empty();
        }
        var first = ranked.getFirst();
        if (first.points() <= 0) {
            return Optional.empty();
        }
        if (ranked.size() > 1 && ranked.get(1).points() == first.points()) {
            return Optional.empty();
        }
        return Optional.of(first.player());
    }
}

package io.github.tst_038.koth.round;

import io.github.tst_038.koth.hill.Hold;
import io.github.tst_038.koth.standing.Standing;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Something worth telling other plugins about, in the order it happened within one second. */
sealed interface RoundEvent {

    record Captured(UUID player, Optional<UUID> previous) implements RoundEvent {
    }

    record Released(Hold hold, HoldEnd why) implements RoundEvent {
    }

    record Earned(UUID player, long points, long roundTotal) implements RoundEvent {
    }

    record Ended(RoundEnd why, List<Standing> standings, Optional<UUID> winner) implements RoundEvent {
    }
}

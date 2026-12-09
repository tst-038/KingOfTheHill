package io.github.tst_038.koth.round;

import java.util.UUID;
import org.bukkit.World;

/**
 * A round that is on.
 *
 * @param id the round id every event of the round carries
 * @param world the world whose kills and deaths count
 */
public record ActiveRound(UUID id, World world) {
}

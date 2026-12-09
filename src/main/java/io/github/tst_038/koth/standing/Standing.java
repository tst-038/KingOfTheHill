package io.github.tst_038.koth.standing;

import java.util.UUID;

/**
 * How one player stands in a round.
 *
 * @param player the player
 * @param points points earned on the hill
 * @param captures times the hill was taken
 * @param heldSeconds seconds held, not counting capture seconds
 */
public record Standing(UUID player, long points, int captures, long heldSeconds) {
}

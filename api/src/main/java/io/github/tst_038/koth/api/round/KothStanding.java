package io.github.tst_038.koth.api.round;

import java.util.UUID;

/**
 * One player's result in a round. Standings are ranked by points, then held seconds, then captures,
 * then player id.
 *
 * @param playerId the player
 * @param points the points scored in the round
 * @param captures how often the player captured the hill
 * @param heldSeconds how long the player owned the hill: seconds as owner, on or off the hill, where
 *     the capture second counts 0 and contested seconds count
 */
public record KothStanding(UUID playerId, long points, int captures, long heldSeconds) {
}

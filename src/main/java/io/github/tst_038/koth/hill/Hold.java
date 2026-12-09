package io.github.tst_038.koth.hill;

import java.util.UUID;

/**
 * A hold of the hill that has ended: who held it and for how many seconds, not counting the capture second.
 *
 * @param holder who held the hill
 * @param seconds seconds held since taking it
 */
public record Hold(UUID holder, long seconds) {
}

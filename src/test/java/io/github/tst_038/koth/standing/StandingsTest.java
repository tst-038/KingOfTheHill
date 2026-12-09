package io.github.tst_038.koth.standing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.tst_038.koth.hill.Hold;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StandingsTest {

    private static final UUID A = new UUID(0, 1);
    private static final UUID B = new UUID(0, 2);
    private static final UUID C = new UUID(0, 3);
    private static final UUID D = new UUID(0, 4);
    private static final UUID E = new UUID(0, 5);

    @Test
    void pointsAddUpAndReturnTheNewTotal() {
        var standings = new Standings();

        assertEquals(3, standings.addPoints(A, 3));
        assertEquals(6, standings.addPoints(A, 3));
    }

    @Test
    void rankingIsPointsThenHeldSecondsThenCapturesThenPlayer() {
        var standings = new Standings();
        for (var player : List.of(A, B, C, D)) {
            standings.addPoints(player, 5);
        }
        standings.addPoints(E, 1);

        standings.addHeld(new Hold(A, 1));
        standings.addHeld(new Hold(B, 2));
        standings.addHeld(new Hold(C, 2));
        standings.addHeld(new Hold(D, 2));
        standings.addHeld(new Hold(E, 100));

        standings.addCapture(A);
        standings.addCapture(B);
        standings.addCapture(C);
        standings.addCapture(C);
        standings.addCapture(D);
        standings.addCapture(D);
        for (int i = 0; i < 100; i++) {
            standings.addCapture(E);
        }

        assertEquals(List.of(
                new Standing(C, 5, 2, 2),
                new Standing(D, 5, 2, 2),
                new Standing(B, 5, 1, 2),
                new Standing(A, 5, 1, 1),
                new Standing(E, 1, 100, 100)), standings.ranked());
    }

    @Test
    void rankedIsImmutable() {
        var standings = new Standings();
        standings.addPoints(A, 1);

        assertThrows(UnsupportedOperationException.class, () -> standings.ranked().clear());
    }

    @Test
    void theWinnerIsEmptyWithNoPlayers() {
        assertEquals(Optional.empty(), new Standings().winner());
    }

    @Test
    void theWinnerIsEmptyWhenNobodyScored() {
        var standings = new Standings();
        standings.addCapture(A);
        standings.addHeld(new Hold(A, 5));

        assertEquals(Optional.empty(), standings.winner());
    }

    @Test
    void theWinnerIsEmptyOnATie() {
        var standings = new Standings();
        standings.addPoints(A, 5);
        standings.addPoints(B, 5);

        assertEquals(Optional.empty(), standings.winner());
    }

    @Test
    void theWinnerIsTheSingleTopScorer() {
        var standings = new Standings();
        standings.addPoints(A, 5);
        standings.addPoints(B, 1);

        assertEquals(Optional.of(A), standings.winner());
    }
}

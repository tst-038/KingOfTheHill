package io.github.tst_038.koth.round;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import io.github.tst_038.koth.hill.Hill;
import io.github.tst_038.koth.hill.Hold;
import io.github.tst_038.koth.hill.Scoring;
import io.github.tst_038.koth.standing.Standing;
import io.github.tst_038.koth.stats.KothStats;
import io.github.tst_038.koth.stats.StatBuffer;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.random.RandomGenerator;
import org.bukkit.DyeColor;
import org.junit.jupiter.api.Test;

class RoundTest {

    private static final UUID ALICE = UUID.randomUUID();
    private static final UUID BOB = UUID.randomUUID();

    /** A world where the listed players stand on the hill, and everyone not in {@code gone} may hold it. */
    private static final class FakeGround implements Ground {
        List<UUID> onPoint = List.of();
        final Map<UUID, HoldEnd> gone = new HashMap<>();
        final List<String> told = new ArrayList<>();
        final List<DyeColor> painted = new ArrayList<>();
        long credited;
        HillBar bar;

        @Override
        public List<UUID> onPoint() {
            return onPoint;
        }

        @Override
        public Optional<HoldEnd> gone(UUID player) {
            return Optional.ofNullable(gone.get(player));
        }

        @Override
        public String nameOf(UUID player) {
            return player.equals(ALICE) ? "Alice" : "Bob";
        }

        @Override
        public void paint(DyeColor dye) {
            painted.add(dye);
        }

        @Override
        public void captured(String player) {
            told.add("captured " + player);
        }

        @Override
        public void dropped(String player) {
            told.add("dropped " + player);
        }

        @Override
        public void show(HillBar bar) {
            this.bar = bar;
        }

        @Override
        public void credit(UUID player, long points) {
            credited += points;
        }
    }

    private final FakeGround ground = new FakeGround();
    private final StatBuffer stats = new StatBuffer();
    private final Round round = new Round(new Hill(2, new Scoring(3, 1)), DyeColor.WHITE, ground, stats, RandomGenerator.getDefault());

    private void seconds(int count) {
        for (int i = 0; i < count; i++) {
            round.second();
        }
    }

    private static Round round(FakeGround ground) {
        return new Round(new Hill(2, new Scoring(3, 1)), DyeColor.WHITE, ground, new StatBuffer(), RandomGenerator.getDefault());
    }

    @Test
    void theBarShowsHowTheHillStands() {
        seconds(1);
        assertEquals(new HillBar.Free(), ground.bar);

        ground.onPoint = List.of(ALICE);
        seconds(1);
        assertEquals(new HillBar.Capturing("Alice", 1, 2), ground.bar);

        seconds(1);
        assertEquals(new HillBar.Holding("Alice"), ground.bar);

        ground.onPoint = List.of(ALICE, BOB);
        seconds(1);
        assertEquals(new HillBar.Contested(), ground.bar);

        ground.onPoint = List.of(BOB);
        seconds(1);
        assertEquals(new HillBar.Capturing("Bob", 1, 2), ground.bar);
    }

    @Test
    void theHillIsPaintedNeutralAtTheStartAndTheEnd() {
        round.begin();
        round.end(RoundEnd.SCHEDULE);

        assertEquals(List.of(DyeColor.WHITE, DyeColor.WHITE), ground.painted);
    }

    @Test
    void aCaptureIsToldPaintedAndCounted() {
        ground.onPoint = List.of(ALICE);
        seconds(2);

        assertEquals(Optional.of(ALICE), round.holder());
        assertEquals(Optional.of("Alice"), round.holderName());
        assertEquals(List.of("captured Alice"), ground.told);
        assertEquals(1, ground.painted.size());
        assertEquals(Map.of(ALICE, Map.of(KothStats.CAPTURES, 1L)), stats.drain());
    }

    @Test
    void aCaptureOnAFreeHillHasNoPreviousHolder() {
        ground.onPoint = List.of(ALICE);
        round.second();

        assertEquals(List.of(new RoundEvent.Captured(ALICE, Optional.empty())), round.second());
    }

    @Test
    void anOvertakeReleasesBeforeTheNewCapture() {
        ground.onPoint = List.of(ALICE);
        seconds(2);
        ground.onPoint = List.of(BOB);
        round.second();

        assertEquals(List.of(
                new RoundEvent.Released(new Hold(ALICE, 1), HoldEnd.OVERTAKEN),
                new RoundEvent.Captured(BOB, Optional.of(ALICE))), round.second());
    }

    @Test
    void everyGoneReasonPassesThrough() {
        for (var why : HoldEnd.values()) {
            var ground = new FakeGround();
            var round = round(ground);
            ground.onPoint = List.of(ALICE);
            round.second();
            round.second();
            ground.onPoint = List.of();
            ground.gone.put(ALICE, why);

            assertEquals(List.of(new RoundEvent.Released(new Hold(ALICE, 0), why)), round.second(), why.toString());
        }
    }

    @Test
    void leavingReleasesOnlyTheHolder() {
        ground.onPoint = List.of(ALICE);
        seconds(2);

        assertEquals(List.of(), round.leave(BOB, HoldEnd.KICKED));
        assertEquals(List.of(new RoundEvent.Released(new Hold(ALICE, 0), HoldEnd.LEFT)), round.leave(ALICE, HoldEnd.LEFT));
    }

    @Test
    void earnedEventsCarryTheRunningTotal() {
        ground.onPoint = List.of(ALICE);
        seconds(2);

        assertEquals(List.of(new RoundEvent.Earned(ALICE, 3, 3)), round.second());
        assertEquals(List.of(new RoundEvent.Earned(ALICE, 3, 6)), round.second());
    }

    @Test
    void endingMidHoldReleasesBeforeTheRoundEnds() {
        var ground = new FakeGround();
        var round = new Round(new Hill(2, new Scoring(3, 10)), DyeColor.WHITE, ground, new StatBuffer(), RandomGenerator.getDefault());
        ground.onPoint = List.of(ALICE);
        round.second();
        round.second();
        ground.onPoint = List.of();
        round.second();

        assertEquals(List.of(
                new RoundEvent.Released(new Hold(ALICE, 1), HoldEnd.ROUND_ENDED),
                new RoundEvent.Ended(RoundEnd.SCHEDULE, List.of(new Standing(ALICE, 0, 1, 1)), Optional.empty())),
                round.end(RoundEnd.SCHEDULE));
    }

    @Test
    void anEmptyRoundEndsWithNoStandingsAndNoWinner() {
        assertEquals(List.of(new RoundEvent.Ended(RoundEnd.SCHEDULE, List.of(), Optional.empty())), round.end(RoundEnd.SCHEDULE));
    }

    @Test
    void aDeadHolderStillInTheWorldKeepsTheHill() {
        var ground = new FakeGround();
        var round = new Round(new Hill(2, new Scoring(3, 10)), DyeColor.WHITE, ground, new StatBuffer(), RandomGenerator.getDefault());
        ground.onPoint = List.of(ALICE);
        round.second();
        round.second();
        ground.onPoint = List.of();

        assertEquals(List.of(), round.second());
        assertEquals(Optional.of(ALICE), round.holder());
    }

    @Test
    void theHolderEarnsPointsEverySecondAfterTheCapture() {
        ground.onPoint = List.of(ALICE);
        seconds(2);
        seconds(2);

        assertEquals(6, ground.credited);
        assertEquals(6L, stats.drain().get(ALICE).get(KothStats.POINTS));
    }

    @Test
    void aNewCaptureIsAnotherColour() {
        ground.onPoint = List.of(ALICE);
        seconds(2);
        ground.onPoint = List.of(BOB);
        seconds(2);

        assertEquals(Optional.of(BOB), round.holder());
        assertNotEquals(ground.painted.get(0), ground.painted.get(1));
    }

    @Test
    void aHolderWhoIsGoneDropsTheHillAndEarnsNothingMore() {
        ground.onPoint = List.of(ALICE);
        seconds(2);
        ground.gone.put(ALICE, HoldEnd.QUIT);
        ground.onPoint = List.of();

        assertEquals(List.of(new RoundEvent.Released(new Hold(ALICE, 0), HoldEnd.QUIT)), round.second());
        seconds(2);

        assertEquals(Optional.empty(), round.holder());
        assertEquals(Optional.empty(), round.holderName());
        assertEquals(List.of("captured Alice", "dropped Alice"), ground.told);
        assertEquals(0, ground.credited);
        assertEquals(2, ground.painted.size());
        assertEquals(DyeColor.WHITE, ground.painted.get(1));
    }

    @Test
    void aHolderSentAwayDropsTheHillAtOnce() {
        ground.onPoint = List.of(ALICE);
        seconds(2);

        round.leave(BOB, HoldEnd.KICKED);
        assertEquals(Optional.of(ALICE), round.holder());

        round.leave(ALICE, HoldEnd.KICKED);
        assertEquals(Optional.empty(), round.holder());
        assertEquals(List.of("captured Alice", "dropped Alice"), ground.told);
        assertEquals(DyeColor.WHITE, ground.painted.getLast());
    }

    @Test
    void aRandomOtherColourIsNeverTheCurrentOne() {
        var random = new Random(1);
        for (int i = 0; i < 200; i++) {
            assertNotEquals(DyeColor.RED, Round.randomOther(Optional.of(DyeColor.RED), random));
        }
    }

    @Test
    void withNoCurrentColourEveryColourCanCome() {
        var random = new Random(1);
        var seen = EnumSet.noneOf(DyeColor.class);
        for (int i = 0; i < 500; i++) {
            seen.add(Round.randomOther(Optional.empty(), random));
        }
        assertEquals(DyeColor.values().length, seen.size());
    }
}

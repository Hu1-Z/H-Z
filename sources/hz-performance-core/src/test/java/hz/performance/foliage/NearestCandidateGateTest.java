package hz.performance.foliage;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

final class NearestCandidateGateTest {
    private record Candidate(int id, double raw, boolean visible, boolean plot) {}
    private record Entry(int id, double score) {}
    private record Selection(List<Entry> selected, int visibilityCalls) {}

    private static Selection select(List<Candidate> candidates, boolean prune) {
        List<Entry> result = new ArrayList<>();
        int calls = 0;
        for (Candidate c : candidates) {
            double worst = result.size() == 16 ? result.getLast().score() : Double.MAX_VALUE;
            double score = c.plot() ? 0.0 : c.raw();
            if (!c.plot() && !(prune && NearestCandidateGate.canSkipVisibility(score, worst))) {
                calls++;
                if (!c.visible()) score += 1.0E12;
            }
            if (!(score < worst)) continue;
            int slot = 0;
            while (slot < result.size() && !(score < result.get(slot).score())) slot++;
            result.add(slot, new Entry(c.id(), score));
            if (result.size() > 16) result.removeLast();
        }
        return new Selection(result, calls);
    }

    @Test void boundaryAndTieCases() {
        assertFalse(NearestCandidateGate.canSkipVisibility(1, Double.MAX_VALUE));
        assertTrue(NearestCandidateGate.canSkipVisibility(7, 7));
        assertFalse(NearestCandidateGate.canSkipVisibility(6.999, 7));
        assertFalse(NearestCandidateGate.canSkipVisibility(Double.NaN, 7));
        assertTrue(NearestCandidateGate.canSkipVisibility(Double.POSITIVE_INFINITY, 7));
    }

    @Test void selectedKeysAndScoresStayIdentical() {
        Random random = new Random(12345678L);
        long oldCalls = 0, newCalls = 0;
        for (int run = 0; run < 2000; run++) {
            List<Candidate> candidates = new ArrayList<>();
            int count = random.nextInt(1000);
            for (int i = 0; i < count; i++) {
                double d = random.nextInt(20000);
                if (run % 10 == 0) d += 1.0E12;
                candidates.add(new Candidate(i, d, random.nextBoolean(), random.nextInt(33) == 0));
            }
            Selection old = select(candidates, false);
            Selection updated = select(candidates, true);
            assertEquals(old.selected(), updated.selected(), "run " + run);
            assertTrue(updated.visibilityCalls() <= old.visibilityCalls());
            oldCalls += old.visibilityCalls();
            newCalls += updated.visibilityCalls();
        }
        assertTrue(newCalls < oldCalls);
    }

    @Test void hiddenAndEqualScoresRetainOriginalOrdering() {
        List<Candidate> candidates = new ArrayList<>();
        for (int i = 0; i < 80; i++) candidates.add(new Candidate(i, i % 4, i % 3 == 0, false));
        candidates.add(new Candidate(81, Double.NaN, false, false));
        candidates.add(new Candidate(82, Double.POSITIVE_INFINITY, true, false));
        assertEquals(select(candidates, false).selected(), select(candidates, true).selected());
    }
}

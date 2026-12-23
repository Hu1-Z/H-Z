package hz.performance.map;

import java.util.function.Predicate;
import hz.performance.Metrics;

public final class TopSection {
    private TopSection() {}
    public static <T> int height(T[] sections, int bottom, int start, Predicate<T> empty) {
        Metrics.HEIGHT_QUERIES.inc();
        int pivot = Math.max(0, Math.min((start - bottom) >> 4, sections.length - 1));
        for (int i = sections.length - 1; i >= 0; --i) {
            if (empty.test(sections[i])) continue;
            int y = bottom + (i << 4) + 15;
            // Keep the original sentinel behavior even for non-aligned custom worlds.
            if (y == 0 && i >= pivot) { i = pivot; continue; }
            if (i > pivot) Metrics.HEIGHT_SKIPS.add(i - pivot);
            return y;
        }
        return 0;
    }
}

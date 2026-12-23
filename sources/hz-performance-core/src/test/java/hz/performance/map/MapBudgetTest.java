package hz.performance.map;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class MapBudgetTest {
    @Test void capNeverIncreasesOriginalBudget() {
        for (long original = -2; original <= 50; original++) {
            long result = MapBudget.limit(original, true, 2000);
            assertTrue(result <= original);
            assertTrue(result * 86960L <= 2_000_000L);
        }
    }
    @Test void preserveMenusAndOptOut() {
        assertEquals(50L, MapBudget.limit(50, false, 2000));
        assertEquals(50L, MapBudget.limit(50, true, 0));
        assertEquals(5L, MapBudget.limit(5, true, 2000));
        assertEquals(22L, MapBudget.limit(50, true, 2000));
    }
}

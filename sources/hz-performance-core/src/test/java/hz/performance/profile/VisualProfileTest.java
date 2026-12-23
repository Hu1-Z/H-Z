package hz.performance.profile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

final class VisualProfileTest {
    @TempDir Path temp;
    @Test void capsRespectOriginalValues() {
        assertEquals(1500,VisualProfile.QUALITY.amount(1500));
        assertEquals(750,VisualProfile.BALANCED.amount(1500));
        assertEquals(100,VisualProfile.BALANCED.amount(100));
        assertEquals(250,VisualProfile.PERFORMANCE.amount(1500));
        assertEquals(0,VisualProfile.PERFORMANCE.amount(0));
        assertEquals(12,VisualProfile.BALANCED.distance(16));
        assertEquals(5,VisualProfile.BALANCED.distance(5));
        assertEquals(8,VisualProfile.PERFORMANCE.distance(16));
        assertEquals(1f,VisualProfile.BALANCED.storm(1.5f));
        assertEquals(.6f,VisualProfile.PERFORMANCE.storm(1.5f));
        assertEquals(.4f,VisualProfile.BALANCED.storm(.4f));
    }
    @Test void decorationPolicy() {
        assertTrue(VisualProfile.QUALITY.leaves());
        assertFalse(VisualProfile.BALANCED.leaves());
        assertTrue(VisualProfile.BALANCED.streaks());
        assertFalse(VisualProfile.PERFORMANCE.streaks());
        int[] counts = new int[VisualProfile.values().length];
        for (int i=0;i<1000;i++)
            for (VisualProfile p:VisualProfile.values())
                if (p.allowGroundSnow(i)) counts[p.ordinal()]++;
        assertArrayEquals(new int[]{1000,250,0},counts);
        assertTrue(VisualProfile.BALANCED.allowGroundSnow(Integer.MIN_VALUE));
    }
    @Test void defaultsPersistenceAndRecovery() throws Exception {
        Path config = temp.resolve("config").resolve("hz-performance-visual.txt");
        var store = new ProfileStore(config);
        assertEquals(VisualProfile.BALANCED,store.get());
        assertFalse(Files.exists(config));
        for (VisualProfile value:VisualProfile.values()) {
            store.set(value);
            store.save();
            assertEquals(value,new ProfileStore(config).get());
        }
        Files.writeString(config,"broken");
        assertEquals(VisualProfile.QUALITY,new ProfileStore(config).get());
        try (var files=Files.list(config.getParent())) { assertEquals(1,files.count()); }
    }
}

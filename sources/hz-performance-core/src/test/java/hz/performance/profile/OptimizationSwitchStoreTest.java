package hz.performance.profile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
class OptimizationSwitchStoreTest {
    @TempDir Path temp;
    @Test void switchesOnlyAfterRestartAndCanBeReenabled() throws Exception{
        Path file=temp.resolve("disabled.txt");
        var first=new OptimizationSwitchStore(file);
        assertFalse(first.disabledAtStartup());
        first.request(true);first.save();
        assertTrue(first.restartRequired());
        assertFalse(first.disabledAtStartup());
        var next=new OptimizationSwitchStore(file);
        assertTrue(next.disabledAtStartup());
        assertTrue(next.requested());
        next.request(false);next.save();
        assertTrue(next.restartRequired());
        assertFalse(new OptimizationSwitchStore(file).disabledAtStartup());
    }
    @Test void corruptFileFailsClosed() throws Exception{
        Path file=temp.resolve("disabled.txt");Files.writeString(file,"unexpected");
        assertTrue(new OptimizationSwitchStore(file).disabledAtStartup());
    }
}

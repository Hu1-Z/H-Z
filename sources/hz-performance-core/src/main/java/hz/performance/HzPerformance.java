package hz.performance;

import net.neoforged.fml.common.Mod;
import org.slf4j.LoggerFactory;

@Mod("hz_performance")
public final class HzPerformance {
    public HzPerformance() {
        LoggerFactory.getLogger("H-Z Performance").info(
            "H-Z Performance 0.1.0-alpha.4 loaded; foliage pruning={}, particle collision skip={}",
            Boolean.parseBoolean(System.getProperty("hz.foliage.prune", "true")),
            Boolean.parseBoolean(System.getProperty("hz.particle.skipFinishedCollision", "true")));
    }
}

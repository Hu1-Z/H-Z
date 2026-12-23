package hz.performance;

import net.neoforged.fml.common.Mod;
import org.slf4j.LoggerFactory;

@Mod("hz_performance")
public final class HzPerformance {
    public HzPerformance() {
        LoggerFactory.getLogger("H-Z Performance").info(
            "H-Z Performance 0.1.0-alpha.1 loaded; foliage pruning={}",
            Boolean.parseBoolean(System.getProperty("hz.foliage.prune", "true")));
    }
}

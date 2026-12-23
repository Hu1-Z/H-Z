package hz.performance;

import net.neoforged.fml.common.Mod;
import org.slf4j.LoggerFactory;

@Mod("hz_performance")
public final class HzPerformance {
    public HzPerformance() {
        LoggerFactory.getLogger("H-Z Performance").info(
            "H-Z Performance 0.2.1 loaded, enabled={}, workers={}, mesh cache MiB={}, stats={}",
            Boolean.parseBoolean(System.getProperty("hz.enabled", "true")),
            Math.clamp(Integer.getInteger("hz.workers",2),1,8),
            Math.clamp(Integer.getInteger("hz.foliage.cacheMiB",16),0,128),
            Boolean.getBoolean("hz.stats"));
    }
}

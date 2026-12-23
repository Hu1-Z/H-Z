package hz.performance.profile;

import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.LoggerFactory;

public final class ClientProfiles {
    private static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("hz.enabled","true"))
        && Boolean.parseBoolean(System.getProperty("hz.visualProfiles","true"));
    private static final class Holder {
        static final ProfileStore STORE = new ProfileStore(FMLPaths.CONFIGDIR.get().resolve("hz-performance-visual.txt"));
    }
    private ClientProfiles() {}
    public static boolean enabled() { return ENABLED; }
    public static VisualProfile get() { return ENABLED ? Holder.STORE.get() : VisualProfile.QUALITY; }
    public static void set(VisualProfile value) { if (ENABLED) Holder.STORE.set(value); }
    public static void save() {
        if (!ENABLED) return;
        try {
            Holder.STORE.save();
            LoggerFactory.getLogger("H-Z Performance").info("Visual profile applied: {}",get());
        } catch (java.io.IOException e) {
            LoggerFactory.getLogger("H-Z Performance").warn("Could not save H-Z visual profile; the current choice is active until restart.",e);
        }
    }
}

package hz.performance.animation;

import hz.performance.Metrics;
import java.util.regex.Pattern;

/** Only used by ItemModelHelper's private read-only split consumers. */
public final class BoneNames {
    private static final String REGEX = "(?<=\\D)(?=\\d)";
    private static final Pattern PATTERN = Pattern.compile(REGEX);
    private static final ThreadLocal<BoneNames> LOCAL = ThreadLocal.withInitial(BoneNames::new);
    private final String[] keys = new String[512];
    private final String[][] parts = new String[512][];
    public static String[] split(String name, String regex) {
        if (!REGEX.equals(regex) || name.length() > 128) return name.split(regex);
        BoneNames cache = LOCAL.get();
        int slot = name.hashCode() & 511;
        if (name.equals(cache.keys[slot])) {
            Metrics.BONE_HIT.inc();
            return cache.parts[slot];
        }
        Metrics.BONE_MISS.inc();
        String[] result = PATTERN.split(name);
        cache.keys[slot] = name;
        cache.parts[slot] = result;
        return result;
    }
}

package hz.performance;

/** Client-local runtime master switch. Individual startup options remain authoritative. */
public final class RuntimeSwitch {
    private static volatile boolean enabled = Boolean.parseBoolean(System.getProperty("hz.enabled","true"));
    private RuntimeSwitch(){}
    public static boolean enabled(){return enabled;}
    public static void set(boolean value){enabled=value;}
}

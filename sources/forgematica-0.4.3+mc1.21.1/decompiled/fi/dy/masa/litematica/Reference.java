package fi.dy.masa.litematica;

import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.DetectedVersion;

public class Reference {
   public static final String MOD_ID = "litematica";
   public static final String MOD_NAME = "Litematica";
   public static final String MOD_VERSION = StringUtils.getModVersionString("litematica");
   public static final String MC_VERSION = DetectedVersion.BUILT_IN.getName();
   public static final String MOD_TYPE = "neoforge";
   public static final String MOD_STRING = "litematica-neoforge-" + MC_VERSION + "-" + MOD_VERSION;
}

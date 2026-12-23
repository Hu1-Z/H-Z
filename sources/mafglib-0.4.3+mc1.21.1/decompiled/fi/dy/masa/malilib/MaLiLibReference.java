package fi.dy.masa.malilib;

import fi.dy.masa.malilib.util.StringUtils;
import java.nio.file.Path;
import net.minecraft.SharedConstants;
import team.cagayakegirls.mafglib.utils.ModPlatform;

public class MaLiLibReference {
   public static final String MOD_ID = "malilib";
   public static final String MOD_NAME = "MaLiLib";
   public static final String MOD_VERSION = StringUtils.getModVersionString("malilib");
   public static final String MC_VERSION = SharedConstants.getCurrentVersion().getId();
   public static final int MC_DATA_VERSION = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
   public static final Path GAME_DIR = ModPlatform.getGameDir();
   public static final Path CONFIG_DIR = ModPlatform.getConfigDir();
   public static final boolean DEBUG_MODE = false;
   public static final boolean ANSI_MODE = false;
   public static final boolean EXPERIMENTAL_MODE = false;
}

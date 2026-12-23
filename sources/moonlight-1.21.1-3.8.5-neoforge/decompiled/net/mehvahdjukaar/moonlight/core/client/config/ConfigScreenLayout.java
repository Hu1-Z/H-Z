package net.mehvahdjukaar.moonlight.core.client.config;

import net.mehvahdjukaar.moonlight.api.client.gui.MoonlightIcons;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigType;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigReloadType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public final class ConfigScreenLayout {
   public static final int HEADER = 44;
   public static final int FOOTER = 36;
   public static final int GAP = 4;
   public static final int FONT_LINE_HEIGHT = 9;
   public static final int CONTROL_HEIGHT = 20;
   public static final int CONTROL_WIDTH = 96;
   public static final int ARROW_WIDTH = 12;
   public static final int RESET_WIDTH = 20;
   public static final int ITEM_HEIGHT = 24;
   public static final int SELECT_ITEM_HEIGHT = 30;
   public static final int ROW_WIDTH = 280;
   public static final int ROW_SIDE_ROOM = 28;
   public static final int ROW_ICON = 16;
   public static final int DESC_IMAGE_SIZE = 48;
   public static final int PANE_MIN_WIDTH = 104;
   public static final int PANE_MAX_WIDTH = 170;
   public static final int PANE_PAD = 8;
   public static final int GRID_SIDE_MARGIN = 24;
   public static final int GRID_PAD = 8;
   public static final int MOD_ICON_SIZE = 32;
   public static final int TITLE_SEARCH_GAP = 5;
   public static final int TITLE_Y_WITH_SEARCH = 7;
   public static final int SEARCH_Y = 21;

   static int paneWidth(int screenWidth) {
      return Mth.clamp(screenWidth / 3, 104, 170);
   }

   @Nullable
   static ResourceLocation reloadIcon(ConfigReloadType type) {
      return switch (type) {
         case WORLD_RELOAD -> MoonlightIcons.WORLD_RELOAD;
         case GAME_RESTART -> MoonlightIcons.GAME_RESTART;
         case NONE -> null;
      };
   }

   static ResourceLocation configFileIcon(ConfigType type) {
      return switch (type) {
         case CLIENT -> MoonlightIcons.CONFIG_CLIENT;
         case COMMON_SYNCED -> MoonlightIcons.CONFIG_SERVER;
         case COMMON -> MoonlightIcons.CONFIG_COMMON;
      };
   }
}

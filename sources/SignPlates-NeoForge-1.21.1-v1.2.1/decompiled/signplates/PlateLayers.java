package signplates;

import java.util.List;
import net.minecraft.world.item.Items;

public final class PlateLayers {
   public static final List<PlateLayers.Layer> FRAMES = List.of(
      new PlateLayers.Layer("none", ""),
      new PlateLayers.Layer("iron", "sign_plates:block/frames/iron"),
      new PlateLayers.Layer("copper", "sign_plates:block/frames/copper"),
      new PlateLayers.Layer("gold", "sign_plates:block/frames/gold"),
      new PlateLayers.Layer("coal", "sign_plates:block/frames/coal"),
      new PlateLayers.Layer("dyed_white", "sign_plates:block/frames/dyed_white"),
      new PlateLayers.Layer("dyed_orange", "sign_plates:block/frames/dyed_orange"),
      new PlateLayers.Layer("dyed_magenta", "sign_plates:block/frames/dyed_magenta"),
      new PlateLayers.Layer("dyed_light_blue", "sign_plates:block/frames/dyed_light_blue"),
      new PlateLayers.Layer("dyed_yellow", "sign_plates:block/frames/dyed_yellow"),
      new PlateLayers.Layer("dyed_lime", "sign_plates:block/frames/dyed_lime"),
      new PlateLayers.Layer("dyed_pink", "sign_plates:block/frames/dyed_pink"),
      new PlateLayers.Layer("dyed_gray", "sign_plates:block/frames/dyed_gray"),
      new PlateLayers.Layer("dyed_light_gray", "sign_plates:block/frames/dyed_light_gray"),
      new PlateLayers.Layer("dyed_cyan", "sign_plates:block/frames/dyed_cyan"),
      new PlateLayers.Layer("dyed_purple", "sign_plates:block/frames/dyed_purple"),
      new PlateLayers.Layer("dyed_blue", "sign_plates:block/frames/dyed_blue"),
      new PlateLayers.Layer("dyed_brown", "sign_plates:block/frames/dyed_brown"),
      new PlateLayers.Layer("dyed_green", "sign_plates:block/frames/dyed_green"),
      new PlateLayers.Layer("dyed_red", "sign_plates:block/frames/dyed_red"),
      new PlateLayers.Layer("dyed_black", "sign_plates:block/frames/dyed_black"),
      new PlateLayers.Layer("dyed_maroon", "sign_plates:block/frames/dyed_maroon"),
      new PlateLayers.Layer("dyed_rose", "sign_plates:block/frames/dyed_rose"),
      new PlateLayers.Layer("dyed_coral", "sign_plates:block/frames/dyed_coral"),
      new PlateLayers.Layer("dyed_indigo", "sign_plates:block/frames/dyed_indigo"),
      new PlateLayers.Layer("dyed_navy", "sign_plates:block/frames/dyed_navy"),
      new PlateLayers.Layer("dyed_slate", "sign_plates:block/frames/dyed_slate"),
      new PlateLayers.Layer("dyed_olive", "sign_plates:block/frames/dyed_olive"),
      new PlateLayers.Layer("dyed_amber", "sign_plates:block/frames/dyed_amber"),
      new PlateLayers.Layer("dyed_beige", "sign_plates:block/frames/dyed_beige"),
      new PlateLayers.Layer("dyed_teal", "sign_plates:block/frames/dyed_teal"),
      new PlateLayers.Layer("dyed_mint", "sign_plates:block/frames/dyed_mint"),
      new PlateLayers.Layer("dyed_aqua", "sign_plates:block/frames/dyed_aqua"),
      new PlateLayers.Layer("dyed_verdant", "sign_plates:block/frames/dyed_verdant"),
      new PlateLayers.Layer("dyed_forest", "sign_plates:block/frames/dyed_forest"),
      new PlateLayers.Layer("dyed_ginger", "sign_plates:block/frames/dyed_ginger"),
      new PlateLayers.Layer("dyed_tan", "sign_plates:block/frames/dyed_tan")
   );
   public static final List<PlateLayers.Layer> BACKGROUNDS = List.of(
      new PlateLayers.Layer("none", ""),
      new PlateLayers.Layer("iron", "sign_plates:block/backgrounds/iron"),
      new PlateLayers.Layer("spruce", "minecraft:block/spruce_log_top"),
      new PlateLayers.Layer("oak", "minecraft:block/oak_log_top"),
      new PlateLayers.Layer("birch", "minecraft:block/birch_log_top"),
      new PlateLayers.Layer("jungle", "minecraft:block/jungle_log_top"),
      new PlateLayers.Layer("acacia", "minecraft:block/acacia_log_top"),
      new PlateLayers.Layer("dark_oak", "minecraft:block/dark_oak_log_top"),
      new PlateLayers.Layer("mangrove", "minecraft:block/mangrove_log_top"),
      new PlateLayers.Layer("cherry", "minecraft:block/cherry_log_top"),
      new PlateLayers.Layer("bamboo", "minecraft:block/bamboo_block_top"),
      new PlateLayers.Layer("crimson", "minecraft:block/crimson_stem_top"),
      new PlateLayers.Layer("warped", "minecraft:block/warped_stem_top"),
      new PlateLayers.Layer("white_concrete", "minecraft:block/white_concrete"),
      new PlateLayers.Layer("orange_concrete", "minecraft:block/orange_concrete"),
      new PlateLayers.Layer("magenta_concrete", "minecraft:block/magenta_concrete"),
      new PlateLayers.Layer("light_blue_concrete", "minecraft:block/light_blue_concrete"),
      new PlateLayers.Layer("yellow_concrete", "minecraft:block/yellow_concrete"),
      new PlateLayers.Layer("lime_concrete", "minecraft:block/lime_concrete"),
      new PlateLayers.Layer("pink_concrete", "minecraft:block/pink_concrete"),
      new PlateLayers.Layer("gray_concrete", "minecraft:block/gray_concrete"),
      new PlateLayers.Layer("light_gray_concrete", "minecraft:block/light_gray_concrete"),
      new PlateLayers.Layer("cyan_concrete", "minecraft:block/cyan_concrete"),
      new PlateLayers.Layer("purple_concrete", "minecraft:block/purple_concrete"),
      new PlateLayers.Layer("blue_concrete", "minecraft:block/blue_concrete"),
      new PlateLayers.Layer("brown_concrete", "minecraft:block/brown_concrete"),
      new PlateLayers.Layer("green_concrete", "minecraft:block/green_concrete"),
      new PlateLayers.Layer("red_concrete", "minecraft:block/red_concrete"),
      new PlateLayers.Layer("black_concrete", "minecraft:block/black_concrete"),
      new PlateLayers.Layer("nether_bricks", "minecraft:block/nether_bricks"),
      new PlateLayers.Layer("stone_bricks", "minecraft:block/stone_bricks"),
      new PlateLayers.Layer("deepslate_bricks", "minecraft:block/deepslate_bricks"),
      new PlateLayers.Layer("mud_bricks", "minecraft:block/mud_bricks"),
      new PlateLayers.Layer("bricks", "minecraft:block/bricks"),
      new PlateLayers.Layer("end_stone_bricks", "minecraft:block/end_stone_bricks"),
      new PlateLayers.Layer("prismarine_bricks", "minecraft:block/prismarine_bricks"),
      new PlateLayers.Layer("dye_depot_maroon_concrete", "dye_depot:block/maroon_concrete"),
      new PlateLayers.Layer("dye_depot_rose_concrete", "dye_depot:block/rose_concrete"),
      new PlateLayers.Layer("dye_depot_coral_concrete", "dye_depot:block/coral_concrete"),
      new PlateLayers.Layer("dye_depot_indigo_concrete", "dye_depot:block/indigo_concrete"),
      new PlateLayers.Layer("dye_depot_navy_concrete", "dye_depot:block/navy_concrete"),
      new PlateLayers.Layer("dye_depot_slate_concrete", "dye_depot:block/slate_concrete"),
      new PlateLayers.Layer("dye_depot_olive_concrete", "dye_depot:block/olive_concrete"),
      new PlateLayers.Layer("dye_depot_amber_concrete", "dye_depot:block/amber_concrete"),
      new PlateLayers.Layer("dye_depot_beige_concrete", "dye_depot:block/beige_concrete"),
      new PlateLayers.Layer("dye_depot_teal_concrete", "dye_depot:block/teal_concrete"),
      new PlateLayers.Layer("dye_depot_mint_concrete", "dye_depot:block/mint_concrete"),
      new PlateLayers.Layer("dye_depot_aqua_concrete", "dye_depot:block/aqua_concrete"),
      new PlateLayers.Layer("dye_depot_verdant_concrete", "dye_depot:block/verdant_concrete"),
      new PlateLayers.Layer("dye_depot_forest_concrete", "dye_depot:block/forest_concrete"),
      new PlateLayers.Layer("dye_depot_ginger_concrete", "dye_depot:block/ginger_concrete"),
      new PlateLayers.Layer("dye_depot_tan_concrete", "dye_depot:block/tan_concrete")
   );

   public static PlateTint dyedFrame(int index) {
      String name = FRAMES.get(index).id();
      if (!name.startsWith("dyed_")) {
         return PlateTint.NONE;
      }

      String color = name.substring("dyed_".length());

      for (PlateTint tint : PlateTint.values()) {
         if (tint.getSerializedName().equals(color)) {
            return tint;
         }
      }

      return PlateTint.NONE;
   }

   public static boolean frameAvailable(int index) {
      PlateTint tint = dyedFrame(index);
      return tint == PlateTint.NONE || PlateStyle.dye(tint) != Items.AIR;
   }

   public static boolean backgroundAvailable(int index) {
      String texture = BACKGROUNDS.get(index).texture();
      if (!texture.startsWith("dye_depot:block/")) {
         return true;
      }

      String color = texture.substring("dye_depot:block/".length()).replace("_concrete", "");

      for (PlateTint tint : PlateTint.values()) {
         if (tint.getSerializedName().equals(color)) {
            return PlateStyle.dye(tint) != Items.AIR;
         }
      }

      return false;
   }

   public static int index(List<PlateLayers.Layer> layers, String id) {
      for (int i = 0; i < layers.size(); i++) {
         if (layers.get(i).id().equals(id)) {
            return i;
         }
      }

      return 0;
   }

   private PlateLayers() {
   }

   public record Layer(String id, String texture) {
   }
}

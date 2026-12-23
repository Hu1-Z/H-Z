package signplates;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

public enum PlateTint implements StringRepresentable {
   NONE("none", null, 16777215, 16777215),
   WHITE("white", DyeColor.WHITE, 15660287, 16777215),
   ORANGE("orange", DyeColor.ORANGE, 14716207, 16758086),
   MAGENTA("magenta", DyeColor.MAGENTA, 13131494, 16747263),
   LIGHT_BLUE("light_blue", DyeColor.LIGHT_BLUE, 8509951, 12119807),
   YELLOW("yellow", DyeColor.YELLOW, 15129686, 16047460),
   LIME("lime", DyeColor.LIME, 9101372, 12517223),
   PINK("pink", DyeColor.PINK, 15634384, 16756966),
   GRAY("gray", DyeColor.GRAY, 6779002, 10134961),
   LIGHT_GRAY("light_gray", DyeColor.LIGHT_GRAY, 11845320, 14213352),
   CYAN("cyan", DyeColor.CYAN, 4246230, 8256255),
   PURPLE("purple", DyeColor.PURPLE, 9331680, 12885247),
   BLUE("blue", DyeColor.BLUE, 5671924, 9156863),
   BROWN("brown", DyeColor.BROWN, 10576701, 13403739),
   GREEN("green", DyeColor.GREEN, 6534970, 9955938),
   RED("red", DyeColor.RED, 15751758, 16745333),
   BLACK("black", DyeColor.BLACK, 3290941, 6449781),
   MAROON("maroon", null, 8070931, 11168090),
   ROSE("rose", null, 16735844, 16750235),
   CORAL("coral", null, 14645080, 15310986),
   INDIGO("indigo", null, 3350103, 7365251),
   NAVY("navy", null, 1391972, 5994387),
   SLATE("slate", null, 5004934, 8753834),
   OLIVE("olive", null, 9211690, 11908961),
   AMBER("amber", null, 14135040, 14993484),
   BEIGE("beige", null, 14800291, 15327936),
   TEAL("teal", null, 3111783, 7187097),
   MINT("mint", null, 3722877, 7658911),
   AQUA("aqua", null, 6222028, 9893341),
   VERDANT("verdant", null, 2447124, 6782810),
   FOREST("forest", null, 3318566, 7389799),
   GINGER("ginger", null, 13590817, 14520419),
   TAN("tan", null, 16030813, 16235149);

   private final String name;
   private final DyeColor dyeColor;
   private final int baseTintColor;
   private final int glowTintColor;

   PlateTint(String name, DyeColor dyeColor, int baseTintColor, int glowTintColor) {
      this.name = name;
      this.dyeColor = dyeColor;
      this.baseTintColor = baseTintColor;
      this.glowTintColor = glowTintColor;
   }

   public String getSerializedName() {
      return this.name;
   }

   public int getTintColor() {
      return this.baseTintColor;
   }

   public int getGlowTintColor() {
      return this.glowTintColor;
   }

   public static PlateTint fromItem(ItemStack stack) {
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      if ((id.getNamespace().equals("minecraft") || id.getNamespace().equals("dye_depot")) && id.getPath().endsWith("_dye")) {
         String name = id.getPath().substring(0, id.getPath().length() - 4);

         for (PlateTint tint : values()) {
            if (tint != NONE && tint.name.equals(name)) {
               return tint;
            }
         }
      }

      return NONE;
   }

   public static PlateTint fromDyeColor(DyeColor dyeColor) {
      if (dyeColor == null) {
         return NONE;
      }

      String dyeName = dyeColor.getSerializedName();

      for (PlateTint tint : values()) {
         if (tint.dyeColor == dyeColor || tint.name.equals(dyeName)) {
            return tint;
         }
      }

      return NONE;
   }
}

package com.railwayteam.railways.content.smokestack;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.registry.CRTags;
import com.railwayteam.railways.util.TextUtils;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

public enum SmokestackStyle implements StringRepresentable, BlockStateBlockItemGroup.IStyle<SmokestackStyle.Context> {
   STEEL(SmokestackStyle.Material.STEEL),
   BRASS_CAP_STEEL(SmokestackStyle.Material.STEEL, SmokestackStyle.Material.BRASS),
   COPPER_CAP_STEEL(SmokestackStyle.Material.STEEL, SmokestackStyle.Material.COPPER),
   IRON_CAP_STEEL(SmokestackStyle.Material.STEEL, SmokestackStyle.Material.IRON),
   BRASS(SmokestackStyle.Material.BRASS),
   COPPER_CAP_BRASS(SmokestackStyle.Material.BRASS, SmokestackStyle.Material.COPPER),
   IRON_CAP_BRASS(SmokestackStyle.Material.BRASS, SmokestackStyle.Material.IRON),
   COPPER(SmokestackStyle.Material.COPPER),
   BRASS_CAP_COPPER(SmokestackStyle.Material.COPPER, SmokestackStyle.Material.BRASS),
   IRON_CAP_COPPER(SmokestackStyle.Material.COPPER, SmokestackStyle.Material.IRON);

   private final String model;
   private final String segmentModel;
   private final String langName;

   SmokestackStyle(SmokestackStyle.Material material) {
      this.model = material.id();
      this.segmentModel = material.id();
      this.langName = material.lang();
   }

   SmokestackStyle(SmokestackStyle.Material material, SmokestackStyle.Material capMaterial) {
      this.model = capMaterial.id() + "_cap_" + material.id();
      this.segmentModel = material.id();
      this.langName = TextUtils.titleCaseConversion(capMaterial.lang() + " Capped " + material.lang());
   }

   public ResourceLocation getModel(SmokestackStyle.Context context) {
      return Railways.asResource("block/" + context.prefix + this.model + context.modelSuffix);
   }

   public ResourceLocation getTexture(String variant) {
      return !variant.equals("caboosestyle")
         ? Railways.asResource("block/smokestack/" + variant + "/" + this.model)
         : Railways.asResource("block/smokestack/caboosestyle");
   }

   public ResourceLocation getSegmentTexture(String variant) {
      return Railways.asResource("block/smokestack/" + variant + "/segment_" + this.segmentModel);
   }

   @NotNull
   public String getSerializedName() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public String getLangName(SmokestackStyle.Context context) {
      return this.langName + " " + TextUtils.titleCaseConversion(context.description);
   }

   public String getBlockId(SmokestackStyle.Context context) {
      return context.prefix + this.model;
   }

   public String getBlockId() {
      return this.model;
   }

   public static TagKey<Item> variantToTagKey(String variant) {
      return switch (variant) {
         case "caboosestyle" -> CRTags.AllItemTags.CABOOSESTYLE_STACK.tag;
         case "long" -> CRTags.AllItemTags.LONG_STACK.tag;
         case "coalburner" -> CRTags.AllItemTags.COALBURNER_STACK.tag;
         case "oilburner" -> CRTags.AllItemTags.OILBURNER_STACK.tag;
         case "streamlined" -> CRTags.AllItemTags.STREAMLINED_STACK.tag;
         case "woodburner" -> CRTags.AllItemTags.WOODBURNER_STACK.tag;
         default -> throw new IllegalArgumentException();
      };
   }

   public record Context(String prefix, String description, String modelSuffix) {
   }

   private enum Material {
      BRASS(false),
      COPPER(false),
      STEEL(false),
      IRON(true);

      public final boolean capOnly;

      Material(boolean capOnly) {
         this.capOnly = capOnly;
      }

      public String id() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String lang() {
         return TextUtils.titleCaseConversion(this.name());
      }
   }
}

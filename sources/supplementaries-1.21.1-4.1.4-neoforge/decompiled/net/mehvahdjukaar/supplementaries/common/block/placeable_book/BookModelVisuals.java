package net.mehvahdjukaar.supplementaries.common.block.placeable_book;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.util.math.ColorUtils;
import net.mehvahdjukaar.moonlight.api.util.math.colors.HSLColor;
import net.mehvahdjukaar.moonlight.api.util.math.colors.HSVColor;
import net.mehvahdjukaar.moonlight.api.util.math.colors.RGBColor;
import net.mehvahdjukaar.supplementaries.client.renderers.color.ColorHelper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;

public record BookModelVisuals(ModelResourceLocation model, HSVColor color, float hueShift, boolean hasGlint) {
   public static final Codec<Either<Integer, DyeColor>> COLOR_CODEC = Codec.either(ColorUtils.CODEC, DyeColor.CODEC);
   public static final Codec<BookModelVisuals> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            ResourceLocation.CODEC.xmap(RenderUtil::getStandaloneModelLocation, ModelResourceLocation::id).fieldOf("model").forGetter(BookModelVisuals::model),
            COLOR_CODEC.optionalFieldOf("color", Either.left(-1)).forGetter(b -> Either.left(b.color.asRGB().toInt())),
            Codec.FLOAT.optionalFieldOf("neighbor_hue_shift", 1.0F).forGetter(b -> b.hueShift),
            Codec.BOOL.optionalFieldOf("has_glint", false).forGetter(BookModelVisuals::hasGlint)
         )
         .apply(
            instance,
            (modelResourceLocation, color, aFloat, aBoolean) -> (BookModelVisuals)color.map(
               integer -> new BookModelVisuals(modelResourceLocation, integer, aFloat, aBoolean),
               dyeColor -> new BookModelVisuals(modelResourceLocation, dyeColor, aFloat, aBoolean)
            )
         )
   );

   public BookModelVisuals(ModelResourceLocation res, int color, float hueShift, boolean hasGlint) {
      this(res, new RGBColor(color).asHSV(), hueShift, hasGlint);
   }

   public BookModelVisuals(ModelResourceLocation res, DyeColor color, float hueShift, boolean hasGlint) {
      this(res, color.getTextureDiffuseColor(), hueShift, hasGlint);
   }

   private static float getAllowedHueShift(HSVColor color) {
      float v = color.value();
      float minAngle = 0.19444445F;
      float addAngle = 0.18055555F;
      return minAngle + addAngle * (1.0F - v);
   }

   private static float getLegacyAllowedHueShift(HSLColor color) {
      float l = color.lightness();
      float s = ColorHelper.normalizeHSLSaturation(color.saturation(), l);
      float minAngle = 0.25F;
      float addAngle = 0.18055555F;
      float distLightSq = 2.0F;
      float distDarkSq = s * s + l * l;
      float distSq = Math.min(1.0F, Math.min(distDarkSq, distLightSq));
      return minAngle + (1.0F - distSq) * addAngle;
   }

   public boolean looksGoodNextTo(BookModelVisuals other) {
      float diff = Math.abs(Mth.degreesDifference(this.color.hue() * 360.0F, other.color.hue() * 360.0F) / 360.0F);
      return diff < (other.hueShift + this.hueShift) / 2.0F;
   }

   public record VariantModelList(DataComponentMap itemComponents, List<BookModelVisuals> models) {
      private static final Codec<BookModelVisuals.VariantModelList> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                  DataComponentMap.CODEC
                     .optionalFieldOf("item_components", DataComponentMap.EMPTY)
                     .forGetter(BookModelVisuals.VariantModelList::itemComponents),
                  BookModelVisuals.CODEC.listOf().fieldOf("models").forGetter(BookModelVisuals.VariantModelList::models)
               )
               .apply(instance, BookModelVisuals.VariantModelList::new)
         )
         .validate(v -> v.models.isEmpty() ? DataResult.error(() -> "VariantModelList must have at least one model") : DataResult.success(v));
      public static final Codec<List<BookModelVisuals.VariantModelList>> LIST_CODEC = CODEC.listOf().fieldOf("variants").codec();

      public boolean matchesComponents(DataComponentMap other) {
         for (TypedDataComponent<?> entry : this.itemComponents) {
            DataComponentType<?> type = entry.type();
            Object otherValue = other.get(type);
            Object myValue = entry.value();
            if (!Objects.equals(myValue, otherValue)) {
               return false;
            }
         }

         return true;
      }
   }
}

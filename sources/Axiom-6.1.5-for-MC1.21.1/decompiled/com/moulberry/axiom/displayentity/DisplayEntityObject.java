package com.moulberry.axiom.displayentity;

import com.moulberry.axiom.utils.ItemStackDataHelper;
import com.moulberry.axiom.utils.SerializationUtils;
import net.minecraft.class_1799;
import net.minecraft.class_2487;
import net.minecraft.class_2509;
import net.minecraft.class_2512;
import net.minecraft.class_2520;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_4590;
import net.minecraft.class_5455;
import net.minecraft.class_8104;
import net.minecraft.class_811;
import net.minecraft.class_2561.class_2562;
import net.minecraft.class_8113.class_8114;
import net.minecraft.class_8113.class_8123.class_8124;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public interface DisplayEntityObject {
   String entityType();

   class_2487 getNbt(boolean var1);

   DisplayEntityObject.GenericDisplayEntityData genericDisplayEntityData();

   Matrix4f defaultTransform();

   record DisplayEntityBlockObject(class_2680 blockState, DisplayEntityObject.GenericDisplayEntityData genericDisplayEntityData) implements DisplayEntityObject {
      @Override
      public String entityType() {
         return "block_display";
      }

      @Override
      public class_2487 getNbt(boolean entityHasBrightness) {
         class_2487 compoundTag = new class_2487();
         compoundTag.method_10566("block_state", class_2512.method_10686(this.blockState));
         this.genericDisplayEntityData.write(compoundTag, entityHasBrightness);
         return compoundTag;
      }

      @Override
      public Matrix4f defaultTransform() {
         return new Matrix4f().translate(-0.5F, -0.5F, -0.5F);
      }
   }

   record DisplayEntityItemObject(
      class_1799 itemStack,
      class_811 itemDisplayContext,
      DisplayEntityObject.GenericDisplayEntityData genericDisplayEntityData,
      @Nullable class_4590 transformation,
      @Nullable class_8104 brightness
   ) implements DisplayEntityObject {
      @Override
      public String entityType() {
         return "item_display";
      }

      @Override
      public class_2487 getNbt(boolean entityHasBrightness) {
         class_2487 compoundTag = new class_2487();
         class_2520 item = ItemStackDataHelper.save(this.itemStack, class_310.method_1551().field_1724.method_56673());
         compoundTag.method_10566("item", item);
         if (item instanceof class_2487 itemTagCompound) {
            itemTagCompound.method_10556("axiom:modify", true);
         }

         compoundTag.method_10582("item_display", this.itemDisplayContext.method_15434());
         this.genericDisplayEntityData.write(compoundTag, entityHasBrightness);
         if (this.transformation != null) {
            class_4590.field_42533
               .encodeStart(class_2509.field_11560, this.transformation)
               .result()
               .ifPresent(tag -> compoundTag.method_10566("transformation", tag));
         }

         if (this.brightness != null) {
            class_8104.field_42263
               .encodeStart(class_2509.field_11560, new class_8104(this.brightness.comp_1240(), this.brightness.comp_1241()))
               .result()
               .ifPresent(tag -> compoundTag.method_10566("brightness", tag));
         }

         return compoundTag;
      }

      @Override
      public Matrix4f defaultTransform() {
         return new Matrix4f();
      }
   }

   record DisplayEntityTextObject(
      String text,
      boolean defaultBackground,
      int background,
      int lineWidth,
      class_8124 alignment,
      boolean seeThrough,
      boolean shadow,
      byte textOpacity,
      DisplayEntityObject.GenericDisplayEntityData genericDisplayEntityData,
      Matrix4f defaultTransform
   ) implements DisplayEntityObject {
      @Override
      public String entityType() {
         return "text_display";
      }

      public class_2561 textComponent() {
         class_5455 registryAccess = class_310.method_1551().field_1724.method_56673();
         return SerializationUtils.jsonToComponent(this.text, registryAccess);
      }

      @Override
      public class_2487 getNbt(boolean entityHasBrightness) {
         class_2487 compoundTag = new class_2487();

         try {
            class_2562.method_10877(this.text, class_310.method_1551().field_1724.method_56673());
            compoundTag.method_10582("text", this.text);
         } catch (Exception e) {
            compoundTag.method_10582("text", "{\"text\": \"" + this.text.replace("\"", "\\\"") + "\"}");
         }

         compoundTag.method_10569("line_width", this.lineWidth);
         compoundTag.method_10569("background", this.background);
         compoundTag.method_10567("text_opacity", this.textOpacity);
         compoundTag.method_10556("shadow", this.shadow);
         compoundTag.method_10556("see_through", this.seeThrough);
         compoundTag.method_10556("default_background", this.defaultBackground);
         class_8124.field_42453.encodeStart(class_2509.field_11560, this.alignment).result().ifPresent(tag -> compoundTag.method_10566("alignment", tag));
         this.genericDisplayEntityData.write(compoundTag, entityHasBrightness);
         return compoundTag;
      }
   }

   record GenericDisplayEntityData(
      float width,
      float height,
      int interpolationDuration,
      int teleportDuration,
      int glowColorOverride,
      class_8114 billboardConstraints,
      boolean overrideBrightness,
      int overrideBrightnessBlock,
      int overrideBrightnessSky,
      float shadowRadius,
      float shadowStrength,
      float viewRange
   ) {
      public void write(class_2487 compoundTag, boolean entityHasBrightness) {
         class_8114.field_42410
            .encodeStart(class_2509.field_11560, this.billboardConstraints)
            .result()
            .ifPresent(tag -> compoundTag.method_10566("billboard", tag));
         compoundTag.method_10569("interpolation_duration", this.interpolationDuration);
         compoundTag.method_10569("teleport_duration", this.teleportDuration);
         compoundTag.method_10548("view_range", this.viewRange);
         compoundTag.method_10548("shadow_radius", this.shadowRadius);
         compoundTag.method_10548("shadow_strength", this.shadowStrength);
         compoundTag.method_10548("width", this.width);
         compoundTag.method_10548("height", this.height);
         compoundTag.method_10569("glow_color_override", this.glowColorOverride);
         if (this.overrideBrightness) {
            class_8104.field_42263
               .encodeStart(class_2509.field_11560, new class_8104(this.overrideBrightnessBlock, this.overrideBrightnessSky))
               .result()
               .ifPresent(tag -> compoundTag.method_10566("brightness", tag));
         } else if (entityHasBrightness) {
            compoundTag.method_10566("brightness", new class_2487());
         }
      }
   }
}

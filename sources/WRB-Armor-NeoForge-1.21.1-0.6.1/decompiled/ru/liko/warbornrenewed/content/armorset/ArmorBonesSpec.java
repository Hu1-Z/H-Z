package ru.liko.warbornrenewed.content.armorset;

import java.lang.reflect.Field;
import javax.annotation.Nullable;
import net.minecraft.world.item.ArmorItem.Type;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class ArmorBonesSpec {
   private final String head;
   private final String body;
   private final String rightArm;
   private final String leftArm;
   private final String rightLeg;
   private final String leftLeg;
   private final String rightBoot;
   private final String leftBoot;

   private ArmorBonesSpec(ArmorBonesSpec.Builder builder) {
      this.head = builder.head;
      this.body = builder.body;
      this.rightArm = builder.rightArm;
      this.leftArm = builder.leftArm;
      this.rightLeg = builder.rightLeg;
      this.leftLeg = builder.leftLeg;
      this.rightBoot = builder.rightBoot;
      this.leftBoot = builder.leftBoot;
   }

   public static ArmorBonesSpec.Builder builder() {
      return new ArmorBonesSpec.Builder();
   }

   public static ArmorBonesSpec defaults(Type type) {
      return switch (type) {
         case HELMET -> builder().head("armorHead").build();
         case CHESTPLATE -> builder().body("armorBody").rightArm("armorRightArm").leftArm("armorLeftArm").build();
         case LEGGINGS -> builder().body("armorBody").rightLeg("armorRightLeg").leftLeg("armorLeftLeg").build();
         case BOOTS -> builder().rightBoot("armorRightBoot").leftBoot("armorLeftBoot").build();
         default -> builder().build();
      };
   }

   public void apply(GeoArmorRenderer<?> renderer) {
      try {
         setField(renderer, "head", create(this.head));
         setField(renderer, "body", create(this.body));
         setField(renderer, "rightArm", create(this.rightArm));
         setField(renderer, "leftArm", create(this.leftArm));
         setField(renderer, "rightLeg", create(this.rightLeg));
         setField(renderer, "leftLeg", create(this.leftLeg));
         setField(renderer, "rightBoot", create(this.rightBoot));
         setField(renderer, "leftBoot", create(this.leftBoot));
      } catch (Exception e) {
         throw new RuntimeException("Failed to apply armor bones to renderer", e);
      }
   }

   private static void setField(GeoArmorRenderer<?> renderer, String fieldName, GeoBone bone) throws Exception {
      Field field = GeoArmorRenderer.class.getDeclaredField(fieldName);
      field.setAccessible(true);
      field.set(renderer, bone);
   }

   private static GeoBone create(@Nullable String boneName) {
      return boneName != null && !boneName.isBlank() ? new GeoBone(null, boneName, false, 0.0, false, false) : null;
   }

   public static final class Builder {
      private String head;
      private String body;
      private String rightArm;
      private String leftArm;
      private String rightLeg;
      private String leftLeg;
      private String rightBoot;
      private String leftBoot;

      private Builder() {
      }

      public ArmorBonesSpec.Builder head(@Nullable String head) {
         this.head = head;
         return this;
      }

      public ArmorBonesSpec.Builder body(@Nullable String body) {
         this.body = body;
         return this;
      }

      public ArmorBonesSpec.Builder rightArm(@Nullable String rightArm) {
         this.rightArm = rightArm;
         return this;
      }

      public ArmorBonesSpec.Builder leftArm(@Nullable String leftArm) {
         this.leftArm = leftArm;
         return this;
      }

      public ArmorBonesSpec.Builder rightLeg(@Nullable String rightLeg) {
         this.rightLeg = rightLeg;
         return this;
      }

      public ArmorBonesSpec.Builder leftLeg(@Nullable String leftLeg) {
         this.leftLeg = leftLeg;
         return this;
      }

      public ArmorBonesSpec.Builder rightBoot(@Nullable String rightBoot) {
         this.rightBoot = rightBoot;
         return this;
      }

      public ArmorBonesSpec.Builder leftBoot(@Nullable String leftBoot) {
         this.leftBoot = leftBoot;
         return this;
      }

      public ArmorBonesSpec build() {
         return new ArmorBonesSpec(this);
      }
   }
}

package com.moulberry.axiom.displayentity;

import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.mixin.DisplayAccessor;
import com.moulberry.axiom.packets.AxiomServerboundDeleteEntity;
import com.moulberry.axiom.packets.AxiomServerboundManipulateEntity;
import com.moulberry.axiom.packets.AxiomServerboundSpawnEntity;
import com.moulberry.axiom.utils.EntityDataUtils;
import com.moulberry.axiom.utils.NbtHelper;
import com.moulberry.axiom.utils.SerializationUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_2481;
import net.minecraft.class_2487;
import net.minecraft.class_2489;
import net.minecraft.class_2494;
import net.minecraft.class_2497;
import net.minecraft.class_2499;
import net.minecraft.class_2509;
import net.minecraft.class_2520;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2945;
import net.minecraft.class_4590;
import net.minecraft.class_5625;
import net.minecraft.class_746;
import net.minecraft.class_8104;
import net.minecraft.class_811;
import net.minecraft.class_8113;
import net.minecraft.class_8113.class_8114;
import net.minecraft.class_8113.class_8115;
import net.minecraft.class_8113.class_8122;
import net.minecraft.class_8113.class_8123;
import net.minecraft.class_8113.class_8123.class_8124;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class DisplayEntityHelper {
   private static final class_2520 DEFAULT_TRANSFORMATION = (class_2520)class_4590.field_42533
      .encodeStart(class_2509.field_11560, class_4590.method_22931())
      .result()
      .get();
   private static final class_2520 DEFAULT_BILLBOARD = (class_2520)class_8114.field_42410
      .encodeStart(class_2509.field_11560, class_8114.field_42406)
      .result()
      .get();
   private static final class_2520 DEFAULT_ITEM_DISPLAY = (class_2520)class_811.field_42468
      .encodeStart(class_2509.field_11560, class_811.field_4315)
      .result()
      .get();
   private static final List<String> VALID_PASSENGER_IDS = List.of(
      class_1299.method_5890(class_1299.field_42456).toString(),
      class_1299.method_5890(class_1299.field_42460).toString(),
      class_1299.method_5890(class_1299.field_42457).toString()
   );

   public static void spawnAtPlayer(DisplayEntityObject object, class_746 player) {
      spawnAt(object, player.method_19538().method_1031(0.0, 0.5, 0.0));
   }

   public static void spawnAt(DisplayEntityObject object, class_243 position) {
      class_2487 tag = object.getNbt(false);
      tag.method_10582("id", object.entityType());
      Matrix4f defaultTransform = object.defaultTransform();
      if (!defaultTransform.equals(new Matrix4f())) {
         class_4590 transformation = VersionUtils.helperTransformationNew(defaultTransform);
         transformation.method_22937();
         class_4590.field_42533.encodeStart(class_2509.field_11560, transformation).result().ifPresent(t -> tag.method_10566("transformation", t));
      }

      new AxiomServerboundSpawnEntity(List.of(new AxiomServerboundSpawnEntity.SpawnEntry(UUID.randomUUID(), position, 0.0F, 0.0F, null, tag))).send();
   }

   public static void applyTransformation(class_8113 display, Matrix4f matrix4f) {
      class_2487 compoundTag = new class_2487();
      class_4590 transformation = VersionUtils.helperTransformationNew(matrix4f);
      transformation.method_22937();
      class_4590.field_42533.encodeStart(class_2509.field_11560, transformation).result().ifPresent(tag -> compoundTag.method_10566("transformation", tag));
      new AxiomServerboundManipulateEntity(List.of(new AxiomServerboundManipulateEntity.ManipulateEntry(display.method_5667(), null, compoundTag))).send();
   }

   public static void applyBrightness(class_8113 display, @NotNull class_8104 brightness) {
      class_2487 compoundTag = new class_2487();
      class_8104.field_42263.encodeStart(class_2509.field_11560, brightness).result().ifPresent(tag -> compoundTag.method_10566("brightness", tag));
      new AxiomServerboundManipulateEntity(List.of(new AxiomServerboundManipulateEntity.ManipulateEntry(display.method_5667(), null, compoundTag))).send();
   }

   public static void spawnAtWithTransformation(DisplayEntityObject object, class_243 position, Matrix4f matrix4f) {
      class_2487 compoundTag = object.getNbt(false);
      compoundTag.method_10582("id", object.entityType());
      class_4590 transformation = VersionUtils.helperTransformationNew(matrix4f);
      transformation.method_22937();
      class_4590.field_42533.encodeStart(class_2509.field_11560, transformation).result().ifPresent(tag -> compoundTag.method_10566("transformation", tag));
      new AxiomServerboundSpawnEntity(List.of(new AxiomServerboundSpawnEntity.SpawnEntry(UUID.randomUUID(), position, 0.0F, 0.0F, null, compoundTag))).send();
   }

   public static void killRecursive(class_8113 display) {
      if (!display.method_31481()) {
         List<UUID> toKill = new ArrayList<>();
         addUuidOfSelfAndChildren(display, toKill);
         new AxiomServerboundDeleteEntity(toKill).send();
      }
   }

   private static void addUuidOfSelfAndChildren(class_8113 display, List<UUID> uuids) {
      if (!display.method_31481()) {
         uuids.add(display.method_5667());

         for (class_1297 passenger : display.method_5685()) {
            if (passenger instanceof class_8113 displayPassenger) {
               addUuidOfSelfAndChildren(displayPassenger, uuids);
            }
         }
      }
   }

   public static void applyDataTo(class_8113 display, DisplayEntityObject object) {
      if (!display.method_31481()) {
         new AxiomServerboundManipulateEntity(
               List.of(
                  new AxiomServerboundManipulateEntity.ManipulateEntry(
                     display.method_5667(), null, object.getNbt((Integer)display.method_5841().method_12789(class_8113.field_42369) != -1)
                  )
               )
            )
            .send();
      }
   }

   public static void applyDataToWithTransformation(class_8113 display, DisplayEntityObject object, Matrix4f matrix4f) {
      if (!display.method_31481()) {
         class_2487 compoundTag = object.getNbt((Integer)display.method_5841().method_12789(class_8113.field_42369) != -1);
         class_4590 transformation = VersionUtils.helperTransformationNew(matrix4f);
         transformation.method_22937();
         class_4590.field_42533.encodeStart(class_2509.field_11560, transformation).result().ifPresent(tag -> compoundTag.method_10566("transformation", tag));
         new AxiomServerboundManipulateEntity(List.of(new AxiomServerboundManipulateEntity.ManipulateEntry(display.method_5667(), null, compoundTag))).send();
      }
   }

   @Nullable
   public static class_2487 getDisplayEntityTagWithId(class_8113 display) {
      class_2487 tag = EntityDataUtils.saveAsPassenger(display);
      if (tag == null) {
         return null;
      }

      processDisplayEntityTag(tag);
      return tag;
   }

   public static String getSummonCommandForEntity(class_1297 entity) {
      class_2487 tag = EntityDataUtils.saveWithoutId(entity);
      processDisplayEntityTag(tag);
      String nbt = new class_5625("", 0, new ArrayList()).method_32283(tag);
      return "/summon " + class_1299.method_5890(entity.method_5864()) + " ~ ~ ~ " + nbt;
   }

   public static String getInterpolateCommandForDisplay(class_8113 display) {
      class_2487 tag = EntityDataUtils.saveWithoutId(display);
      class_2487 transformation = tag.method_10562("transformation");
      class_2487 interpolateTag = new class_2487();
      interpolateTag.method_10566("start_interpolation", class_2497.method_23247(-1));
      interpolateTag.method_10566("transformation", transformation);
      String nbt = new class_5625("", 0, new ArrayList()).method_32283(interpolateTag);
      return "/data merge entity " + display.method_5845() + " " + nbt;
   }

   private static void processDisplayEntityTag(class_2487 tag) {
      tag.method_10551("Pos");
      tag.method_10551("UUID");
      removeIfMatches(tag, "Motion", newDoubleList(0.0, 0.0, 0.0));
      removeIfMatches(tag, "Rotation", newFloatList(0.0F, 0.0F));
      removeIfMatches(tag, "Invulnerable", class_2481.method_23234(false));
      tag.method_10551("fall_distance");
      tag.method_10551("Fire");
      tag.method_10551("Air");
      tag.method_10551("OnGround");
      tag.method_10551("PortalCooldown");
      removeIfMatches(tag, "transformation", DEFAULT_TRANSFORMATION);
      removeIfMatches(tag, "billboard", DEFAULT_BILLBOARD);
      removeIfMatches(tag, "interpolation_duration", class_2497.method_23247(0));
      removeIfMatches(tag, "teleport_duration", class_2497.method_23247(0));
      removeIfMatches(tag, "view_range", class_2494.method_23244(1.0F));
      removeIfMatches(tag, "shadow_radius", class_2494.method_23244(0.0F));
      removeIfMatches(tag, "shadow_strength", class_2494.method_23244(1.0F));
      removeIfMatches(tag, "width", class_2494.method_23244(0.0F));
      removeIfMatches(tag, "height", class_2494.method_23244(0.0F));
      removeIfMatches(tag, "glow_color_override", class_2497.method_23247(-1));
      removeIfMatches(tag, "item_display", DEFAULT_ITEM_DISPLAY);
      class_2499 passengers = NbtHelper.getList(tag, "Passengers", 10);
      Iterator<class_2520> iterator = passengers.iterator();

      while (iterator.hasNext()) {
         class_2487 passenger = (class_2487)iterator.next();
         String id = VersionUtilsNbt.helperCompoundTagGetStringOr(passenger, "id", "");
         if (!id.isEmpty() && VALID_PASSENGER_IDS.contains(id)) {
            processDisplayEntityTag(passenger);
         } else {
            iterator.remove();
         }
      }
   }

   private static void removeIfMatches(class_2487 tag, String key, class_2520 value) {
      class_2520 existing = tag.method_10580(key);
      if (existing != null) {
         if (existing.equals(value)) {
            tag.method_10551(key);
         }
      }
   }

   private static class_2499 newDoubleList(double... ds) {
      class_2499 listTag = new class_2499();

      for (double d : ds) {
         listTag.add(class_2489.method_23241(d));
      }

      return listTag;
   }

   private static class_2499 newFloatList(float... fs) {
      class_2499 listTag = new class_2499();

      for (float f : fs) {
         listTag.add(class_2494.method_23244(f));
      }

      return listTag;
   }

   public static DisplayEntityObject getObjectFromEntity(class_8113 display) {
      class_2945 data = display.method_5841();
      int brightnessData = (Integer)data.method_12789(class_8113.field_42369);
      class_8104 brightness = brightnessData != -1 ? class_8104.method_48764(brightnessData) : null;
      DisplayEntityObject.GenericDisplayEntityData genericDisplayEntityData = new DisplayEntityObject.GenericDisplayEntityData(
         (Float)data.method_12789(class_8113.field_42373),
         (Float)data.method_12789(class_8113.field_42374),
         (Integer)data.method_12789(DisplayAccessor.getDataTransformationInterpolationDurationId()),
         (Integer)data.method_12789(DisplayAccessor.getDataPosRotInterpolationId()),
         (Integer)data.method_12789(class_8113.field_42375),
         (class_8114)class_8114.field_42411.apply((Byte)data.method_12789(class_8113.field_42368)),
         brightness != null,
         brightness == null ? 0 : brightness.comp_1240(),
         brightness == null ? 0 : brightness.comp_1241(),
         (Float)data.method_12789(class_8113.field_42371),
         (Float)data.method_12789(class_8113.field_42372),
         (Float)data.method_12789(class_8113.field_42370)
      );
      if (display instanceof class_8122) {
         return new DisplayEntityObject.DisplayEntityItemObject(
            (class_1799)data.method_12789(class_8122.field_42423),
            (class_811)class_811.field_42469.apply((Byte)data.method_12789(class_8122.field_42424)),
            genericDisplayEntityData,
            null,
            null
         );
      }

      if (display instanceof class_8115) {
         return new DisplayEntityObject.DisplayEntityBlockObject((class_2680)data.method_12789(class_8115.field_42416), genericDisplayEntityData);
      }

      if (display instanceof class_8123) {
         byte flags = (Byte)data.method_12789(class_8123.field_42439);
         boolean shadow = (flags & 1) != 0;
         boolean seeThrough = (flags & 2) != 0;
         boolean useDefaultBackground = (flags & 4) != 0;
         class_8124 align = class_8123.method_48902(flags);
         class_2561 component = (class_2561)data.method_12789(class_8123.field_42435);
         String collapsed = component.method_54160();
         String json;
         if (collapsed != null) {
            json = collapsed;
         } else {
            json = SerializationUtils.componentToJson((class_2561)data.method_12789(class_8123.field_42435), display.method_56673());
         }

         Matrix4f defaultTransform = new Matrix4f();
         return new DisplayEntityObject.DisplayEntityTextObject(
            json,
            useDefaultBackground,
            (Integer)data.method_12789(class_8123.field_42437),
            (Integer)data.method_12789(class_8123.field_42436),
            align,
            seeThrough,
            shadow,
            (Byte)data.method_12789(class_8123.field_42438),
            genericDisplayEntityData,
            defaultTransform
         );
      } else {
         throw new FaultyImplementationError();
      }
   }
}

package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.pack.AccessoryDefinition;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class HelmetBeams {
   private static final int FRESH = 3;
   private static final float GUESS_SIDE = 0.14F;
   private static final float GUESS_UP = 0.3F;
   private static final float GUESS_AHEAD = 0.2F;
   private static final Map<Integer, HelmetBeams.Seen> SEEN = new HashMap<>();
   private static final Map<String, Vector3f[]> LOCAL = new HashMap<>();
   private static boolean enabled;
   private static boolean inLevel;
   private static BooleanSupplier shadowPass = () -> false;
   private static int frame;

   private HelmetBeams() {
   }

   public static void enable(BooleanSupplier shadows) {
      enabled = true;
      shadowPass = shadows;
   }

   public static void level(boolean drawing) {
      inLevel = drawing;
   }

   public static void nextFrame() {
      frame++;
      if (frame % 200 == 0) {
         SEEN.values().removeIf(seen -> frame - seen.frame > 3);
      }
   }

   @Nullable
   public static HelmetBeams.Lit lit(Player player) {
      return lit(player.getItemBySlot(EquipmentSlot.HEAD));
   }

   @Nullable
   public static HelmetBeams.Lit lit(ItemStack helmet) {
      if (!helmet.isEmpty() && HelmetAccessories.lightOn(helmet)) {
         ArmorDefinition.AccessorySlot slot = HelmetAccessories.lampSlot(helmet);
         AccessoryDefinition fitted = slot == null ? null : HelmetAccessories.fitted(helmet, slot);
         if (fitted == null) {
            return null;
         }

         float tilt = HelmetAccessories.tilt(helmet, slot.id());
         return new HelmetBeams.Lit(slot.id(), fitted, tilt, BuiltInRegistries.ITEM.getKey(helmet.getItem()) + "|" + fitted.registryName() + "|" + tilt);
      } else {
         return null;
      }
   }

   @Nullable
   public static Consumer<Matrix4f> capture(@Nullable LivingEntity entity, ItemStack helmet, String slot, AccessoryDefinition fitted) {
      AccessoryDefinition.Lamp lamp = fitted.lamp();
      if (enabled && inLevel && lamp != null && entity instanceof Player player && !shadowPass.getAsBoolean()) {
         HelmetBeams.Lit lit = lit(helmet);
         return lit != null && lit.slot().equals(slot) ? bone -> seen(player, lamp, lit.key(), bone) : null;
      } else {
         return null;
      }
   }

   private static void seen(Player player, AccessoryDefinition.Lamp lamp, String key, Matrix4f bone) {
      Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(bone);
      Vector3f at = view.transformPosition(-lamp.at()[0] / 16.0F, lamp.at()[1] / 16.0F, lamp.at()[2] / 16.0F, new Vector3f());
      Vector3f dir = view.transformDirection(-lamp.dir()[0], lamp.dir()[1], lamp.dir()[2], new Vector3f());
      Minecraft minecraft = Minecraft.getInstance();
      Camera camera = minecraft.gameRenderer.getMainCamera();
      Matrix4f back = toWorld(camera);
      back.transformPosition(at);
      back.transformDirection(dir).normalize();
      Vec3 world = camera.getPosition().add(at.x, at.y, at.z);
      SEEN.put(player.getId(), new HelmetBeams.Seen(world, new Vector3f(dir), frame));
      float pt = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
      Quaternionf undo = head(Mth.rotLerp(pt, player.yHeadRotO, player.yHeadRot), player.getViewXRot(pt)).conjugate();
      Vec3 eye = player.getEyePosition(pt);
      Vector3f offset = undo.transform(new Vector3f((float)(world.x - eye.x), (float)(world.y - eye.y), (float)(world.z - eye.z)));
      LOCAL.put(key, new Vector3f[]{offset, undo.transform(new Vector3f(dir))});
   }

   public static void aim(Player p, HelmetBeams.Lit lit, boolean firstPerson, Camera camera, Vec3 eye, float pt, Vector3f at, Vector3f dir) {
      HelmetBeams.Seen seen = firstPerson ? null : SEEN.get(p.getId());
      if (seen != null && frame - seen.frame <= 3) {
         at.set((float)(seen.at.x - eye.x), (float)(seen.at.y - eye.y), (float)(seen.at.z - eye.z));
         dir.set(seen.dir);
      } else {
         Quaternionf head = firstPerson ? head(camera.getYRot(), camera.getXRot()) : head(Mth.rotLerp(pt, p.yHeadRotO, p.yHeadRot), p.getViewXRot(pt));
         Vec3 from = firstPerson ? camera.getPosition() : p.getEyePosition(pt);
         Vector3f[] local = LOCAL.get(lit.key());
         float tilt = lit.tilt() * (float) (Math.PI / 180.0);
         Vector3f offset = local != null ? new Vector3f(local[0]) : new Vector3f(0.14F, 0.3F, 0.2F);
         Vector3f way = local != null ? new Vector3f(local[1]) : new Vector3f(0.0F, Mth.sin(tilt), Mth.cos(tilt));
         head.transform(offset);
         head.transform(way);
         at.set((float)(from.x - eye.x), (float)(from.y - eye.y), (float)(from.z - eye.z)).add(offset);
         dir.set(way).normalize();
      }
   }

   private static Quaternionf head(float yaw, float pitch) {
      return new Quaternionf().rotationYXZ(-yaw * (float) (Math.PI / 180.0), pitch * (float) (Math.PI / 180.0), 0.0F);
   }

   private static Matrix4f toWorld(Camera camera) {
      return new Matrix4f().rotation(camera.rotation());
   }

   public static String describe(Player p) {
      HelmetBeams.Seen seen = SEEN.get(p.getId());
      StringBuilder out = new StringBuilder(seen == null ? "not seen" : "seen at " + seen.at.subtract(p.getEyePosition(1.0F)) + " dir " + seen.dir);
      LOCAL.forEach((key, local) -> out.append(" | ").append(key).append(" offset ").append(local[0]).append(" dir ").append(local[1]));
      return out.toString();
   }

   public record Lit(String slot, AccessoryDefinition fitted, float tilt, String key) {
   }

   private record Seen(Vec3 at, Vector3f dir, int frame) {
   }
}

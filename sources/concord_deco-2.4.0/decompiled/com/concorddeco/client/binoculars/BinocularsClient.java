package com.concorddeco.client.binoculars;

import com.concorddeco.client.sight.SightView;
import com.concorddeco.item.BinocularsItem;
import com.concorddeco.platform.ClientTime;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class BinocularsClient {
   private static final float[] ZOOMS = new float[]{2.0F, 4.0F, 6.0F, 8.0F, 12.0F, 16.0F};
   private static final float[] MOUNTED_ZOOMS = new float[]{2.0F, 4.0F, 6.0F, 8.0F, 12.0F, 16.0F, 20.0F};
   private static final float LIFT_STEP = 0.16666667F;
   private static final float LOWER_STEP = 0.25F;
   private static final float VIEW_START = 0.55F;
   private static final double MAX_RANGE = 512.0;
   private static float lift;
   private static float prevLift;
   private static int zoomIndex = 3;
   private static float zoom = ZOOMS[zoomIndex];
   private static float prevZoom = zoom;
   private static double range = -1.0;
   @Nullable
   private static Component target;
   private static double lastFov = 70.0;

   private BinocularsClient() {
   }

   public static float lift(float partialTick) {
      return Mth.lerp(partialTick, prevLift, lift);
   }

   public static float view(float partialTick) {
      if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
         return 0.0F;
      }

      float t = Mth.clamp((lift(partialTick) - 0.55F) / 0.45F, 0.0F, 1.0F);
      return Math.max(t * t * (3.0F - 2.0F * t), SightView.binocularView(partialTick));
   }

   static boolean mounted() {
      return SightView.binocularView(1.0F) > 0.0F;
   }

   public static float zoom(float partialTick) {
      return Mth.lerp(partialTick, prevZoom, zoom);
   }

   static float[] zooms() {
      return mounted() ? MOUNTED_ZOOMS : ZOOMS;
   }

   static int zoomIndex() {
      return Math.min(zoomIndex, zooms().length - 1);
   }

   public static double fovFactor(float partialTick) {
      return 1.0 / (1.0 + (zoom(partialTick) - 1.0) * view(partialTick));
   }

   static double range() {
      return range;
   }

   @Nullable
   static Component target() {
      return target;
   }

   static double lastFov() {
      return lastFov;
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      LocalPlayer player = Minecraft.getInstance().player;
      boolean using = player != null && BinocularsItem.isLookingThrough(player);
      prevLift = lift;
      lift = using ? Math.min(1.0F, lift + 0.16666667F) : Math.max(0.0F, lift - 0.25F);
      prevZoom = zoom;
      float wanted = zooms()[zoomIndex()];
      zoom = zoom + (wanted - zoom) * 0.35F;
      if (Math.abs(wanted - zoom) < 0.01F) {
         zoom = wanted;
      }

      if (player != null && view(1.0F) > 0.0F) {
         measure(player);
      } else {
         range = -1.0;
         target = null;
      }
   }

   private static void measure(LocalPlayer player) {
      Vec3 eye = SightView.eyePosition(player.getEyePosition(), 1.0F);
      Vec3 look = player.getViewVector(1.0F);
      Vec3 end = eye.add(look.scale(512.0));
      BlockHitResult block = player.level().clip(new ClipContext(eye, end, Block.OUTLINE, Fluid.ANY, player));
      double distance = block.getType() == Type.MISS ? 512.0 : block.getLocation().distanceTo(eye);
      Vec3 reach = eye.add(look.scale(distance));
      AABB box = new AABB(eye, eye).expandTowards(look.scale(distance)).inflate(1.0);
      EntityHitResult entity = ProjectileUtil.getEntityHitResult(player, eye, reach, box, e -> !e.isSpectator() && e.isPickable(), distance * distance);
      if (entity != null) {
         range = entity.getLocation().distanceTo(eye);
         target = entity.getEntity().getDisplayName();
      } else {
         range = block.getType() == Type.MISS ? -1.0 : distance;
         target = null;
      }
   }

   @SubscribeEvent
   public static void onComputeFov(ComputeFov event) {
      if (event.usedConfiguredFov()) {
         float partialTick = (float)event.getPartialTick();
         if (view(partialTick) > 0.0F) {
            event.setFOV(event.getFOV() * fovFactor(partialTick));
         }

         lastFov = event.getFOV();
      }
   }

   @SubscribeEvent
   public static void onMouseScroll(MouseScrollingEvent event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.screen == null && !(view(1.0F) < 0.5F) && event.getScrollDeltaY() != 0.0) {
         int current = zoomIndex();
         int next = Mth.clamp(current + (event.getScrollDeltaY() > 0.0 ? 1 : -1), 0, zooms().length - 1);
         if (next != current) {
            zoomIndex = next;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.SPYGLASS_USE, 1.3F + 0.1F * next, 0.35F));
         }

         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onRenderHand(RenderHandEvent event) {
      if (lift(event.getPartialTick()) > 0.92F) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onRenderOverlay(Pre event) {
      if (VanillaGuiLayers.CROSSHAIR.equals(event.getName()) && view(ClientTime.partialTick(event)) > 0.1F) {
         event.setCanceled(true);
      }
   }
}

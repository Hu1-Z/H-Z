package com.concorddeco.client.sight;

import com.concorddeco.block.entity.Sight;
import com.concorddeco.item.BinocularsItem;
import com.concorddeco.platform.ClientTime;
import com.concorddeco.util.Gunnery;
import javax.annotation.Nullable;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class SightView {
   private static final double REACH = 3.0;
   private static final float FADE_IN = 0.25F;
   private static final float FADE_OUT = 0.34F;
   @Nullable
   private static BlockPos anchor;
   @Nullable
   private static Vec3 eye;
   private static boolean binocular;
   private static float magnification = 1.0F;
   @Nullable
   private static CameraType cameraBefore;
   private static boolean sneakHeld;
   private static boolean useHeld;
   private static float view;
   private static float prevView;
   private static double lastFov = 70.0;

   private SightView() {
   }

   public static void open(BlockPos pos) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && player.level().getBlockEntity(pos) instanceof Sight sight) {
         if (pos.equals(anchor)) {
            close();
         } else {
            anchor = pos;
            eye = sight.sightPosition();
            binocular = sight.binocular();
            magnification = sight.magnification();
            sneakHeld = true;
            useHeld = true;
            if (!minecraft.options.getCameraType().isFirstPerson()) {
               cameraBefore = minecraft.options.getCameraType();
               minecraft.options.setCameraType(CameraType.FIRST_PERSON);
            }

            float yaw = Gunnery.yawOfAzimuth(sight.openingAzimuth());
            player.setYRot(yaw);
            player.setXRot(Mth.clamp(sight.openingPitch(), -90.0F, 90.0F));
            player.yRotO = player.getYRot();
            player.xRotO = player.getXRot();
            player.setYHeadRot(yaw);
            player.yHeadRotO = yaw;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.SPYGLASS_USE, 0.9F, 0.8F));
         }
      }
   }

   public static void close() {
      if (anchor != null) {
         tellSight(true);
         anchor = null;
         Minecraft minecraft = Minecraft.getInstance();
         if (cameraBefore != null) {
            minecraft.options.setCameraType(cameraBefore);
            cameraBefore = null;
         }

         minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.SPYGLASS_STOP_USING, 0.9F, 0.8F));
      }
   }

   @Nullable
   public static Sight sight() {
      Minecraft minecraft = Minecraft.getInstance();
      if (anchor != null && minecraft.level != null) {
         return minecraft.level.getBlockEntity(anchor) instanceof Sight sight ? sight : null;
      } else {
         return null;
      }
   }

   public static boolean isLookingThrough(BlockPos pos) {
      return pos.equals(anchor) && view > 0.0F;
   }

   public static boolean isOpen() {
      return anchor != null;
   }

   public static boolean binocular() {
      return binocular;
   }

   public static float magnification() {
      return magnification;
   }

   public static Vec3 eyePosition(Vec3 eyes, float partialTick) {
      float amount = view(partialTick);
      return !(amount <= 0.0F) && eye != null ? eyes.lerp(eye, amount) : eyes;
   }

   public static float view(float partialTick) {
      return Mth.lerp(partialTick, prevView, view);
   }

   public static float binocularView(float partialTick) {
      return binocular ? view(partialTick) : 0.0F;
   }

   public static double fovFactor(float partialTick) {
      return binocular ? 1.0 : 1.0 / (1.0 + (magnification - 1.0) * view(partialTick));
   }

   public static double lastFov() {
      return lastFov;
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      prevView = view;
      if (anchor != null && !stillLooking()) {
         close();
      } else {
         tellSight(false);
      }

      view = anchor != null ? Math.min(1.0F, view + 0.25F) : Math.max(0.0F, view - 0.34F);
      if (view <= 0.0F && prevView <= 0.0F) {
         eye = null;
      }
   }

   private static void tellSight(boolean last) {
      LocalPlayer player = Minecraft.getInstance().player;
      Sight sight = sight();
      if (player != null && sight != null) {
         sight.lookedAlong((float)Gunnery.azimuthOfYaw(player.getYRot()), player.getXRot(), last);
      }
   }

   private static boolean stillLooking() {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      Sight sight = sight();
      if (player != null
         && sight != null
         && !BinocularsItem.isLookingThrough(player)
         && (minecraft.screen == null || minecraft.screen instanceof ChatScreen)
         && !(player.getEyePosition().distanceToSqr(sight.standPosition()) > 9.0)) {
         if (!minecraft.options.keyUse.isDown()) {
            useHeld = false;
         }

         boolean sneaking = minecraft.options.keyShift.isDown();
         if (!sneaking) {
            sneakHeld = false;
         }

         return sneakHeld || !sneaking;
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public static void onInteraction(InteractionKeyMappingTriggered event) {
      if (anchor != null && event.isUseItem()) {
         if (!useHeld) {
            close();
         }

         event.setSwingHand(false);
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onMovementInput(MovementInputUpdateEvent event) {
      if (anchor != null) {
         Input input = event.getInput();
         input.forwardImpulse = 0.0F;
         input.leftImpulse = 0.0F;
         input.up = false;
         input.down = false;
         input.left = false;
         input.right = false;
         input.jumping = false;
      }
   }

   @SubscribeEvent
   public static void onLoggingOut(LoggingOut event) {
      anchor = null;
      eye = null;
      cameraBefore = null;
      view = 0.0F;
      prevView = 0.0F;
   }

   @SubscribeEvent(priority = EventPriority.LOW)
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
   public static void onRenderHand(RenderHandEvent event) {
      if (view(event.getPartialTick()) > 0.3F) {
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

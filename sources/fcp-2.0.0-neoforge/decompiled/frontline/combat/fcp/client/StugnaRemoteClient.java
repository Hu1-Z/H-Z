package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import frontline.combat.fcp.client.overlay.IGuiOverlay;
import frontline.combat.fcp.entity.vehicle.Stugna.StugnaLauncherEntity;
import frontline.combat.fcp.network.FCPNetwork;
import frontline.combat.fcp.network.StugnaAimPacket;
import frontline.combat.fcp.network.StugnaRemoteActionPacket;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.Input;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.client.event.RenderHighlightEvent.Block;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class StugnaRemoteClient {
   public static final String OVERLAY_ID = "fcp_stugna_remote";
   public static final IGuiOverlay OVERLAY = StugnaRemoteClient::renderOverlay;
   private static final int MIN_ZOOM = 1;
   private static final int MAX_ZOOM = 6;
   private static final ResourceLocation TV_FRAME = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/tv_frame.png");
   private static final ResourceLocation RETICLE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/crosshair/third_camera.png");
   private static final ResourceLocation ZOOM_SCALE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/drone/drone_fov.png");
   private static final ResourceLocation ZOOM_MARKER = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/drone/drone_fov_move.png");
   private static final double MAX_RANGE = 500.0;
   private static final Set<ResourceLocation> HIDDEN_OVERLAYS = Set.of(
      VanillaGuiLayers.CROSSHAIR, VanillaGuiLayers.HOTBAR, VanillaGuiLayers.EXPERIENCE_BAR, VanillaGuiLayers.JUMP_METER, VanillaGuiLayers.SELECTED_ITEM_NAME
   );
   private static int launcherId = -1;
   private static int zoom = 1;
   private static double zoomLerp = 1.0;
   private static boolean sneakWasDown;
   private static final float AIM_SENSITIVITY = 0.25F;
   private static float lockYaw;
   private static float lockPitch;
   private static float aimYaw;
   private static float aimPitch;
   private static float sentYaw = Float.NaN;
   private static float sentPitch = Float.NaN;
   private static boolean thermalKeyWasDown;
   private static boolean checkingRealGoggles;
   private static final Method SET_CAMERA_POSITION = ObfuscationReflectionHelper.findMethod(Camera.class, "setPosition", new Class[]{Vec3.class});
   private static final Field CAMERA_DETACHED = ObfuscationReflectionHelper.findField(Camera.class, "detached");

   private StugnaRemoteClient() {
   }

   public static void setLauncher(int id) {
      launcherId = id;
      zoom = 1;
      zoomLerp = 1.0;
      sneakWasDown = true;
      Player player = Minecraft.getInstance().player;
      if (id >= 0 && player != null) {
         lockYaw = player.getYRot();
         lockPitch = player.getXRot();
         aimYaw = lockYaw;
         aimPitch = lockPitch;
         sentPitch = Float.NaN;
         sentYaw = Float.NaN;
      }
   }

   public static boolean isActive() {
      return launcherId >= 0;
   }

   public static boolean grantsThermalSight() {
      return isActive() && !checkingRealGoggles;
   }

   private static boolean wearsRealGoggles() {
      checkingRealGoggles = true;

      try {
         return ClientEventHandler.hasThermalImagingGoggles();
      } finally {
         checkingRealGoggles = false;
      }
   }

   private static StugnaLauncherEntity launcher() {
      Minecraft mc = Minecraft.getInstance();
      if (launcherId >= 0 && mc.level != null) {
         return mc.level.getEntity(launcherId) instanceof StugnaLauncherEntity stugna ? stugna : null;
      } else {
         return null;
      }
   }

   private static float clampPitch(StugnaLauncherEntity stugna, float xRot) {
      return Mth.clamp(xRot, -stugna.getTurretMaxPitch(), -stugna.getTurretMinPitch());
   }

   private static void holdBody(Player player) {
      player.setYRot(lockYaw);
      player.setXRot(lockPitch);
      player.yRotO = lockYaw;
      player.xRotO = lockPitch;
      player.setYHeadRot(lockYaw);
      player.yHeadRotO = lockYaw;
   }

   private static Vec3 barrelVector(StugnaLauncherEntity stugna, float partialTick) {
      return stugna.getBarrelVector(partialTick).normalize();
   }

   @SubscribeEvent
   public static void onCameraAngles(ComputeCameraAngles event) {
      StugnaLauncherEntity stugna = launcher();
      Player player = Minecraft.getInstance().player;
      if (stugna != null && player != null) {
         aimYaw = aimYaw + (player.getYRot() - lockYaw) * 0.25F;
         aimPitch = clampPitch(stugna, aimPitch + (player.getXRot() - lockPitch) * 0.25F);
         holdBody(player);
         Vec3 barrel = barrelVector(stugna, (float)event.getPartialTick());
         double horizontal = Math.sqrt(barrel.x * barrel.x + barrel.z * barrel.z);
         event.setYaw((float)Math.toDegrees(Math.atan2(-barrel.x, barrel.z)));
         event.setPitch((float)Math.toDegrees(-Math.atan2(barrel.y, horizontal)));
         Vec3 sight = VehicleVecUtils.getCameraPos(stugna, player, (float)event.getPartialTick());

         try {
            SET_CAMERA_POSITION.invoke(event.getCamera(), sight);
            CAMERA_DETACHED.setBoolean(event.getCamera(), true);
         } catch (ReflectiveOperationException var8) {
         }
      }
   }

   @SubscribeEvent
   public static void onFov(ComputeFovModifierEvent event) {
      if (isActive()) {
         event.setNewFovModifier((float)(event.getNewFovModifier() / zoomLerp));
      }
   }

   @SubscribeEvent
   public static void onRenderHand(RenderHandEvent event) {
      if (isActive()) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onBlockHighlight(Block event) {
      if (isActive()) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onGuiOverlay(Pre event) {
      if (isActive() && HIDDEN_OVERLAYS.contains(event.getName())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onInteractionKey(InteractionKeyMappingTriggered event) {
      if (isActive()) {
         event.setCanceled(true);
         event.setSwingHand(false);
         if (event.isAttack()) {
            FCPNetwork.FCP_HANDLER.sendToServer(new StugnaRemoteActionPacket((byte)0));
         }
      }
   }

   @SubscribeEvent
   public static void onScroll(MouseScrollingEvent event) {
      if (isActive() && Minecraft.getInstance().screen == null) {
         event.setCanceled(true);
         zoom = Mth.clamp(zoom + (event.getScrollDeltaY() > 0.0 ? 1 : -1), 1, 6);
      }
   }

   @SubscribeEvent
   public static void onMovementInput(MovementInputUpdateEvent event) {
      if (isActive()) {
         Input input = event.getInput();
         boolean sneak = input.shiftKeyDown;
         if (sneak && !sneakWasDown) {
            FCPNetwork.FCP_HANDLER.sendToServer(new StugnaRemoteActionPacket((byte)1));
         }

         sneakWasDown = sneak;
         input.forwardImpulse = 0.0F;
         input.leftImpulse = 0.0F;
         input.up = input.down = input.left = input.right = false;
         input.jumping = false;
         input.shiftKeyDown = false;
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      if (isActive()) {
         Minecraft mc = Minecraft.getInstance();
         StugnaLauncherEntity stugna = launcher();
         if (mc.level != null && stugna == null) {
            setLauncher(-1);
         } else {
            if (mc.player != null) {
               holdBody(mc.player);
            }

            boolean thermalKey = ModKeyMappings.ACTIVE_THERMAL_IMAGING.isDown();
            if (thermalKey && !thermalKeyWasDown && mc.screen == null && mc.player != null && !wearsRealGoggles()) {
               ClientEventHandler.activeThermalImaging = !ClientEventHandler.activeThermalImaging;
            }

            thermalKeyWasDown = thermalKey;
            if (aimYaw != sentYaw || aimPitch != sentPitch) {
               FCPNetwork.FCP_HANDLER.sendToServer(new StugnaAimPacket(aimYaw, aimPitch));
               sentYaw = aimYaw;
               sentPitch = aimPitch;
            }

            zoomLerp = zoomLerp + (zoom - zoomLerp) * 0.4;
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      setLauncher(-1);
   }

   private static void renderOverlay(Gui gui, GuiGraphics graphics, float partialTick, int width, int height) {
      StugnaLauncherEntity stugna = launcher();
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (stugna != null && player != null && !mc.options.hideGui) {
         int cx = width / 2;
         int cy = height / 2;
         PoseStack poseStack = graphics.pose();
         poseStack.pushPose();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         graphics.blit(TV_FRAME, 0, 0, 0.0F, 0.0F, width, height, width, height);
         graphics.blit(RETICLE, cx - 16, cy - 16, 0.0F, 0.0F, 32, 32, 32, 32);
         graphics.blit(ZOOM_SCALE, cx + 100, cy - 64, 0.0F, 0.0F, 64, 129, 64, 129);
         int zoomOffset = (int)((zoomLerp - 1.0) * 23.8);
         graphics.blit(ZOOM_MARKER, cx + 100, cy - 64 - zoomOffset, 0.0F, 0.0F, 64, 129, 64, 129);
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         poseStack.popPose();
         graphics.drawString(mc.font, String.format("%.1fx", zoomLerp), cx + 144, cy + 56 - zoomOffset, -1, false);
         String ammo = "-";

         try {
            GunData data = stugna.getGunData(0);
            if (data != null) {
               ammo = data.ammo.get() + " / " + data.get(GunProp.MAGAZINE);
            }
         } catch (RuntimeException var17) {
         }

         graphics.drawString(mc.font, Component.translatable("tips.superbwarfare.drone.ammo").getString() + ammo, cx + 12, cy - 37, -1, false);
         Vec3 sight = VehicleVecUtils.getCameraPos(stugna, player, partialTick);
         Vec3 end = sight.add(barrelVector(stugna, partialTick).scale(500.0));
         HitResult hit = player.level().clip(new ClipContext(sight, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, player));
         String range = hit.getType() == Type.MISS ? "---m" : String.format("%.1fm", hit.getLocation().distanceTo(sight));
         graphics.drawString(mc.font, Component.translatable("tips.superbwarfare.drone.range").getString() + range, cx + 12, cy - 28, -1, false);
         graphics.drawString(
            mc.font,
            Component.translatable("tips.superbwarfare.drone.health").getString() + String.format("%.0f / %.0f", stugna.getHealth(), stugna.getMaxHealth()),
            cx - 77,
            cy + 33,
            -1,
            false
         );
         graphics.drawString(
            mc.font,
            Component.translatable("tips.superbwarfare.drone.distance").getString() + String.format("%.0fm", player.distanceTo(stugna)),
            cx + 10,
            cy + 33,
            -1,
            false
         );
         if (ClientEventHandler.activeThermalImaging) {
            graphics.drawString(mc.font, "THERMAL", cx - 77, cy - 37, -10027162, false);
         }

         graphics.drawCenteredString(mc.font, "SHIFT to Disconnect", cx, height - 28, 11184810);
      }
   }
}

package frontline.combat.fcp.client.overlay;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class PumaCommanderHud {
   public static final String OVERLAY_ID = "fcp_puma_commander";
   public static final IGuiOverlay OVERLAY = PumaCommanderHud::renderOverlay;
   private static final Set<String> VEHICLES = Set.of(
      "fcp:puma",
      "fcp:puma_atgm",
      "fcp:m2a3",
      "fcp:m2a3_busk",
      "fcp:bmp2m",
      "fcp:t72m2_moderna",
      "fcp:leopard2a4",
      "fcp:leopard2a4_ukr",
      "fcp:leopard2a6",
      "fcp:leopard2a7v"
   );
   private static final int MIN_ZOOM = 1;
   private static final int MAX_ZOOM = 6;
   private static final double MAX_RANGE = 500.0;
   private static final ResourceLocation TV_FRAME = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/tv_frame.png");
   private static final ResourceLocation RETICLE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/crosshair/third_camera.png");
   private static final ResourceLocation ZOOM_SCALE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/drone/drone_fov.png");
   private static final ResourceLocation ZOOM_MARKER = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/drone/drone_fov_move.png");
   private static final Set<ResourceLocation> HIDDEN_VANILLA = Set.of(
      VanillaGuiLayers.CROSSHAIR, VanillaGuiLayers.HOTBAR, VanillaGuiLayers.EXPERIENCE_BAR, VanillaGuiLayers.JUMP_METER, VanillaGuiLayers.SELECTED_ITEM_NAME
   );
   private static int zoom = 1;
   private static double zoomLerp = 1.0;

   private PumaCommanderHud() {
   }

   private static VehicleEntity commandedVehicle() {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && mc.options.getCameraType().isFirstPerson()) {
         if (player.getVehicle() instanceof VehicleEntity vehicle) {
            if (!VEHICLES.contains(EntityType.getKey(vehicle.getType()).toString())) {
               return null;
            } else {
               return vehicle.getSeatIndex(player) == vehicle.computed().getPassengerWeaponStationControllerIndex() ? vehicle : null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      if (commandedVehicle() == null) {
         zoom = 1;
         zoomLerp = 1.0;
      } else {
         zoomLerp = zoomLerp + (zoom - zoomLerp) * 0.4;
      }
   }

   @SubscribeEvent
   public static void onScroll(MouseScrollingEvent event) {
      if (commandedVehicle() != null && Minecraft.getInstance().screen == null) {
         event.setCanceled(true);
         zoom = Mth.clamp(zoom + (event.getScrollDeltaY() > 0.0 ? 1 : -1), 1, 6);
      }
   }

   @SubscribeEvent
   public static void onFov(ComputeFovModifierEvent event) {
      if (commandedVehicle() != null) {
         event.setNewFovModifier((float)(event.getNewFovModifier() / zoomLerp));
      }
   }

   @SubscribeEvent
   public static void onGuiOverlay(Pre event) {
      if (commandedVehicle() != null) {
         ResourceLocation id = event.getName();
         if ("superbwarfare".equals(id.getNamespace()) || HIDDEN_VANILLA.contains(id)) {
            event.setCanceled(true);
         }
      }
   }

   private static void renderOverlay(Gui gui, GuiGraphics graphics, float partialTick, int width, int height) {
      Minecraft mc = Minecraft.getInstance();
      VehicleEntity vehicle = commandedVehicle();
      if (vehicle != null && !mc.options.hideGui) {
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
         Camera camera = mc.gameRenderer.getMainCamera();
         Vec3 eye = camera.getPosition();
         Vec3 end = eye.add(new Vec3(camera.getLookVector()).scale(500.0));
         HitResult hit = vehicle.level().clip(new ClipContext(eye, end, Block.COLLIDER, Fluid.NONE, mc.player));
         String range = hit.getType() == Type.MISS ? "---m" : String.format("%.1fm", hit.getLocation().distanceTo(eye));
         graphics.drawString(mc.font, Component.translatable("tips.superbwarfare.drone.range").getString() + range, cx + 12, cy - 28, -1, false);
         if (ClientEventHandler.activeThermalImaging) {
            graphics.drawString(mc.font, "THERMAL", cx - 77, cy - 37, -10027162, false);
         }
      }
   }
}

package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import frontline.combat.fcp.client.overlay.IGuiOverlay;
import frontline.combat.fcp.entity.projectile.Himars.HimarsMissileEntity;
import frontline.combat.fcp.entity.vehicle.Himars.HimarsEntity;
import frontline.combat.fcp.network.FCPNetwork;
import frontline.combat.fcp.network.HimarsTvAimPacket;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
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
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.ClientTickEvent.Pre;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent.Block;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class HimarsTvClient {
   public static final String OVERLAY_ID = "fcp_himars_tv";
   public static final IGuiOverlay OVERLAY = HimarsTvClient::renderOverlay;
   private static final ResourceLocation TV_FRAME = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/tv_frame.png");
   private static final ResourceLocation RETICLE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/crosshair/third_camera.png");
   private static final float MAX_LEAD = 20.0F;
   private static final float SENSITIVITY = 0.075F;
   private static final double MAX_RANGE = 1000.0;
   private static int missileId = -1;
   private static float aimYaw;
   private static float aimPitch;
   private static float sentYaw = Float.NaN;
   private static float sentPitch = Float.NaN;
   private static final Method SET_CAMERA_POSITION = ObfuscationReflectionHelper.findMethod(Camera.class, "setPosition", new Class[]{Vec3.class});
   private static final Field CAMERA_DETACHED = ObfuscationReflectionHelper.findField(Camera.class, "detached");
   private static Boolean thermalBefore;
   private static final Logger DBG = LogUtils.getLogger();
   private static int dbgTick;
   private static int dbgUntil;

   private HimarsTvClient() {
   }

   public static boolean isActive() {
      return missile() != null;
   }

   public static boolean isPiloted(Entity entity) {
      return missileId >= 0 && entity.getId() == missileId;
   }

   private static HimarsMissileEntity missile() {
      Minecraft mc = Minecraft.getInstance();
      if (missileId >= 0 && mc.level != null) {
         return mc.level.getEntity(missileId) instanceof HimarsMissileEntity m && m.isAlive() ? m : null;
      } else {
         return null;
      }
   }

   public static boolean consumeTurn(Entity entity, double yRot, double xRot) {
      Minecraft mc = Minecraft.getInstance();
      if (entity != mc.player) {
         return false;
      }

      HimarsMissileEntity missile = missile();
      if (missile == null) {
         return false;
      }

      aimYaw += (float)yRot * 0.075F;
      aimPitch += (float)xRot * 0.075F;
      clampLead(missile);
      return true;
   }

   private static void clampLead(HimarsMissileEntity missile) {
      float yaw = missile.getYRot();
      float pitch = missile.getXRot();
      aimYaw = yaw + Mth.clamp(Mth.wrapDegrees(aimYaw - yaw), -20.0F, 20.0F);
      aimPitch = Mth.clamp(pitch + Mth.clamp(aimPitch - pitch, -20.0F, 20.0F), -90.0F, 90.0F);
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && mc.level != null) {
         HimarsMissileEntity missile = missile();
         if (missile == null || missile.pilotId() != player.getId()) {
            missileId = -1;
            missile = null;

            for (Entity e : mc.level.entitiesForRendering()) {
               if (e instanceof HimarsMissileEntity m && m.isAlive() && m.pilotId() == player.getId()) {
                  missile = m;
                  break;
               }
            }

            if (missile == null) {
               return;
            }

            missileId = missile.getId();
            aimYaw = missile.getYRot();
            aimPitch = missile.getXRot();
            sentPitch = Float.NaN;
            sentYaw = Float.NaN;
         }

         clampLead(missile);
         if (aimYaw != sentYaw || aimPitch != sentPitch) {
            FCPNetwork.FCP_HANDLER.sendToServer(new HimarsTvAimPacket(missileId, aimYaw, aimPitch));
            sentYaw = aimYaw;
            sentPitch = aimPitch;
         }
      } else {
         missileId = -1;
      }
   }

   @SubscribeEvent
   public static void onClientTickStart(Pre event) {
      HimarsEntity.localTvViewAway = isActive();
      debugLog();
      forceThermal();
   }

   private static void forceThermal() {
      if (isActive()) {
         if (thermalBefore == null) {
            thermalBefore = ClientEventHandler.activeThermalImaging;
         }

         ClientEventHandler.activeThermalImaging = true;
      } else if (thermalBefore != null) {
         ClientEventHandler.activeThermalImaging = thermalBefore;
         thermalBefore = null;
      }
   }

   private static void debugLog() {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && mc.level != null) {
         dbgTick++;
         if (isActive()) {
            dbgUntil = dbgTick + 200;
         }

         if (dbgTick <= dbgUntil && dbgTick % 5 == 0) {
            Entity vehicle = player.getVehicle();
            DBG.info(
               "[HIMARS-DBG] LOCAL t={} active={} player y={} chunkLoaded={} vehicle={} vehicleY={} vehicleRemoved={}",
               new Object[]{
                  dbgTick,
                  isActive(),
                  String.format("%.2f", player.getY()),
                  mc.level.hasChunkAt(player.blockPosition()),
                  vehicle == null ? "none" : vehicle.getId(),
                  vehicle == null ? "-" : String.format("%.2f", vehicle.getY()),
                  vehicle != null && vehicle.isRemoved()
               }
            );
         }
      }
   }

   @SubscribeEvent
   public static void onCameraAngles(ComputeCameraAngles event) {
      HimarsMissileEntity missile = missile();
      if (missile != null) {
         float pt = (float)event.getPartialTick();
         float yaw = Mth.rotLerp(pt, missile.yRotO, missile.getYRot());
         float pitch = Mth.lerp(pt, missile.xRotO, missile.getXRot());
         event.setYaw(yaw);
         event.setPitch(pitch);
         event.setRoll(0.0F);
         Vec3 eye = missile.getPosition(pt).add(Vec3.directionFromRotation(pitch, yaw).scale(0.6));

         try {
            SET_CAMERA_POSITION.invoke(event.getCamera(), eye);
            CAMERA_DETACHED.setBoolean(event.getCamera(), true);
         } catch (ReflectiveOperationException var7) {
         }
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
   public static void onGuiOverlay(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) {
      if (isActive()) {
         ResourceLocation id = event.getName();
         if (!id.getPath().equals("fcp_himars_tv") && !id.equals(VanillaGuiLayers.CHAT)) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public static void onInteractionKey(InteractionKeyMappingTriggered event) {
      if (isActive()) {
         event.setCanceled(true);
         event.setSwingHand(false);
      }
   }

   @SubscribeEvent
   public static void onScroll(MouseScrollingEvent event) {
      if (isActive() && Minecraft.getInstance().screen == null) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      missileId = -1;
   }

   private static void renderOverlay(Gui gui, GuiGraphics graphics, float partialTick, int width, int height) {
      HimarsMissileEntity missile = missile();
      Minecraft mc = Minecraft.getInstance();
      if (missile != null && mc.player != null && !mc.options.hideGui) {
         int cx = width / 2;
         int cy = height / 2;
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         graphics.blit(TV_FRAME, 0, 0, 0.0F, 0.0F, width, height, width, height);
         graphics.blit(RETICLE, cx - 16, cy - 16, 0.0F, 0.0F, 32, 32, 32, 32);
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         Vec3 pos = missile.getPosition(partialTick);
         Vec3 look = missile.getViewVector(partialTick);
         HitResult hit = missile.level()
            .clip(new ClipContext(pos, pos.add(look.scale(1000.0)), net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, missile));
         String range = hit.getType() == Type.MISS ? "---m" : String.format("%.0fm", hit.getLocation().distanceTo(pos));
         graphics.drawString(mc.font, "GMLRS TV", cx - 77, cy - 37, -10027162, false);
         graphics.drawString(mc.font, "RANGE " + range, cx + 12, cy - 37, -1, false);
         graphics.drawString(mc.font, String.format("ALT %.0fm", pos.y - mc.player.getY()), cx + 12, cy - 28, -1, false);
         graphics.drawString(mc.font, String.format("DIST %.0fm", pos.distanceTo(mc.player.position())), cx + 10, cy + 33, -1, false);
      }
   }
}

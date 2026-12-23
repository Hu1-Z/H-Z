package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.overlay.DecoyOverlayHelper;
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.weapon.LandVehicleHud;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MathTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import frontline.combat.fcp.client.overlay.NovatorStugnaHud;
import frontline.combat.fcp.entity.vehicle.GunnerSmoke;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LandVehicleHud.class, remap = false)
public class LandVehicleHudStatsMixin {
   private static final Set<String> FCP_GUNNER_FRAME_VEHICLES = Set.of(
      "fcp:bmp1",
      "fcp:bmp1p",
      "fcp:bmp1am",
      "fcp:bmp2",
      "fcp:bmp2d",
      "fcp:bmp2m",
      "fcp:bmp3",
      "fcp:bmp3_cage",
      "fcp:bmp3m",
      "fcp:brm3k",
      "fcp:bmp2md",
      "fcp:bmp2_noatgm",
      "fcp:marder1a3",
      "fcp:btr82",
      "fcp:btr82at",
      "fcp:lav25",
      "fcp:lav25_mg",
      "fcp:stryker_mgs",
      "fcp:t72a",
      "fcp:t72av",
      "fcp:t72b",
      "fcp:t72b_1985",
      "fcp:t72b_1989",
      "fcp:t72b2",
      "fcp:t72b3",
      "fcp:t72b3_2016",
      "fcp:t72b3m",
      "fcp:t72m2_moderna",
      "fcp:t90a",
      "fcp:t90m",
      "fcp:t90m_2022",
      "fcp:t90m_2024",
      "fcp:t90ms",
      "fcp:aavp",
      "fcp:matv_tow",
      "fcp:hmmwv_unarmored_tow",
      "fcp:hmmwv_unarmored_tow_turret",
      "fcp:stryker_mortar",
      "fcp:ural_grad",
      "fcp:himars",
      "fcp:toyota_hilux_bmp",
      "fcp:toyota_hilux_spg9",
      "fcp:toyota_hilux_kornet",
      "fcp:uaz_spg9",
      "fcp:toyota_hilux_mortar",
      "fcp:btr80",
      "fcp:btr80_cope",
      "fcp:btr82_cope",
      "fcp:brdm2",
      "fcp:brdm2_kornet",
      "fcp:empl_kornet",
      "fcp:empl_tow",
      "fcp:empl_zis3",
      "fcp:m109",
      "fcp:msta",
      "fcp:2s31",
      "fcp:m1a1",
      "fcp:type10",
      "fcp:leopard2a4",
      "fcp:leopard2a4_ukr",
      "fcp:leopard2a6",
      "fcp:leopard2a7v",
      "fcp:m1a1_aim",
      "fcp:m1a1_ukr",
      "fcp:m1a2",
      "fcp:m1a2_tusk1",
      "fcp:m1a2_tusk2"
   );
   private static final Map<String, Set<Integer>> FCP_PASSENGER_GUNNER_SEATS = Map.of(
      "fcp:khrizantema", Set.of(2), "fcp:bmp3", Set.of(2, 3), "fcp:bmp3_cage", Set.of(2, 3), "fcp:bmp3m", Set.of(2, 3)
   );
   private static final ResourceLocation TV_FRAME = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/tv_frame.png");
   private static final ResourceLocation COMMANDER_GUNNER_FRAME = ResourceLocation.fromNamespaceAndPath("fcp", "textures/overlay/vehicle/frame/gunner.png");
   private static final Map<String, ResourceLocation> FCP_COMMANDER_FRAMES = Map.ofEntries(
      Map.entry("fcp:m1a1", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:m1a1_aim", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:m1a1_ukr", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:m1a2", TV_FRAME),
      Map.entry("fcp:m1a2_tusk1", TV_FRAME),
      Map.entry("fcp:m1a2_tusk2", TV_FRAME),
      Map.entry("fcp:t72a", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:t72av", TV_FRAME),
      Map.entry("fcp:t72b", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:t72b_1985", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:t72b_1989", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:t72b2", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:t72b3", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:t72b3_2016", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:t72b3m", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:t90a", COMMANDER_GUNNER_FRAME),
      Map.entry("fcp:t90m", TV_FRAME),
      Map.entry("fcp:t90m_2022", TV_FRAME),
      Map.entry("fcp:t90m_2024", TV_FRAME),
      Map.entry("fcp:t90ms", TV_FRAME)
   );
   private static final Set<String> FCP_NO_FRAME_VEHICLES = Set.of("fcp:toyota_hilux_zu23", "fcp:empl_dshk", "fcp:m113a2");
   private static final Set<String> FCP_MORTAR_HUD_VEHICLES = Set.of(
      "fcp:ural_grad", "fcp:stryker_mortar", "fcp:toyota_hilux_rocket_pod", "fcp:toyota_hilux_mortar", "fcp:m109", "fcp:msta", "fcp:2s31"
   );
   private static final ResourceLocation GUNNER_FRAME = ResourceLocation.fromNamespaceAndPath("fcp", "textures/overlay/vehicle/frame/gunner.png");
   private static final ResourceLocation COMPASS = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/base/compass.png");
   private static final ResourceLocation LINE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/line.png");
   private static final ResourceLocation ROLL_IND = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/helicopter/roll_ind.png");
   private static final ResourceLocation BODY = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/body.png");

   @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
   private void replaceLandHudForFcp(
      VehicleEntity vehicle, LocalPlayer player, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight, CallbackInfo ci
   ) {
      if (vehicle == NovatorStugnaHud.gunnedVehicle()) {
         ci.cancel();
      } else {
         int seat = vehicle.getSeatIndex(player);
         if (seat == vehicle.computed().getTurretControllerIndex() && vehicle.getGunData(seat) == null) {
            ci.cancel();
         } else {
            String vehicleId = EntityType.getKey(vehicle.getType()).toString();
            Set<Integer> passengerGunnerSeats = FCP_PASSENGER_GUNNER_SEATS.get(vehicleId);
            boolean isPassengerGunner = passengerGunnerSeats != null && passengerGunnerSeats.contains(vehicle.getSeatIndex(player));
            boolean hasGunnerFrame = isPassengerGunner || FCP_GUNNER_FRAME_VEHICLES.contains(vehicleId);
            boolean noFrame = FCP_NO_FRAME_VEHICLES.contains(vehicleId);
            boolean hasMortarHud = FCP_MORTAR_HUD_VEHICLES.contains(vehicleId);
            ResourceLocation commanderFrame = FCP_COMMANDER_FRAMES.get(vehicleId);
            if (commanderFrame != null && vehicle.getSeatIndex(player) == vehicle.computed().getPassengerWeaponStationControllerIndex()) {
               ci.cancel();
               Minecraft mc = Minecraft.getInstance();
               if (mc.options.getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) {
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
                  RenderSystem.enableBlend();
                  RenderSystem.setShader(GameRenderer::getPositionTexShader);
                  drawFrame(guiGraphics, commanderFrame, screenWidth, screenHeight);
               }
            } else if (hasGunnerFrame || noFrame || hasMortarHud) {
               ci.cancel();
               if (vehicle.getSeatIndex(player) == vehicle.computed().getTurretControllerIndex() || isPassengerGunner) {
                  Minecraft mc = Minecraft.getInstance();
                  int color = vehicle.getHudColor();
                  PoseStack poseStack = guiGraphics.pose();
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
                  RenderSystem.enableBlend();
                  RenderSystem.setShader(GameRenderer::getPositionTexShader);
                  RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  if (mc.options.getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) {
                     if (hasGunnerFrame) {
                        drawFrame(guiGraphics, GUNNER_FRAME, screenWidth, screenHeight);
                     }

                     RenderHelper.preciseBlitWithColor(
                        guiGraphics, LINE, screenWidth / 2.0F - 64.0F, screenHeight - 56.0F, 0.0F, 0.0F, 128.0F, 1.0F, 128.0F, 1.0F, color
                     );
                     RenderHelper.preciseBlitWithColor(
                        guiGraphics,
                        COMPASS,
                        screenWidth / 2.0F - 128.0F,
                        10.0F,
                        128.0F + 1.4222223F * player.getYRot(),
                        0.0F,
                        256.0F,
                        16.0F,
                        512.0F,
                        16.0F,
                        color
                     );
                     RenderHelper.preciseBlitWithColor(guiGraphics, ROLL_IND, screenWidth / 2.0F - 8.0F, 30.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color);
                     int turretHeal = (int)(100.0F - 100.0F * vehicle.getTurretHealth() / vehicle.getTurretMaxHealth());
                     RenderHelper.preciseBlitWithColor(
                        guiGraphics,
                        LINE,
                        screenWidth / 2.0F + 112.0F,
                        screenHeight - 71.0F,
                        0.0F,
                        0.0F,
                        1.0F,
                        16.0F,
                        1.0F,
                        16.0F,
                        MathTool.getGradientColor(color, 16711680, turretHeal, 2)
                     );
                     poseStack.pushPose();
                     poseStack.rotateAround(
                        Axis.ZP.rotationDegrees(Mth.lerp(partialTick, vehicle.getTurretYRotO(), vehicle.getTurretYRot())),
                        screenWidth / 2.0F + 112.0F,
                        screenHeight - 56.0F,
                        0.0F
                     );
                     int bodyHeal = (int)(100.0F - 100.0F * vehicle.getHealth() / vehicle.getMaxHealth());
                     RenderHelper.preciseBlitWithColor(
                        guiGraphics,
                        BODY,
                        screenWidth / 2.0F + 96.0F,
                        screenHeight - 72.0F,
                        0.0F,
                        0.0F,
                        32.0F,
                        32.0F,
                        32.0F,
                        32.0F,
                        MathTool.getGradientColor(color, 16711680, bodyHeal, 2)
                     );
                     poseStack.popPose();
                     if (hasMortarHud) {
                        this.renderMortarInfo(vehicle, player, guiGraphics, mc, partialTick, screenWidth, screenHeight, color);
                     }

                     Camera camera = mc.gameRenderer.getMainCamera();
                     Vec3 cameraPos = camera.getPosition();
                     Vec3 viewVec = new Vec3(camera.getLookVector());
                     BlockHitResult result = player.level()
                        .clip(
                           new ClipContext(
                              player.getEyePosition(), player.getEyePosition().add(player.getViewVector(1.0F).scale(512.0)), Block.VISUAL, Fluid.NONE, player
                           )
                        );
                     double blockRange = player.getEyePosition(1.0F).distanceTo(result.getLocation());
                     Entity lookingEntity = TraceTool.cameraFindLookingEntity(player, cameraPos, viewVec, 512.0);
                     String rangeStr;
                     if (lookingEntity != null) {
                        rangeStr = FormatTool.format0D(player.distanceTo(lookingEntity), " m");
                     } else if (blockRange > 500.0) {
                        rangeStr = "---m";
                     } else {
                        rangeStr = FormatTool.format0D(blockRange, " m");
                     }

                     int rangeWidth = mc.font.width(rangeStr);
                     guiGraphics.drawString(mc.font, Component.literal(rangeStr), screenWidth / 2 - rangeWidth / 2, screenHeight - 53, color, false);
                     GunData gunData = vehicle.getGunData(player);
                     if (gunData != null) {
                        VehicleMainWeaponHudOverlay.renderWeaponInfoFirst(guiGraphics, vehicle, player, gunData, mc.font, screenWidth, screenHeight, color);
                     }

                     VehicleMainWeaponHudOverlay.renderEnergyInfo(vehicle, guiGraphics, screenWidth, screenHeight, mc.font);
                     renderSmokeInfo(vehicle, player, guiGraphics, screenWidth, screenHeight, color);
                  }
               }
            }
         }
      }
   }

   @Inject(method = "render", at = @At("RETURN"), remap = false)
   private void fcp$gunnerSmokeInfo(
      VehicleEntity vehicle, LocalPlayer player, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight, CallbackInfo ci
   ) {
      Minecraft mc = Minecraft.getInstance();
      if ((mc.options.getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) && vehicle.getFirstPassenger() != player) {
         renderSmokeInfo(vehicle, player, guiGraphics, screenWidth, screenHeight, vehicle.getHudColor());
      }
   }

   private static void drawFrame(GuiGraphics guiGraphics, ResourceLocation frame, int screenWidth, int screenHeight) {
      float targetAspect = 1.7777778F;
      float screenAspect = (float)screenWidth / screenHeight;
      if (screenAspect > targetAspect) {
         float drawWidth = screenHeight * targetAspect;
         float drawX = (screenWidth - drawWidth) / 2.0F;
         int leftEnd = (int)Math.floor(drawX) + 1;
         int rightStart = (int)Math.ceil(drawX + drawWidth) - 1;
         guiGraphics.fill(0, 0, leftEnd, screenHeight, -16777216);
         guiGraphics.fill(rightStart, 0, screenWidth, screenHeight, -16777216);
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderHelper.preciseBlit(guiGraphics, frame, drawX, 0.0F, 10.0F, 0.0F, 0.0F, drawWidth, screenHeight, drawWidth, screenHeight);
      } else {
         float zoomedWidth = screenHeight * targetAspect;
         float uOffset = (zoomedWidth - screenWidth) / 2.0F;
         RenderHelper.preciseBlit(guiGraphics, frame, 0.0F, 0.0F, 10.0F, uOffset, 0.0F, screenWidth, screenHeight, zoomedWidth, screenHeight);
      }
   }

   private static void renderSmokeInfo(VehicleEntity vehicle, Player player, GuiGraphics guiGraphics, int screenWidth, int screenHeight, int color) {
      if (GunnerSmoke.canFireSmoke(vehicle, player)) {
         DecoyOverlayHelper.renderThirdPersonDecoyInfo(vehicle, guiGraphics, screenWidth / 2 - 165, screenHeight / 2 - 36, color);
      }
   }

   private void renderMortarInfo(
      VehicleEntity vehicle, Player player, GuiGraphics guiGraphics, Minecraft mc, float partialTick, int screenWidth, int screenHeight, int color
   ) {
      Vec3 shootVec = vehicle.getShootVec(player, partialTick);
      double pitch = VehicleVecUtils.getXRotFromVector(shootVec);
      double yaw = -VehicleVecUtils.getYRotFromVector(shootVec);
      double velocity = vehicle.getProjectileVelocity(player);
      double gravity = vehicle.getProjectileGravity(player);
      String rangeStr;
      if (!(gravity <= 0.0) && !(velocity <= 0.0) && !(pitch <= 0.0)) {
         Vec3 muzzle = vehicle.getShootPos(player, partialTick);
         double h = Math.max(0.0, muzzle.y - vehicle.getY());
         double rad = Math.toRadians(pitch);
         double vy = velocity * Math.sin(rad);
         double vx = velocity * Math.cos(rad);
         double flightTime = (vy + Math.sqrt(vy * vy + 2.0 * gravity * h)) / gravity;
         double range = vx * flightTime;
         rangeStr = FormatTool.format1D(Math.floor(range), "m");
      } else {
         rangeStr = "---m";
      }

      int baseX = screenWidth / 2 - 90;
      int baseY = screenHeight / 2 - 26;
      guiGraphics.drawString(
         mc.font,
         Component.translatable("tips.superbwarfare.mortar.pitch").append(Component.literal(FormatTool.format1D(pitch, "°"))),
         baseX,
         baseY,
         color,
         false
      );
      guiGraphics.drawString(
         mc.font,
         Component.translatable("tips.superbwarfare.mortar.yaw").append(Component.literal(FormatTool.format1D(yaw, "°"))),
         baseX,
         baseY + 10,
         color,
         false
      );
      guiGraphics.drawString(
         mc.font, Component.translatable("tips.superbwarfare.mortar.range").append(Component.literal(rangeStr)), baseX, baseY + 20, color, false
      );
   }
}

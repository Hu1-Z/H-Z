package frontline.combat.fcp.client.overlay;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.overlay.DecoyOverlayHelper;
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.weapon.AircraftHud;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MathTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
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
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FcpPilotOverlay implements IGuiOverlay {
   public static final FcpPilotOverlay INSTANCE = new FcpPilotOverlay();
   public static final String ID = "fcp_pilot_hud";
   private static final ResourceLocation HELI_BASE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/helicopter/heli_base.png");
   private static final ResourceLocation HELI_DRIVER_ANGLE = ResourceLocation.fromNamespaceAndPath(
      "superbwarfare", "textures/overlay/vehicle/helicopter/heli_driver_angle.png"
   );
   private static final ResourceLocation ROLL_IND = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/helicopter/roll_ind.png");
   private static final ResourceLocation HELI_POWER_RULER = ResourceLocation.fromNamespaceAndPath(
      "superbwarfare", "textures/overlay/vehicle/helicopter/heli_power_ruler.png"
   );
   private static final ResourceLocation HELI_POWER = ResourceLocation.fromNamespaceAndPath(
      "superbwarfare", "textures/overlay/vehicle/helicopter/heli_power.png"
   );
   private static final ResourceLocation HELI_VY_MOVE = ResourceLocation.fromNamespaceAndPath(
      "superbwarfare", "textures/overlay/vehicle/helicopter/heli_vy_move.png"
   );
   private static final ResourceLocation SPEED_FRAME = ResourceLocation.fromNamespaceAndPath(
      "superbwarfare", "textures/overlay/vehicle/helicopter/speed_frame.png"
   );
   private static final ResourceLocation CROSSHAIR_IND = ResourceLocation.fromNamespaceAndPath(
      "superbwarfare", "textures/overlay/vehicle/helicopter/crosshair_ind.png"
   );
   private static final ResourceLocation COMPASS = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/base/compass.png");
   private static final ResourceLocation HUD_LINE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/aircraft/hud_line.png");
   private static final Map<String, List<Integer>> PILOT_OVERLAY_VEHICLES = Map.ofEntries(
      Map.entry("littlebird", List.of(0, 1)),
      Map.entry("littlebird_armed", List.of(1)),
      Map.entry("littlebird_heavy", List.of(1)),
      Map.entry("venom", List.of(0, 1)),
      Map.entry("venom_door_guns", List.of(0, 1)),
      Map.entry("venom_gunship", List.of(0, 1)),
      Map.entry("huey", List.of(0, 1)),
      Map.entry("huey_m60_door_guns", List.of(0, 1)),
      Map.entry("huey_m60_gunship", List.of(0, 1)),
      Map.entry("huey_m134_door_guns", List.of(0, 1)),
      Map.entry("huey_m134_gunship", List.of(0, 1)),
      Map.entry("mi17", List.of(0, 1)),
      Map.entry("mi8", List.of(0, 1)),
      Map.entry("mi17_door_guns", List.of(0, 1)),
      Map.entry("mi8_door_guns", List.of(0)),
      Map.entry("mi8_mtv", List.of(0, 1)),
      Map.entry("mi8_amtsh", List.of(0, 1)),
      Map.entry("oh1", List.of(0, 1)),
      Map.entry("ch53a", List.of(0, 1)),
      Map.entry("ch53e", List.of(0, 1)),
      Map.entry("ch47", List.of(0, 1)),
      Map.entry("mh53", List.of(0, 1)),
      Map.entry("uh60", List.of(0, 1)),
      Map.entry("mh60l", List.of(0, 1)),
      Map.entry("uh60_minigun", List.of(0, 1)),
      Map.entry("viper", List.of(1)),
      Map.entry("ka52", List.of(1))
   );
   private float scopeScale = 1.0F;
   private float lerpVy = 1.0F;
   private float lerpPower = 0.0F;
   private static final ResourceLocation CROSSHAIR_3P = ResourceLocation.fromNamespaceAndPath(
      "superbwarfare", "textures/overlay/vehicle/crosshair/third_camera_2.png"
   );
   private static final ResourceLocation RING_3P = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/aircraft/rex_circle.png");
   private static final ResourceLocation BLOCK_3P = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/misc/block_white.png");
   private float mouseX3p;
   private float mouseY3p;

   @Override
   public void render(Gui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && !player.isSpectator() && !mc.options.hideGui) {
         if (player.getVehicle() instanceof VehicleEntity ve) {
            if (ve.computed().getHudType().equals("@Helicopter")) {
               if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
                  if (ve.getSeatIndex(player) == 0 && ve.getGunData(0) == null && PILOT_OVERLAY_VEHICLES.containsKey(EntityType.getKey(ve.getType()).getPath())
                     )
                   {
                     this.renderThirdPerson(ve, player, guiGraphics, partialTick);
                  }
               } else {
                  List<Integer> hudSeats = PILOT_OVERLAY_VEHICLES.get(EntityType.getKey(ve.getType()).getPath());
                  if (hudSeats != null) {
                     int seatIndex = ve.getSeatIndex(player);
                     if (hudSeats.contains(seatIndex)) {
                        int color = ve.getHudColor();
                        PoseStack poseStack = guiGraphics.pose();
                        GunData data = ve.getGunData(seatIndex);
                        if (data == null || HelicopterHudSeats.isStockHudHidden(ve, seatIndex)) {
                           poseStack.pushPose();
                           RenderSystem.disableDepthTest();
                           RenderSystem.depthMask(false);
                           RenderSystem.enableBlend();
                           RenderSystem.setShader(GameRenderer::getPositionTexShader);
                           RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                           RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                           this.scopeScale = Mth.lerp(partialTick, this.scopeScale, 1.0F);
                           float f = Math.min(screenWidth, screenHeight);
                           float f1 = Math.min(screenWidth / f, screenHeight / f) * this.scopeScale;
                           float i = Mth.floor(f * f1);
                           float j = Mth.floor(f * f1);
                           float k = (screenWidth - i) / 2.0F;
                           float l = (screenHeight - j) / 2.0F;
                           Vec3 shootPos = ve.getShootPosForHud(player, partialTick);
                           Vec3 shootDir = ve.getShootDirectionForHud(player, partialTick);
                           double dis = this.computeAimDistance(ve, player, shootPos, shootDir, partialTick);
                           Vec3 pos = shootPos.add(shootDir.scale(dis));
                           Vec3 screenPos = VectorToolKt.worldToScreen(pos);
                           float x = (float)screenPos.x;
                           float y = (float)screenPos.y;
                           double speed = ve.getDeltaMovement().length() * 72.0;
                           this.lerpVy = Mth.lerp(0.021F * partialTick, this.lerpVy, (float)(ve.getDeltaMovement().y() * 20.0));
                           RenderHelper.preciseBlitWithColor(guiGraphics, HELI_BASE, k, l, 0.0F, 0.0F, i, j, i, j, color);
                           float diffY = -Mth.lerp(partialTick, ve.getTurretYRotO(), ve.getTurretYRot()) * 0.3F;
                           float diffX = (float)(
                              Mth.wrapDegrees(
                                    -VehicleVecUtils.getXRotFromVector(ve.getBarrelVector(partialTick)) - Mth.lerp(partialTick, ve.xRotO, ve.getXRot())
                                 )
                                 * 0.072F
                           );
                           RenderHelper.preciseBlitWithColor(guiGraphics, HELI_DRIVER_ANGLE, k + diffY, l + diffX, 0.0F, 0.0F, i, j, i, j, color);
                           RenderHelper.preciseBlitWithColor(
                              guiGraphics,
                              COMPASS,
                              screenWidth / 2.0F - 128.0F,
                              6.0F,
                              128.0F + 1.4222223F * ve.getYRot(),
                              0.0F,
                              256.0F,
                              16.0F,
                              512.0F,
                              16.0F,
                              color
                           );
                           poseStack.pushPose();
                           poseStack.rotateAround(Axis.ZP.rotationDegrees(-ve.getRoll(partialTick)), screenWidth / 2.0F, screenHeight / 2.0F, 0.0F);
                           float pitch = ve.getPitch(partialTick);
                           RenderHelper.preciseBlitWithColor(
                              guiGraphics,
                              HUD_LINE,
                              screenWidth / 2.0F - 144.0F,
                              screenHeight / 2.0F - 128.0F,
                              0.0F,
                              722.5F + 4.725F * pitch,
                              288.0F,
                              256.0F,
                              288.0F,
                              1701.0F,
                              color
                           );
                           poseStack.popPose();
                           poseStack.pushPose();
                           poseStack.rotateAround(Axis.ZP.rotationDegrees(ve.getRoll(partialTick)), screenWidth / 2.0F, screenHeight / 2.0F - 56.0F, 0.0F);
                           RenderHelper.preciseBlitWithColor(
                              guiGraphics, ROLL_IND, screenWidth / 2.0F - 8.0F, screenHeight / 2.0F - 88.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color
                           );
                           poseStack.popPose();
                           RenderHelper.preciseBlitWithColor(
                              guiGraphics,
                              HELI_POWER_RULER,
                              screenWidth / 2.0F + 100.0F,
                              screenHeight / 2.0F - 64.0F,
                              0.0F,
                              0.0F,
                              64.0F,
                              128.0F,
                              64.0F,
                              128.0F,
                              color
                           );
                           float power = ve.getPower();
                           this.lerpPower = Mth.lerp(0.5F * partialTick, this.lerpPower, power);
                           RenderHelper.preciseBlitWithColor(
                              guiGraphics,
                              HELI_POWER,
                              screenWidth / 2.0F + 130.0F,
                              screenHeight / 2.0F - 64.0F + 124.0F - this.lerpPower * 980.0F,
                              0.0F,
                              0.0F,
                              4.0F,
                              this.lerpPower * 980.0F,
                              4.0F,
                              this.lerpPower * 980.0F,
                              color
                           );
                           RenderHelper.preciseBlitWithColor(
                              guiGraphics,
                              HELI_VY_MOVE,
                              screenWidth / 2.0F + 138.0F,
                              screenHeight / 2.0F - 3.0F - Mth.clamp(this.lerpVy * 3.0F, -24.0F, 24.0F) * 2.5F,
                              0.0F,
                              0.0F,
                              8.0F,
                              8.0F,
                              8.0F,
                              8.0F,
                              color
                           );
                           guiGraphics.drawString(
                              mc.font,
                              Component.literal(FormatTool.format0D(this.lerpVy, "m/s")),
                              screenWidth / 2 + 146,
                              (int)(screenHeight / 2.0F - 3.0F - Mth.clamp(this.lerpVy * 3.0F, -24.0F, 24.0F) * 2.5),
                              this.lerpVy < -12.0F ? -65536 : color,
                              false
                           );
                           guiGraphics.drawString(
                              mc.font, Component.literal(FormatTool.format0D(ve.getY())), screenWidth / 2 + 104, screenHeight / 2, color, false
                           );
                           RenderHelper.preciseBlitWithColor(
                              guiGraphics, SPEED_FRAME, screenWidth / 2.0F - 144.0F, screenHeight / 2.0F - 6.0F, 0.0F, 0.0F, 50.0F, 18.0F, 50.0F, 18.0F, color
                           );
                           guiGraphics.drawString(
                              mc.font, Component.literal(FormatTool.format0D(speed, "km/h")), screenWidth / 2 - 140, screenHeight / 2, color, false
                           );
                           if (ve.hasDecoy()) {
                              if (ve.getDecoyReloadCoolDown() <= 0) {
                                 guiGraphics.drawString(
                                    mc.font,
                                    Component.translatable("tips.superbwarfare.flare.ready")
                                       .append(Component.literal(" [" + ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString() + "]")),
                                    screenWidth / 2 - 160,
                                    screenHeight / 2 - 50,
                                    color,
                                    false
                                 );
                              } else {
                                 guiGraphics.drawString(
                                    mc.font,
                                    Component.translatable("tips.superbwarfare.flare.reloading"),
                                    screenWidth / 2 - 160,
                                    screenHeight / 2 - 50,
                                    16711680,
                                    false
                                 );
                              }
                           }

                           if (data != null) {
                              Component ammo = ve.firstPersonAmmoComponent(data, player);
                              int heat = ve.getWeaponHeat(player);
                              guiGraphics.drawString(
                                 mc.font, ammo, screenWidth / 2 - 160, screenHeight / 2 - 59, MathTool.getGradientColor(color, 16711680, heat, 2), false
                              );
                           }

                           VehicleMainWeaponHudOverlay.renderEnergyInfo(ve, guiGraphics, screenWidth, screenHeight, mc.font);
                           RenderHelper.preciseBlitWithColor(guiGraphics, CROSSHAIR_IND, x - 8.0F, y - 8.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F, color);
                           VehicleHudOverlay.renderKillIndicatorDynamic(
                              guiGraphics, x - 7.5F + (float)(2.0 * (Math.random() - 0.5)), y - 7.5F + (float)(2.0 * (Math.random() - 0.5))
                           );
                           poseStack.popPose();
                           RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                           RenderSystem.depthMask(true);
                           RenderSystem.enableDepthTest();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void renderThirdPerson(VehicleEntity ve, Player player, GuiGraphics guiGraphics, float partialTick) {
      Minecraft mc = Minecraft.getInstance();
      PoseStack poseStack = guiGraphics.pose();
      Vec3 shootPos = ve.getShootPosForHud(player, partialTick);
      Vec3 shootDir = ve.getShootDirectionForHud(player, partialTick);
      Vec3 pos = shootPos.add(shootDir.scale(this.computeAimDistance(ve, player, shootPos, shootDir, partialTick)));
      if (VectorToolKt.canSee(pos)) {
         Vec3 screenPos = VectorToolKt.worldToScreen(pos);
         float x = (float)screenPos.x;
         float y = (float)screenPos.y;
         double speed = ve.getDeltaMovement().length() * 72.0;
         this.lerpVy = (float)Mth.lerp(0.021F * partialTick, this.lerpVy, ve.getDeltaMovement().y() * 20.0);
         poseStack.pushPose();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.setShader(GameRenderer::getPositionTexShader);
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         this.mouseX3p = Mth.lerp(0.1F * partialTick, this.mouseX3p, (float)ClientMouseHandler.lerpSpeedX);
         this.mouseY3p = Mth.lerp(0.1F * partialTick, this.mouseY3p, (float)ClientMouseHandler.lerpSpeedY);
         RenderHelper.preciseBlit(guiGraphics, RING_3P, x - 2.0F + this.mouseX3p, y - 2.0F + this.mouseY3p, 0.0F, 0.0F, 4.0F, 4.0F, 4.0F, 4.0F);
         Vec3 origin = new Vec3(x, y, 0.0);
         Vec3 ring = new Vec3(x + this.mouseX3p, y + this.mouseY3p, 0.0);
         double distance = ring.distanceTo(origin);

         for (double i = 0.0; i < distance - 3.0; i += 3.0) {
            Vec3 p0 = ring.add(ring.vectorTo(origin).normalize().scale(i));
            RenderHelper.preciseBlitWithColor(guiGraphics, BLOCK_3P, (float)(p0.x - 0.25), (float)(p0.y - 0.25), 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, -1);
         }

         float pitch = ve.getPitch(partialTick);
         AircraftHud aircraftHud = AircraftHud.INSTANCE;
         RenderHelper.preciseBlitWithColor(
            guiGraphics, aircraftHud.getHUD_LINE_3P(), x - 96.0F, y - 48.0F, 0.0F, 195.0F + 1.36F * pitch, 192.0F, 96.0F, 192.0F, 486.0F, -1
         );
         RenderHelper.preciseBlitWithColor(guiGraphics, aircraftHud.getROLL_HUD_3P(), x - 48.0F, y - 48.0F, 0.0F, 0.0F, 96.0F, 96.0F, 96.0F, 96.0F, -1);
         poseStack.pushPose();
         poseStack.rotateAround(Axis.ZP.rotationDegrees(ve.getRoll(partialTick)), x, y, 0.0F);
         RenderHelper.preciseBlit(guiGraphics, CROSSHAIR_3P, x - 34.0F, y - 8.5F, 0.0F, 0.0F, 68.0F, 17.0F, 68.0F, 17.0F);
         poseStack.pushPose();
         poseStack.translate(x, y, 0.0F);
         poseStack.scale(0.75F, 0.75F, 1.0F);
         guiGraphics.drawString(mc.font, Component.literal(FormatTool.format0D(ve.getRoll(partialTick)) + "°"), -42, -9, -1, false);
         guiGraphics.drawString(mc.font, Component.literal(FormatTool.format0D(ve.getY()) + "m"), -42, 2, -1, false);
         poseStack.popPose();
         poseStack.popPose();
         poseStack.pushPose();
         poseStack.translate(x, y, 0.0F);
         poseStack.scale(0.75F, 0.75F, 1.0F);
         guiGraphics.drawString(mc.font, Component.literal(FormatTool.format0D(speed, "km/h")), -60, -52, -1, false);
         Component vy = Component.literal(FormatTool.format0D(this.lerpVy) + "m/s");
         guiGraphics.drawString(mc.font, vy, 60 - mc.font.width(vy), -52, -1, false);
         poseStack.popPose();
         poseStack.pushPose();
         poseStack.translate(x, y + 50.0F, 0.0F);
         poseStack.scale(0.75F, 0.75F, 1.0F);
         DecoyOverlayHelper.renderFirstPersonDecoyInfo(ve, guiGraphics, 1, -1);
         poseStack.popPose();
         poseStack.popPose();
      }
   }

   private double computeAimDistance(VehicleEntity ve, Player player, Vec3 shootPos, Vec3 shootDir, float partialTick) {
      double dis = 512.0;
      HitResult result = player.level().clip(new ClipContext(shootPos, shootPos.add(shootDir.scale(512.0)), Block.VISUAL, Fluid.NONE, player));
      dis = shootPos.distanceTo(result.getLocation());
      Entity looking = ve.getPlayerLookAtEntityOnVehicle(player, 512.0, partialTick);
      if (looking != null) {
         dis = shootPos.distanceTo(looking.position());
      }

      return dis;
   }
}

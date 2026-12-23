package frontline.combat.fcp.client.overlay;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.overlay.DecoyOverlayHelper;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MathTool;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.GunnerSmoke;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FcpDriverOverlay implements IGuiOverlay {
   public static final FcpDriverOverlay INSTANCE = new FcpDriverOverlay();
   public static final String ID = "fcp_driver_hud";
   private static final ResourceLocation DRIVER_FRAME = ResourceLocation.fromNamespaceAndPath("fcp", "textures/overlay/vehicle/frame/driver.png");
   private static final ResourceLocation COMPASS = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/base/compass.png");
   private static final ResourceLocation ROLL_IND = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/helicopter/roll_ind.png");
   private static final ResourceLocation LINE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/line.png");
   private static final ResourceLocation BODY = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/body.png");
   private static final ResourceLocation LEFT_WHEEL = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/left_wheel.png");
   private static final ResourceLocation RIGHT_WHEEL = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/right_wheel.png");
   private static final ResourceLocation ENGINE = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/land/engine.png");
   private static final Set<String> DRIVER_OVERLAY_VEHICLES = Set.of(
      "fcp:bmp1",
      "fcp:bmp1u",
      "fcp:bmp1p",
      "fcp:bmp1am",
      "fcp:bmp2",
      "fcp:puma",
      "fcp:puma_atgm",
      "fcp:marder1a3",
      "fcp:m2a2",
      "fcp:m2a2_busk",
      "fcp:m2a3",
      "fcp:m2a3_busk",
      "fcp:m6a2",
      "fcp:khrizantema",
      "fcp:bmp3",
      "fcp:bmp3_cage",
      "fcp:bmp3m",
      "fcp:brm3k",
      "fcp:bmp2d",
      "fcp:bmp2m",
      "fcp:bmp2md",
      "fcp:bmp2_noatgm",
      "fcp:btr82",
      "fcp:btr82at",
      "fcp:btr3e",
      "fcp:btr4mv1",
      "fcp:lav25",
      "fcp:lav25_mg",
      "fcp:stryker_m2",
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
      "fcp:stryker_mk19",
      "fcp:stryker_tow",
      "fcp:stryker_dragoon",
      "fcp:stryker_mortar",
      "fcp:btr80",
      "fcp:btr80_cope",
      "fcp:btr82_cope",
      "fcp:brdm2",
      "fcp:brdm2_kornet",
      "fcp:m113",
      "fcp:m113a2",
      "fcp:skif",
      "fcp:msta",
      "fcp:2s31",
      "fcp:m109",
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
   private static final Set<String> COMMANDER_CUPOLA_VEHICLES = Set.of("fcp:m113", "fcp:skif", "fcp:marder1a3");

   private static boolean isCupolaSeat(VehicleEntity ve, int seatIndex) {
      return COMMANDER_CUPOLA_VEHICLES.contains(EntityType.getKey(ve.getType()).toString()) && seatIndex == ve.computed().getTurretControllerIndex() + 1;
   }

   private static boolean isPeriscopeSeat(VehicleEntity ve, int seatIndex) {
      if (seatIndex <= 0 || seatIndex >= ve.computed().seats().size()) {
         return false;
      }

      if (seatIndex == ve.computed().getTurretControllerIndex()) {
         return false;
      }

      SeatInfo seat = (SeatInfo)ve.computed().seats().get(seatIndex);
      return seat.getMinYaw() == seat.getMaxYaw() && seat.getMinPitch() == seat.getMaxPitch() && ve.getGunData(seatIndex) == null;
   }

   @Override
   public void render(Gui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && !player.isSpectator() && !mc.options.hideGui) {
         if (mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            if (player.getVehicle() instanceof VehicleEntity ve) {
               int seatIndex = ve.getSeatIndex(player);
               boolean periscope = isPeriscopeSeat(ve, seatIndex) || isCupolaSeat(ve, seatIndex);
               String hud = ve.computed().getHudType();
               if (hud.equals("@Land") || periscope && hud.equals("@Empty")) {
                  if (!periscope) {
                     if (seatIndex != 0) {
                        return;
                     }

                     if (seatIndex == ve.computed().getTurretControllerIndex() && ve.getGunData(seatIndex) != null) {
                        return;
                     }

                     String vehicleId = EntityType.getKey(ve.getType()).toString();
                     if (!DRIVER_OVERLAY_VEHICLES.contains(vehicleId)) {
                        return;
                     }
                  }

                  int color = ve.getHudColor();
                  PoseStack poseStack = guiGraphics.pose();
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
                  RenderSystem.enableBlend();
                  RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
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
                     RenderHelper.preciseBlit(guiGraphics, DRIVER_FRAME, drawX, 0.0F, 10.0F, 0.0F, 0.0F, drawWidth, screenHeight, drawWidth, screenHeight);
                  } else {
                     float zoomedWidth = screenHeight * targetAspect;
                     float uOffset = (zoomedWidth - screenWidth) / 2.0F;
                     RenderHelper.preciseBlit(guiGraphics, DRIVER_FRAME, 0.0F, 0.0F, 10.0F, uOffset, 0.0F, screenWidth, screenHeight, zoomedWidth, screenHeight);
                  }

                  RenderSystem.enableDepthTest();
                  RenderSystem.depthMask(true);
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
                  guiGraphics.drawString(
                     mc.font,
                     Component.literal(FormatTool.format0D(ve.getAbsoluteSpeed() * 72.0, " KM/H")),
                     screenWidth / 2 + 160,
                     screenHeight / 2 - 48,
                     color,
                     false
                  );
                  int bodyHeal = (int)(100.0F - 100.0F * ve.getHealth() / ve.getMaxHealth());
                  guiGraphics.drawString(
                     mc.font,
                     Component.literal(FormatTool.format0D(100 - bodyHeal, "")),
                     screenWidth / 2 - 165,
                     screenHeight / 2 - 46,
                     MathTool.getGradientColor(color, 16711680, bodyHeal, 2),
                     false
                  );
                  if (GunnerSmoke.canFireSmoke(ve, player)) {
                     DecoyOverlayHelper.renderThirdPersonDecoyInfo(ve, guiGraphics, screenWidth / 2 - 165, screenHeight / 2 - 36, color);
                  }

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
                  int leftWheelHeal = (int)(100.0F - 100.0F * ve.getLeftWheelHealth() / ve.getWheelMaxHealth());
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics,
                     LEFT_WHEEL,
                     screenWidth / 2.0F + 96.0F,
                     screenHeight - 72.0F,
                     0.0F,
                     0.0F,
                     32.0F,
                     32.0F,
                     32.0F,
                     32.0F,
                     MathTool.getGradientColor(color, 16711680, leftWheelHeal, 2)
                  );
                  int rightWheelHeal = (int)(100.0F - 100.0F * ve.getRightWheelHealth() / ve.getWheelMaxHealth());
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics,
                     RIGHT_WHEEL,
                     screenWidth / 2.0F + 96.0F,
                     screenHeight - 72.0F,
                     0.0F,
                     0.0F,
                     32.0F,
                     32.0F,
                     32.0F,
                     32.0F,
                     MathTool.getGradientColor(color, 16711680, rightWheelHeal, 2)
                  );
                  int engineHeal = (int)(100.0F - 100.0F * ve.getMainEngineHealth() / ve.getEngineMaxHealth());
                  RenderHelper.preciseBlitWithColor(
                     guiGraphics,
                     ENGINE,
                     screenWidth / 2.0F + 96.0F,
                     screenHeight - 72.0F,
                     0.0F,
                     0.0F,
                     32.0F,
                     32.0F,
                     32.0F,
                     32.0F,
                     MathTool.getGradientColor(color, 16711680, engineHeal, 2)
                  );
                  poseStack.pushPose();
                  poseStack.rotateAround(
                     Axis.ZP.rotationDegrees(-Mth.lerp(partialTick, ve.getTurretYRotO(), ve.getTurretYRot())),
                     screenWidth / 2.0F + 112.0F,
                     screenHeight - 56.0F,
                     0.0F
                  );
                  int turretHeal = (int)(100.0F - 100.0F * ve.getTurretHealth() / ve.getTurretMaxHealth());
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
                  poseStack.popPose();
               }
            }
         }
      }
   }
}

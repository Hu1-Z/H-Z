package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.SonicSecuritySystemBlockEntity;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.models.SonicSecuritySystemModel;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class SonicSecuritySystemRenderer implements BlockEntityRenderer<SonicSecuritySystemBlockEntity> {
   private static final Quaternionf POSITIVE_X_180 = Axis.XP.rotationDegrees(180.0F);
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/block/sonic_security_system.png");
   private static final Component RECORDING_TEXT = Utils.localize("gui.securitycraft:sonic_security_system.recording");
   private static final Component LISTENING_TEXT = Utils.localize("gui.securitycraft:sonic_security_system.listening");
   private final SonicSecuritySystemModel model;

   public SonicSecuritySystemRenderer(Context ctx) {
      this.model = new SonicSecuritySystemModel(ctx.bakeLayer(ClientHandler.SONIC_SECURITY_SYSTEM_LOCATION));
   }

   public void render(SonicSecuritySystemBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffer, int packedLight, int packedOverlay) {
      boolean recording = be.isRecording();
      ClientHandler.DISGUISED_BLOCK_RENDER_DELEGATE.tryRenderDelegate(be, partialTicks, pose, buffer, packedLight, packedOverlay);
      pose.translate(0.5, 1.5, 0.5);
      if (recording || be.isListening() && !be.isShutDown()) {
         Minecraft mc = Minecraft.getInstance();
         Component text = recording ? RECORDING_TEXT : LISTENING_TEXT;
         float opacity = mc.options.getBackgroundOpacity(0.25F);
         int backgroundColor = (int)(opacity * 255.0F) << 24;
         float halfWidth = -mc.font.width(text) / 2;
         pose.pushPose();
         pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
         pose.scale(0.025F, -0.025F, 0.025F);
         Matrix4f positionMatrix = pose.last().pose();
         mc.font.drawInBatch(text, halfWidth, 0.0F, 553648127, false, positionMatrix, buffer, DisplayMode.SEE_THROUGH, backgroundColor, packedLight);
         mc.font.drawInBatch(text, halfWidth, 0.0F, -1, false, positionMatrix, buffer, DisplayMode.NORMAL, 0, packedLight);
         pose.popPose();
      }

      if (!be.isModuleEnabled(ModuleType.DISGUISE)) {
         pose.mulPose(POSITIVE_X_180);
         this.model.setRadarRotation(Mth.lerp(partialTicks, be.getOriginalRadarRotationDegrees(), be.getRadarRotationDegrees()));
         this.model.renderToBuffer(pose, buffer.getBuffer(RenderType.entitySolid(TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY, -1);
      }
   }
}

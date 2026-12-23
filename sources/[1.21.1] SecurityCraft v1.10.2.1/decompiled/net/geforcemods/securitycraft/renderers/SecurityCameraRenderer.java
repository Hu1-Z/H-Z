package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.blocks.SecurityCameraBlock;
import net.geforcemods.securitycraft.entity.camera.FrameFeedHandler;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.models.SecurityCameraModel;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;

public class SecurityCameraRenderer implements BlockEntityRenderer<SecurityCameraBlockEntity> {
   private static final Quaternionf POSITIVE_Y_180 = Axis.YP.rotationDegrees(180.0F);
   private static final Quaternionf POSITIVE_Y_90 = Axis.YP.rotationDegrees(90.0F);
   private static final Quaternionf NEGATIVE_Y_90 = Axis.YN.rotationDegrees(90.0F);
   private static final Quaternionf POSITIVE_X_180 = Axis.XP.rotationDegrees(180.0F);
   public static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/entity/security_camera/security_camera.png");
   private static final ResourceLocation BEING_VIEWED_TEXTURE = SecurityCraft.resLoc("textures/entity/security_camera/security_camera_viewing.png");
   private final SecurityCameraModel model;

   public SecurityCameraRenderer(Context ctx) {
      this.model = new SecurityCameraModel(ctx.bakeLayer(ClientHandler.SECURITY_CAMERA_LOCATION));
   }

   public void render(SecurityCameraBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffer, int packedLight, int packedOverlay) {
      if (!FrameFeedHandler.amIBeingCaptured(be)
         && (
            !PlayerUtils.isPlayerMountedOnCamera(Minecraft.getInstance().player)
               || !Minecraft.getInstance().cameraEntity.blockPosition().equals(be.getBlockPos())
         )) {
         ClientHandler.DISGUISED_BLOCK_RENDER_DELEGATE.tryRenderDelegate(be, partialTicks, pose, buffer, packedLight, packedOverlay);
         if (!be.isDown()) {
            if (!be.isModuleEnabled(ModuleType.DISGUISE)) {
               pose.translate(0.5, 1.5, 0.5);
               if (be.hasLevel()) {
                  BlockState state = be.getLevel().getBlockState(be.getBlockPos());
                  if (state.getBlock() == SCContent.SECURITY_CAMERA.get()) {
                     Direction side = (Direction)state.getValue(SecurityCameraBlock.FACING);
                     if (side == Direction.NORTH) {
                        pose.mulPose(POSITIVE_Y_180);
                     } else if (side == Direction.EAST) {
                        pose.mulPose(POSITIVE_Y_90);
                     } else if (side == Direction.WEST) {
                        pose.mulPose(NEGATIVE_Y_90);
                     }
                  }
               }

               pose.mulPose(POSITIVE_X_180);
               this.model.rotateCameraY((float)Mth.lerp(partialTicks, be.getOriginalCameraRotation(), be.getCameraRotation()));
               if (be.isShutDown()) {
                  this.model.rotateCameraX(0.9F);
               } else {
                  this.model.rotateCameraX((float) (Math.PI / 12));
               }

               ItemStack lens = be.getLensContainer().getItem(0);
               float r = 0.4392157F;
               float g = 1.0F;
               float b = 1.0F;
               if (lens.has(DataComponents.DYED_COLOR)) {
                  int color = ((DyedItemColor)lens.get(DataComponents.DYED_COLOR)).rgb();
                  r = (color >> 16 & 0xFF) / 255.0F;
                  g = (color >> 8 & 0xFF) / 255.0F;
                  b = (color & 0xFF) / 255.0F;
               } else {
                  this.model.cameraRotationPoint2.visible = false;
               }

               this.model
                  .renderToBuffer(
                     pose,
                     buffer.getBuffer(RenderType.entitySolid(be.getBlockState().getValue(SecurityCameraBlock.BEING_VIEWED) ? BEING_VIEWED_TEXTURE : TEXTURE)),
                     packedLight,
                     OverlayTexture.NO_OVERLAY,
                     ARGB32.colorFromFloat(1.0F, r, g, b)
                  );
               this.model.cameraRotationPoint2.visible = true;
            }
         }
      }
   }
}

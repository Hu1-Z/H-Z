package net.mehvahdjukaar.supplementaries.client.renderers.entities;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonTrajectoryRenderer;
import net.mehvahdjukaar.supplementaries.client.renderers.VertexModels;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.CannonBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.CannonBoatEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CannonBoatRenderer extends BoatRenderer {
   private final Map<WoodType, ResourceLocation> textures = WoodTypeRegistry.INSTANCE
      .getValues()
      .stream()
      .collect(ImmutableMap.toImmutableMap(e -> e, t -> Supplementaries.res("textures/entity/cannon_boat/" + t.getTexturePath() + ".png")));

   public CannonBoatRenderer(Context context) {
      super(context, false);
   }

   public ResourceLocation getTextureLocation(Boat entity) {
      WoodType woodType = ((CannonBoatEntity)entity).getWoodType();
      if (woodType.isVanilla()) {
         ResourceLocation res = super.getTextureLocation(entity);
         if (res != null) {
            return res;
         }
      }

      return this.textures.get(woodType);
   }

   public void render(Boat entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
      CannonBoatEntity boat = (CannonBoatEntity)entity;
      CannonBlockTile cannon = boat.getInternalCannon();
      BlockEntityRenderer<CannonBlockTile> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(cannon);
      if (renderer != null) {
         poseStack.pushPose();
         poseStack.translate(0.0F, 0.375F, 0.0F);
         poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
         float f = entity.getHurtTime() - partialTicks;
         float g = entity.getDamage() - partialTicks;
         if (g < 0.0F) {
            g = 0.0F;
         }

         if (f > 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(f) * f * g / 10.0F * entity.getHurtDir()));
         }

         poseStack.translate(0.0F, -0.375F, 0.0F);
         poseStack.pushPose();
         poseStack.translate(0.0F, 0.625F, 0.0F);
         poseStack.scale(4.0F, 4.0F, 4.0F);
         poseStack.mulPose(RotHlpr.Y180);
         ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
         itemRenderer.renderStatic(
            boat.getBannerItem(), ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), 0
         );
         poseStack.popPose();
         poseStack.pushPose();
         Vec3 offset = boat.getCannonOffset();
         poseStack.translate(offset.x, offset.y, offset.z);
         poseStack.mulPose(RotHlpr.Y180);
         CannonBlockTileRenderer.renderCannonModel(
            (CannonBlockTileRenderer)renderer, cannon, partialTicks, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY
         );
         CannonTrajectoryRenderer.render(cannon, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, partialTicks);
         poseStack.popPose();
         poseStack.popPose();
         if (this.entityRenderDispatcher.shouldRenderHitBoxes() || PlatHelper.isDev()) {
            poseStack.pushPose();
            Vec3 worldPos = boat.getInternalCannon().getGlobalPosition(1.0F);
            Vec3 boatPos = boat.position();
            poseStack.translate(-boatPos.x, -boatPos.y, -boatPos.z);
            poseStack.translate(worldPos.x, worldPos.y, worldPos.z);
            poseStack.translate(0.0, 0.5, 0.0);
            VertexModels.renderDebugLine(poseStack, buffer, -16733645, 0.0F, 1.0F, 0.0F);
            Quaternionf rot = cannon.getReferenceFrame().getRotation(1.0F);
            Vector3f v = rot.transform(new Vector3f(0.0F, 0.0F, 1.0F));
            VertexModels.renderDebugLine(poseStack, buffer, -5636045, v);
            poseStack.popPose();
         }
      }
   }
}

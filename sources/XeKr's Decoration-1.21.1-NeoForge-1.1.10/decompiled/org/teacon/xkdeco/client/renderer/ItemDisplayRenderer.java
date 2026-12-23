package org.teacon.xkdeco.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.teacon.xkdeco.blockentity.ItemDisplayBlockEntity;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public final class ItemDisplayRenderer implements BlockEntityRenderer<ItemDisplayBlockEntity> {
   private final ItemRenderer itemRenderer;
   private final RandomSource random = RandomSource.create();

   public ItemDisplayRenderer(Context context) {
      this.itemRenderer = Minecraft.getInstance().getItemRenderer();
   }

   public boolean shouldRender(ItemDisplayBlockEntity pBlockEntity, Vec3 pCameraPos) {
      return pBlockEntity.isProjector()
         ? Vec3.atCenterOf(pBlockEntity.getBlockPos()).closerThan(pCameraPos, Minecraft.getInstance().options.getEffectiveRenderDistance() * 16)
         : super.shouldRender(pBlockEntity, pCameraPos);
   }

   public AABB getRenderBoundingBox(ItemDisplayBlockEntity be) {
      return be.isProjector()
         ? AABB.ofSize(Vec3.atBottomCenterOf(be.getBlockPos().above(9)), 16.0, 16.0, 16.0)
         : AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(be.getBlockPos().above()));
   }

   public void render(
      ItemDisplayBlockEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBufferSource, int pPackedLight, int pPackedOverlay
   ) {
      ItemStack itemstack = pBlockEntity.getFirstItem();
      if (!itemstack.isEmpty()) {
         int speed = 1;
         BlockPos pos = pBlockEntity.getBlockPos();
         float spin = pBlockEntity.getSpin();
         if (!pBlockEntity.hasFixedSpin()) {
            spin += pPartialTick;
         }

         spin *= 0.05F;
         this.random.setSeed(itemstack.isEmpty() ? 187L : Item.getId(itemstack.getItem()) + itemstack.getDamageValue());
         pPoseStack.pushPose();
         BakedModel bakedmodel = this.itemRenderer.getModel(itemstack, pBlockEntity.getLevel(), null, speed);
         boolean gui3d = bakedmodel.isGui3d();
         int amount = this.getRenderAmount(itemstack);
         float modelScale = bakedmodel.getTransforms().getTransform(ItemDisplayContext.GROUND).scale.y();
         pPoseStack.translate(0.5, 1.1F + 0.25 * modelScale * (pBlockEntity.isProjector() ? 24 : 1), 0.5);
         pPoseStack.mulPose(Axis.YP.rotation(spin));
         if (pBlockEntity.isProjector()) {
            pPoseStack.scale(16.0F, 16.0F, 16.0F);
         }

         if (!gui3d) {
            pPoseStack.translate(-0.0F * (amount - 1) * 0.5F, -0.0F * (amount - 1) * 0.5F, -0.09375F * (amount - 1) * 0.5F);
         }

         for (int k = 0; k < amount; k++) {
            pPoseStack.pushPose();
            if (k > 0) {
               if (gui3d) {
                  pPoseStack.translate(
                     (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F,
                     (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F,
                     (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F
                  );
               } else {
                  pPoseStack.translate((this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F, (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F, 0.0);
               }
            }

            Level level = Objects.requireNonNull(pBlockEntity.getLevel());
            BlockPos above = pos.above();
            int packedLight = LightTexture.pack(level.getBrightness(LightLayer.BLOCK, above), level.getBrightness(LightLayer.SKY, above));
            this.itemRenderer
               .render(itemstack, ItemDisplayContext.GROUND, false, pPoseStack, pBufferSource, packedLight, OverlayTexture.NO_OVERLAY, bakedmodel);
            pPoseStack.popPose();
            if (!gui3d) {
               pPoseStack.translate(0.0, 0.0, 0.09375);
            }
         }

         pPoseStack.popPose();
      }
   }

   private int getRenderAmount(ItemStack pStack) {
      int i = 1;
      if (pStack.getCount() > 48) {
         i = 5;
      } else if (pStack.getCount() > 32) {
         i = 4;
      } else if (pStack.getCount() > 16) {
         i = 3;
      } else if (pStack.getCount() > 1) {
         i = 2;
      }

      return i;
   }
}

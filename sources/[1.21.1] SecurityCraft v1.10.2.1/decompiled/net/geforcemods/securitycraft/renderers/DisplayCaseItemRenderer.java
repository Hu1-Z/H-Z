package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.DisplayCaseBlockEntity;
import net.geforcemods.securitycraft.blockentities.GlowDisplayCaseBlockEntity;
import net.geforcemods.securitycraft.blocks.DisplayCaseBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DisplayCaseItemRenderer extends BlockEntityWithoutLevelRenderer {
   private DisplayCaseBlockEntity dummyBe;
   private DisplayCaseRenderer dummyRenderer = null;
   private final boolean glowing;

   public DisplayCaseItemRenderer(boolean glowing) {
      super(null, null);
      this.glowing = glowing;
   }

   public void onResourceManagerReload(ResourceManager resourceManager) {
      this.dummyRenderer = null;
      this.dummyBe = null;
   }

   public void renderByItem(
      ItemStack stack, ItemDisplayContext displayContext, PoseStack pose, MultiBufferSource buffer, int combinedLight, int combinedOverlay
   ) {
      if (this.dummyRenderer == null) {
         Minecraft mc = Minecraft.getInstance();
         this.dummyRenderer = new DisplayCaseRenderer(
            new Context(
               mc.getBlockEntityRenderDispatcher(), mc.getBlockRenderer(), mc.getItemRenderer(), mc.getEntityRenderDispatcher(), mc.getEntityModels(), mc.font
            ),
            this.glowing
         );
      }

      if (this.dummyBe == null) {
         if (this.glowing) {
            this.dummyBe = new GlowDisplayCaseBlockEntity(BlockPos.ZERO, ((DisplayCaseBlock)SCContent.GLOW_DISPLAY_CASE.get()).defaultBlockState());
         } else {
            this.dummyBe = new DisplayCaseBlockEntity(BlockPos.ZERO, ((DisplayCaseBlock)SCContent.DISPLAY_CASE.get()).defaultBlockState());
         }
      }

      this.dummyRenderer.render(this.dummyBe, 0.0F, pose, buffer, combinedLight, combinedOverlay);
   }
}

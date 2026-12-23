package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.item.gun.GunItem
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object ItemRendererFixOverlay : CommonOverlay("item_renderer_fix") {
   public override fun RenderContext.render() {
      val stack: ItemStack = `$this$render`.player.getMainHandItem()
      if (stack.getItem() is GunItem) {
         `$this$render`.guiGraphics.pose().pushPose()
         `$this$render`.guiGraphics.pose().translate(-1145.0F, 0.0F, 0.0F)
         `$this$render`.mc
            .gameRenderer
            .itemInHandRenderer
            .renderItem(
               `$this$render`.player as LivingEntity,
               stack,
               ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
               false,
               `$this$render`.guiGraphics.pose(),
               `$this$render`.guiGraphics.bufferSource() as MultiBufferSource,
               0
            )
            `$this$render`.guiGraphics.pose().popPose()
      }
   }
}

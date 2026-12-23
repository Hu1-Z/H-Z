package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpRocketEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object SodayoRocketInfoOverlay : CommonOverlay("sodayo_rocket_info") {
   private final val AP: ItemStack by LazyKt.lazy({ 
      ItemStack(ModItems.MEDIUM_ROCKET_AP.get() as ItemLike)
   })
      private final get() {
         return AP$delegate.getValue() as ItemStack
      }


   private final val HE: ItemStack by LazyKt.lazy({ 
      ItemStack(ModItems.MEDIUM_ROCKET_HE.get() as ItemLike)
   })
      private final get() {
         return HE$delegate.getValue() as ItemStack
      }


   private final val CM: ItemStack by LazyKt.lazy({ 
      ItemStack(ModItems.MEDIUM_ROCKET_CM.get() as ItemLike)
   })
      private final get() {
         return CM$delegate.getValue() as ItemStack
      }


   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      val i: Entity = OverlayTraceHandler.playerReachEntity
      val var10000: SodayoPickUpRocketEntity = OverlayTraceHandler.playerReachEntity as? SodayoPickUpRocketEntity
      if ((OverlayTraceHandler.playerReachEntity as? SodayoPickUpRocketEntity) != null) {
         val lookingEntity: SodayoPickUpRocketEntity = var10000
         val items: java.util.List = var10000.getEntityData().get(SodayoPickUpRocketEntity.LOADED_AMMO) as java.util.List
         var var15: Int = 0

         for (var6 in var10000.barrelObbs.size()..var15) {
            if (OBB.Companion.getLookingObb(`$this$render`.player as Player, `$this$render`.player.entityInteractionRange()) === lookingEntity.barrelObbs
               .get(var15)) {
               var var18: ItemStack
               when ((items.get(var15) as java.lang.Number).intValue()) {
                  0 -> var18 = this.AP
                  1 -> var18 = this.HE
                  2 -> var18 = this.CM
                  else -> var18 = ItemStack.EMPTY
               }

               val point: Vec3 = VectorToolKt.worldToScreen(OBB.Companion.vector3dToVec3(lookingEntity.barrelObbs.get(var15).center))
               poseStack.pushPose()
               val x: Float = (float)point.x
               val y: Float = (float)point.y
               var component: Component = var18.getHoverName()
               if (var18.isEmpty()) {
                  component = Component.translatable("tips.superbwarfare.barrel_empty") as Component
                  poseStack.translate(x - (float)Minecraft.getInstance().font.width(component as FormattedText) / 2.0F, y, 0.0F)
                  `$this$render`.guiGraphics.drawString(Minecraft.getInstance().font, component, 0, 0, -1, false)
               } else {
                  val var17: Int = Minecraft.getInstance().font.width(component as FormattedText) + 20
                  poseStack.pushPose()
                  poseStack.translate(x - (float)var17 / 2.0F, y, 0.0F)
                  `$this$render`.guiGraphics.renderFakeItem(var18, 0, 0)
                  poseStack.translate(20.0F, 4.0F, 0.0F)
                  `$this$render`.guiGraphics.drawString(Minecraft.getInstance().font, component, 0, 0, -1, false)
               }

               poseStack.popPose()
            }
         }
      }
   }
}

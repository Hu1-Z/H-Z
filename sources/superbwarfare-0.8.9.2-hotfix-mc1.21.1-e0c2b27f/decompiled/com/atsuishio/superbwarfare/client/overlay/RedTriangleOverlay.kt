package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object RedTriangleOverlay : CommonOverlay("red_triangle") {
   private final val TRIANGLE: ResourceLocation = Mod.Companion.loc("textures/overlay/rpg/red_triangle.png")

   public override fun shouldRender(): Boolean {
      return !MiscConfig.HIDE_COMBAT_HUD.get() as java.lang.Boolean && super.shouldRender()
   }

   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      val vehicle: Entity = `$this$render`.player.getVehicle()
      if (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.player as LivingEntity)) {
         val stack: ItemStack = `$this$render`.player.getMainHandItem()
         if (stack.is(ModItems.RPG.get() as Item)) {
            val var10000: GunData.Companion = GunData.Companion
            if (GunData.Companion.from$default(var10000, stack, null, 2, null).selectedAmmoType.get() == 0) {
               val var12: Entity = SeekTool.seekLivingEntity(`$this$render`.player as Entity, 128.0, 6.0)
               if (var12 == null) {
                  return
               }

               val distance: Double = var12.position().distanceTo(`$this$render`.cameraPos)
               val point: Vec3 = VectorToolKt.worldToScreen(
                  Vec3(
                     Mth.lerp((double)`$this$render`.deltaTracker.getGameTimeDeltaPartialTick(true), var12.xo, var12.getX()),
                     Mth.lerp(
                        (double)`$this$render`.deltaTracker.getGameTimeDeltaPartialTick(true),
                        var12.yo + (double)var12.getEyeHeight() + 0.5 + 0.07 * distance,
                        var12.getEyeY() + 0.5 + 0.07 * distance
                     ),
                     Mth.lerp((double)`$this$render`.deltaTracker.getGameTimeDeltaPartialTick(true), var12.zo, var12.getZ())
                  )
               )
               poseStack.pushPose()
               val x: Float = (float)point.x
               val y: Float = (float)point.y
               RenderHelper.preciseBlit(`$this$render`.guiGraphics, TRIANGLE, x - (float)4, y - (float)4, 8.0F, 8.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F)
               RenderSystem.depthMask(true)
               RenderSystem.defaultBlendFunc()
               RenderSystem.enableDepthTest()
               RenderSystem.disableBlend()
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               poseStack.popPose()
            }
         }
      }
   }
}

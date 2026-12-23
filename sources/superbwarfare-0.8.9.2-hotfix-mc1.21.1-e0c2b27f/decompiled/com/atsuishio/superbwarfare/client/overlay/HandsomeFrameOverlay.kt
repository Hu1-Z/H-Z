package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object HandsomeFrameOverlay : CommonOverlay("handsome_frame") {
   private final val FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame.png")
   private final val FRAME_WEAK: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_weak.png")
   private final val FRAME_TARGET: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_target_triangle.png")
   private final val FRAME_LOCK: ResourceLocation = Mod.Companion.loc("textures/overlay/frame/frame_lock.png")

   public override fun RenderContext.render() {
      val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
      val stack: ItemStack = `$this$render`.player.getMainHandItem()
      if (!ClientEventHandler.isEditing) {
         val vehicle: Entity = `$this$render`.player.getVehicle()
         if (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.player as LivingEntity)) {
            if (stack.getItem() is GunItem && `$this$render`.isFirstPerson) {
               val var10000: GunData.Companion = GunData.Companion
               val level: Int = GunData.Companion.from$default(var10000, stack, null, 2, null).perk.getLevel(ModPerks.INSTANCE.INTELLIGENT_CHIP)
               if (level == 0) {
                  return
               }

               RenderSystem.disableDepthTest()
               RenderSystem.depthMask(false)
               RenderSystem.enableBlend()
               RenderSystem.setShader({ 
                  GameRenderer.getPositionTexShader()
               })
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
               val allEntities: java.util.List = SeekTool.seekLivingEntitiesThroughWall(`$this$render`.player as Entity, (double)(32 + 8 * (level - 1)), 30.0)
               val visibleEntities: java.util.List = SeekTool.seekLivingEntities(`$this$render`.player as Entity, (double)(32 + 8 * (level - 1)), 30.0)
               val nearestEntity: Entity = SeekTool.seekLivingEntity(`$this$render`.player as Entity, (double)(32 + 8 * (level - 1)), 30.0)
               val targetEntity: Entity = ClientEventHandler.lockedEntity

               for (e in allEntities) {
                  val point: Vec3 = VectorToolKt.worldToScreen(
                     Vec3(
                        Mth.lerp((double)`$this$render`.deltaTracker.getGameTimeDeltaPartialTick(true), e.xo, e.getX()),
                        Mth.lerp((double)`$this$render`.deltaTracker.getGameTimeDeltaPartialTick(true), e.yo + (double)e.getEyeHeight(), e.getEyeY()),
                        Mth.lerp((double)`$this$render`.deltaTracker.getGameTimeDeltaPartialTick(true), e.zo, e.getZ())
                     )
                  )
                  val lockOn: Boolean = e === targetEntity
                  val isNearestEntity: Boolean = e === nearestEntity
                  poseStack.pushPose()
                  val x: Float = (float)point.x
                  val y: Float = (float)point.y
                  val icon: ResourceLocation = if (lockOn)
                     FRAME_LOCK
                     else
                     (if (visibleEntities.contains(e)) (if (isNearestEntity) FRAME_TARGET else FRAME) else FRAME_WEAK)
                     RenderHelper.preciseBlit(
                     `$this$render`.guiGraphics, icon, x - (float)12, y - (float)12, 24.0F, 24.0F, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F
                  )
                  poseStack.popPose()
               }
            }
         }
      }
   }
}

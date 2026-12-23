package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import com.atsuishio.superbwarfare.client.animation.AnimationCurves
import com.atsuishio.superbwarfare.client.animation.AnimationTimer
import com.atsuishio.superbwarfare.client.animation.ValueAnimator
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModAttachments
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.ammo.AmmoSupplierItem
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import kotlin.jvm.internal.Intrinsics
import kotlin.math.MathKt
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.network.chat.Component
import net.minecraft.util.FastColor.ARGB32
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object AmmoCountOverlay : CommonOverlay("ammo_count") {
   private final val ammoInfoTimer: AnimationTimer =
      AnimationTimer(500L, 2000L).forwardAnimation(AnimationCurves.EASE_OUT_EXPO).backwardAnimation(AnimationCurves.EASE_IN_EXPO)
      private final val ammoBoxTimer: AnimationTimer =
      AnimationTimer(500L, 0L, 2, null).forwardAnimation(AnimationCurves.EASE_OUT_EXPO).backwardAnimation(AnimationCurves.EASE_IN_EXPO)
      private final val ammoCountAnimators: Array<ValueAnimator<Int?>>
   private final val ammoBoxAnimators: Array<ValueAnimator<Int>>

   public override fun RenderContext.render() {
      var startRenderingAmmoInfo: Boolean = false
      var isAmmoBox: Boolean = false
      val currentTime: Long = System.currentTimeMillis()
      val stack: ItemStack = `$this$render`.player.getMainHandItem()
      val vehicle: Entity = `$this$render`.player.getVehicle()
      if ((stack.getItem() is AmmoSupplierItem || stack.getItem() === ModItems.AMMO_BOX.get())
         && (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.player as LivingEntity))) {
         startRenderingAmmoInfo = ammoInfoTimer.getProgress(currentTime) == 0.0F
         ammoInfoTimer.forward(currentTime)
         if (stack.getItem() === ModItems.AMMO_BOX.get()) {
            isAmmoBox = true
            ammoBoxTimer.forward(currentTime)
         } else {
            ammoBoxTimer.backward(currentTime)
         }
      } else {
         ammoInfoTimer.backward(currentTime)
         ammoBoxTimer.backward(currentTime)
      }

      if (ammoInfoTimer.isForward || !ammoInfoTimer.finished(currentTime)) {
         val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
         poseStack.pushPose()
         val ammoX: Float = ammoInfoTimer.lerp((float)(`$this$render`.w + 120), (float)`$this$render`.w / (float)2 + (float)40, currentTime)
         val fontHeight: Int = 15
         var yOffset: Float = (-`$this$render`.h - AmmoCountOverlay.EntriesMappings.entries$0.size() * 15) / 2.0F
         val cap: PlayerVariable = `$this$render`.player.getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable
         val font: Font = Minecraft.getInstance().font

         for (type in AmmoCountOverlay.EntriesMappings.entries$0) {
            val index: Int = type.ordinal()
            val ammoCount: Int = type.get(cap)
            val animator: ValueAnimator = ammoCountAnimators[index]
            val boxAnimator: ValueAnimator = ammoBoxAnimators[index]
            var boxAmmoCount: Int = ammoBoxAnimators[index].newValue().intValue()
            var boxAmmoSelected: Boolean = false
            if (isAmmoBox) {
               val ammoAdd: Ammo = ammoBoxData.type
               boxAmmoCount = type.get(stack)
               if (ammoAdd != null && ammoAdd != type) {
                  boxAnimator.reset(boxAmmoCount)
               } else {
                  boxAnimator.forward(currentTime)
                  boxAmmoSelected = true
               }
            }

            if (startRenderingAmmoInfo) {
               animator.reset(ammoCount)
               animator.endForward(currentTime)
               if (isAmmoBox) {
                  boxAnimator.reset(type.get(stack))
                  boxAnimator.endForward(currentTime)
               }
            }

            var var10001: Any = animator.oldValue()
val var30: Int = Intrinsics.compare(ammoCount, (var10001 as java.lang.Number).intValue())
animator.compareAndUpdate(ammoCount, { 
   `$animator`.beginForward(`$currentTime`)
})
val progress: Float = animator.getProgress(currentTime)
var10001 = animator.oldValue()
val ammoCountStr: java.lang.String = java.lang.String.valueOf(
   MathKt.roundToInt(animator.lerp((float)(var10001 as java.lang.Number).intValue(), (float)ammoCount, currentTime))
)
var var32: Int
            when (var30) {
               -1 -> var32 = -65536
               0 -> var32 = -1
               1 -> var32 = -16711936
               else -> var32 = -1
            }

            val fontColor: Int = ARGB32.lerp(progress, var32, -1)
RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, ammoInfoTimer.lerp(0.0F, 1.0F, currentTime))
`$this$render`.guiGraphics.drawString(font, ammoCountStr, ammoX + (float)(30 - font.width(ammoCountStr)), (float)`$this$render`.h + yOffset, fontColor, true)
`$this$render`.guiGraphics
   .drawString(font, Component.translatable(type.translationKey).getString(), ammoX + (float)35, (float)`$this$render`.h + yOffset, fontColor, true)
   RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, ammoBoxTimer.lerp(0.0F, 1.0F, currentTime))
val ammoBoxX: Float = ammoBoxTimer.lerp(-30.0F, (float)`$this$render`.w / (float)2, currentTime)
val ammoBoxAdd: Int = Intrinsics.compare(boxAmmoCount, (boxAnimator.oldValue() as java.lang.Number).intValue())
boxAnimator.compareAndUpdate(boxAmmoCount, { 
   `$boxAnimator`.beginForward(`$currentTime`)
})
val targetColor: Int = if (boxAmmoSelected) -256 else -1
val var10000: Float = boxAnimator.getProgress(currentTime)
            when (ammoBoxAdd) {
               -1 -> var32 = -65536
               0 -> var32 = targetColor
               1 -> var32 = -16711936
               else -> var32 = targetColor
            }

            `$this$render`.guiGraphics
               .drawString(
                  Minecraft.getInstance().font,
                  java.lang.String.valueOf(
                     MathKt.roundToInt(boxAnimator.lerp((float)(boxAnimator.oldValue() as java.lang.Number).intValue(), (float)boxAmmoCount, currentTime))
                  ),
                  ammoBoxX - (float)70,
                  (float)`$this$render`.h + yOffset,
                  ARGB32.lerp(var10000, var32, targetColor),
                  true
               )
               yOffset += fontHeight
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
         poseStack.popPose()
      }
   }
}

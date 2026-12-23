package com.atsuishio.superbwarfare.client.model.item

import com.atsuishio.superbwarfare.client.animation.AnimationHelper
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.item.gun.launcher.SuperStarShooterItem
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.item.ItemStack
import software.bernie.geckolib.animation.AnimationProcessor
import software.bernie.geckolib.animation.AnimationState
import software.bernie.geckolib.cache.object.GeoBone

public class SuperStarShooterItemModel : CustomGunModel<SuperStarShooterItem> {
   public open fun setCustomAnimations(animatable: SuperStarShooterItem, instanceId: Long, animationState: AnimationState<SuperStarShooterItem>) {
      val var10000: LocalPlayer = Minecraft.getInstance().player
      if (var10000 != null) {
         val stack: ItemStack = var10000.getMainHandItem()
         if (!this.shouldCancelRender(stack, animationState)) {
            val gun: GeoBone = this.getAnimationProcessor().getBone("bone")
            val fireRoot: GeoBone = this.getAnimationProcessor().getBone("fireRoot")
            val zt: Double = ClientEventHandler.zoomTime
            val zp: Double = ClientEventHandler.zoomPos
            val zpz: Double = ClientEventHandler.zoomPosZ
            gun.setPosX(-0.046F * (float)ClientEventHandler.zoomPos)
            gun.setPosY(4.1F * (float)zp - (float)((double)0.2F * zpz))
            gun.setPosZ(8.0F * (float)zp + (float)((double)0.5F * zpz))
            gun.setScaleZ(1.0F - 0.5F * (float)zp)
            ClientEventHandler.handleShootAnimation(fireRoot, 1.25F, 2.0F, 3.0F, 0.5F, 0.3F, 0.1F, 0.4F, 0.55F)
            CrossHairOverlay.gunRot = fireRoot.getRotZ()
            val var19: AnimationProcessor = this.getAnimationProcessor()
            ClientEventHandler.gunRootMove(var19, 0.0F, 0.0F, 0.0F, false)
            val camera: GeoBone = this.getAnimationProcessor().getBone("camera")
            val main: GeoBone = this.getAnimationProcessor().getBone("0")
            val numR: Float = (float)(1 - 0.82 * zt)
            val numP: Float = (float)(1 - 0.78 * zt)
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP)
            ClientEventHandler.handleReloadShake(
               (double)((180.0F / (float)Math.PI) * camera.getRotX()),
               (double)((180.0F / (float)Math.PI) * camera.getRotY()),
               (double)((180.0F / (float)Math.PI) * camera.getRotZ())
            )
         }
      }
   }
}

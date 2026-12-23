package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.entity.projectile.SmokeDecoyEntity
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.resources.ResourceLocation

public class SmokeDecoyEntityRenderer(pContext: Context) : EntityRenderer(pContext) {
   public open fun getTextureLocation(flareDecoy: SmokeDecoyEntity): ResourceLocation {
      return TEXTURE
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}

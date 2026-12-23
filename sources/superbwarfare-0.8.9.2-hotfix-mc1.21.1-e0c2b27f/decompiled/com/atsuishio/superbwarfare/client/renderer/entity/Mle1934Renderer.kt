package com.atsuishio.superbwarfare.client.renderer.entity

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context

public class Mle1934Renderer(manager: Context) : BasicArtilleryRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }
}

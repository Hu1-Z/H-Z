package com.atsuishio.superbwarfare.client.renderer.entity

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context

public class Bl132Renderer(manager: Context) : BasicArtilleryRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }
}

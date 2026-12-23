package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.Mod
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat.Mode
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.client.event.RegisterShadersEvent

@OnlyIn(Dist.CLIENT)
public object ModParticleRenderTypes {
   private final var softParticleShader: ShaderInstance?

   public final val PARTICLE_SHEET_SOFT_TRANSLUCENT: ParticleRenderType = object : ParticleRenderType {
      public open fun begin(builder: Tesselator, textureManager: TextureManager): BufferBuilder {
         val shader: ShaderInstance = ModParticleRenderTypes.softParticleShader
         if (shader != null) {
            RenderSystem.setShader({ 
               `$shader`
            })
         }

         RenderSystem.enableBlend()
         RenderSystem.defaultBlendFunc()
         RenderSystem.depthMask(false)
         RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES)
         val var10000: BufferBuilder = builder.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE)
         return var10000
      }

      public override fun toString(): String {
         return "PARTICLE_SHEET_SOFT_TRANSLUCENT"
      }
   } as ParticleRenderType

   public fun onRegisterShaders(event: RegisterShadersEvent) {
      event.registerShader(
         ShaderInstance(event.getResourceProvider(), Mod.Companion.loc("rendertype_particle_soft"), DefaultVertexFormat.PARTICLE), { shader: ShaderInstance ->
            softParticleShader = shader
         }
      )
   }
}

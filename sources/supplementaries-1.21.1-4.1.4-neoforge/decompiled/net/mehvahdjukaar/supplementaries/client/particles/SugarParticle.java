package net.mehvahdjukaar.supplementaries.client.particles;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;

public class SugarParticle extends TerrainParticle {
   public static final ParticleRenderType TERRAIN_SHEET_OPAQUE = new ParticleRenderType() {
      public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.depthMask(true);
         RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
         return tesselator.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
      }

      @Override
      public String toString() {
         return "TERRAIN_SHEET_OPAQUE";
      }
   };

   public SugarParticle(ClientLevel clientLevel, double x, double y, double z, double speedX, double speedY, double speedZ) {
      super(clientLevel, x, y, z, speedX, speedY, speedZ, ModRegistry.SUGAR_CUBE.get().defaultBlockState());
      this.lifetime = (int)(40.0F / (this.random.nextFloat() * 0.7F + 0.3F));
      this.setColor(1.0F, 1.0F, 1.0F);
      this.xd *= 0.6;
      this.zd *= 0.6;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
      FluidState fluid = this.level.getFluidState(pos);
      boolean wasTouchingWater = fluid.is(FluidTags.WATER);
      if (wasTouchingWater && Math.abs(this.y - pos.getY() - fluid.getOwnHeight()) < 0.01 && this.level.getFluidState(pos.above()).isEmpty()) {
         this.gravity = 0.0F;
         this.yd = 0.0;
      } else {
         this.gravity = wasTouchingWater ? -0.05F : 1.0F;
      }

      super.tick();
      if (this.gravity != 0.0F) {
         BlockPos pos2 = BlockPos.containing(this.x, this.y, this.z);
         FluidState fluid2 = this.level.getFluidState(pos2);
         boolean isTouchingWater = fluid2.is(FluidTags.WATER);
         if (wasTouchingWater && !isTouchingWater) {
            this.setPos(this.x, pos.getY() + fluid.getHeight(this.level, pos) - 0.005, this.z);
            this.gravity = 0.0F;
         }

         if (!wasTouchingWater && isTouchingWater) {
            this.setPos(this.x, pos2.getY() + fluid2.getHeight(this.level, pos2) - 0.005, this.z);
            this.gravity = 0.0F;
         }
      }
   }

   public ParticleRenderType getRenderType() {
      return TERRAIN_SHEET_OPAQUE;
   }

   public static class Factory implements ParticleProvider<SimpleParticleType> {
      public Factory(SpriteSet set) {
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new SugarParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
      }
   }
}

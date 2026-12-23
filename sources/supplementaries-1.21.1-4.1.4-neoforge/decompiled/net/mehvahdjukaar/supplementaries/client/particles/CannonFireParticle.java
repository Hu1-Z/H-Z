package net.mehvahdjukaar.supplementaries.client.particles;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class CannonFireParticle extends TextureSheetParticle {
   private final SpriteSet ringSprites;
   private final SpriteSet boomSprites;
   private final double yaw;
   private final double pitch;
   private TextureAtlasSprite boomSprite;

   private CannonFireParticle(
      ClientLevel world,
      double x,
      double y,
      double z,
      double pitch,
      double yaw,
      SpriteSet ringSprites,
      SpriteSet boomSprites,
      float size,
      double xSpeed,
      double ySpeed,
      double zSpeed
   ) {
      super(world, x, y, z, xSpeed, ySpeed, zSpeed);
      this.setParticleSpeed(xSpeed, ySpeed, zSpeed);
      this.pitch = pitch;
      this.yaw = yaw;
      this.ringSprites = ringSprites;
      this.boomSprites = boomSprites;
      this.lifetime = 5;
      this.hasPhysics = false;
      this.quadSize = 1.25F * size;
      this.friction = 0.96F;
      this.setSpriteFromAge(ringSprites);
   }

   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.ringSprites);
   }

   public void setSpriteFromAge(SpriteSet sprite) {
      if (!this.removed) {
         this.setSprite(sprite.get(this.age, this.lifetime));
         this.boomSprite = this.boomSprites.get(this.age, this.lifetime);
      }
   }

   public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
      Vec3 vec3 = renderInfo.getPosition();
      float px = (float)(Mth.lerp(partialTicks, this.xo, this.x) - vec3.x());
      float py = (float)(Mth.lerp(partialTicks, this.yo, this.y) - vec3.y());
      float pz = (float)(Mth.lerp(partialTicks, this.zo, this.z) - vec3.z());
      Quaternionf quaternionf = new Quaternionf();
      quaternionf.rotateY((float)this.yaw);
      quaternionf.rotateX((float)this.pitch);
      float scale = this.getQuadSize(partialTicks);
      Matrix4f mat = new Matrix4f();
      mat.translate(px, py, pz);
      mat.scale(scale, scale, scale);
      mat.rotate(quaternionf);
      float u0 = this.getU0();
      float u1 = this.getU1();
      float v0 = this.getV0();
      float v1 = this.getV1();
      int light = this.getLightColor(partialTicks);
      this.drawDoubleQuad(buffer, mat, 1.0F, 0.0F, u0, u1, v0, v1, light);
      mat.translate(0.0F, 0.0F, 0.25F);
      mat.rotate(RotHlpr.Y90);
      float U0 = this.boomSprite.getU0();
      float U1 = this.boomSprite.getU1();
      float V0 = this.boomSprite.getV0();
      float V1 = this.boomSprite.getV1();
      int i = (int)Math.min(4.0F, (float)this.age / this.lifetime * 5.0F) + 1;
      float d = i / 16.0F;
      float s = 0.25F;

      for (int j = 0; j < 4; j++) {
         mat.rotate(RotHlpr.X90);
         this.drawDoubleQuad(buffer, mat, s, d, U0, U1, V0, V1, light);
      }
   }

   private void drawDoubleQuad(VertexConsumer buffer, Matrix4f mat, float w, float o, float u0, float u1, float v0, float v1, int light) {
      int lU = VertexUtil.lightU(light);
      int lV = VertexUtil.lightV(light);
      buffer.addVertex(mat, -w, -w, o).setUv(u1, v1).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setUv2(lU, lV);
      buffer.addVertex(mat, -w, w, o).setUv(u1, v0).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setUv2(lU, lV);
      buffer.addVertex(mat, w, w, o).setUv(u0, v0).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setUv2(lU, lV);
      buffer.addVertex(mat, w, -w, o).setUv(u0, v1).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setUv2(lU, lV);
      buffer.addVertex(mat, w, -w, o).setUv(u0, v1).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setUv2(lU, lV);
      buffer.addVertex(mat, w, w, o).setUv(u0, v0).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setUv2(lU, lV);
      buffer.addVertex(mat, -w, w, o).setUv(u1, v0).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setUv2(lU, lV);
      buffer.addVertex(mat, -w, -w, o).setUv(u1, v1).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setUv2(lU, lV);
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_LIT;
   }

   public static class Factory implements ParticleProvider<CannonFireParticle.Options> {
      private final SpriteSet sprites;
      private final Supplier<SpriteSet> sprites2 = Suppliers.memoize(
         () -> {
            TextureAtlas atlas = (TextureAtlas)Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
            return new CannonFireParticle.SimpleSpriteSet(
               List.of(
                  atlas.getSprite(Supplementaries.res("cannon_bang_00")),
                  atlas.getSprite(Supplementaries.res("cannon_bang_01")),
                  atlas.getSprite(Supplementaries.res("cannon_bang_02")),
                  atlas.getSprite(Supplementaries.res("cannon_bang_03")),
                  atlas.getSprite(Supplementaries.res("cannon_bang_04")),
                  atlas.getSprite(Supplementaries.res("empty"))
               )
            );
         }
      );

      public Factory(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      @Nullable
      public Particle createParticle(
         CannonFireParticle.Options type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
      ) {
         float pitch = type.pitch();
         float yaw = type.yaw();
         return new CannonFireParticle(
            level,
            x,
            y,
            z,
            pitch * (float) (Math.PI / 180.0),
            -yaw * (float) (Math.PI / 180.0),
            this.sprites,
            this.sprites2.get(),
            type.size(),
            xSpeed,
            ySpeed,
            zSpeed
         );
      }
   }

   public record Options(float pitch, float yaw, float size) implements ParticleOptions {
      public static final MapCodec<CannonFireParticle.Options> CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               Codec.FLOAT.fieldOf("pitch").forGetter(CannonFireParticle.Options::pitch),
               Codec.FLOAT.fieldOf("yaw").forGetter(CannonFireParticle.Options::yaw),
               Codec.FLOAT.fieldOf("size").forGetter(CannonFireParticle.Options::size)
            )
            .apply(instance, CannonFireParticle.Options::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, CannonFireParticle.Options> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.FLOAT,
         CannonFireParticle.Options::pitch,
         ByteBufCodecs.FLOAT,
         CannonFireParticle.Options::yaw,
         ByteBufCodecs.FLOAT,
         CannonFireParticle.Options::size,
         CannonFireParticle.Options::new
      );

      public ParticleType<?> getType() {
         return ModParticles.CANNON_FIRE_PARTICLE.get();
      }
   }

   record SimpleSpriteSet(List<TextureAtlasSprite> sprites) implements SpriteSet {
      public TextureAtlasSprite get(int age, int lifetime) {
         return this.sprites.get((this.sprites.size() - 1) * age / lifetime);
      }

      public TextureAtlasSprite get(RandomSource random) {
         return this.sprites.get(random.nextInt(this.sprites.size()));
      }
   }
}

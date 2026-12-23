package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class LineSparkParticle extends TextureSheetParticle {
   private final SpriteSet spriteSet;
   private float length;
   private float width;
   private final float initialLength;
   private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);

   public LineSparkParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, SpriteSet pSpriteSet) {
      super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
      this.xd = pXSpeed;
      this.yd = pYSpeed;
      this.zd = pZSpeed;
      this.spriteSet = pSpriteSet;
      this.friction = 0.97F;
      this.gravity = 0.4F;
      this.lifetime = 250 + this.random.nextInt(150);
      float baseSize = (this.random.nextFloat() * 0.4F + 0.5F) * 1.2F;
      this.initialLength = baseSize;
      this.length = 0.1F;
      this.width = baseSize * 0.125F;
      this.setSprite(this.spriteSet.get(0, 1));
   }

   public void tick() {
      super.tick();
      float lifeProgress = (float)this.age / this.lifetime;
      float stretchFactor;
      if (lifeProgress < 0.2F) {
         float t = lifeProgress / 0.2F;
         stretchFactor = 1.0F - (1.0F - t) * (1.0F - t);
      } else if (lifeProgress < 0.7F) {
         stretchFactor = 1.0F;
      } else {
         float t = (lifeProgress - 0.7F) / 0.3F;
         stretchFactor = 1.0F - t * t;
      }

      stretchFactor = Mth.clamp(stretchFactor, 0.0F, 1.0F);
      float distanceScale = 1.0F;
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         double distSqr = mc.player.distanceToSqr(this.x, this.y, this.z);
         double dist = Math.sqrt(distSqr);
         if (dist > 171.0) {
            distanceScale = 2.5F;
         } else if (dist > 141.0) {
            distanceScale = 2.2F;
         } else if (dist > 101.0) {
            distanceScale = 2.0F;
         } else if (dist > 71.0) {
            distanceScale = 1.7F;
         } else if (dist > 50.0) {
            distanceScale = 1.5F;
         }
      }

      this.length = this.initialLength * stretchFactor * distanceScale;
      this.width = this.initialLength * 0.125F * distanceScale;
      if (this.length < 0.01F) {
         this.length = 0.01F;
      }

      this.alpha = Mth.cos((float)this.age / this.lifetime * (float) Math.PI / 2.0F);
      if (this.onGround) {
         this.remove();
      }
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      Vec3 camPos = camera.getPosition();
      float x = (float)(Mth.lerp(partialTicks, this.xo, this.x) - camPos.x());
      float y = (float)(Mth.lerp(partialTicks, this.yo, this.y) - camPos.y());
      float z = (float)(Mth.lerp(partialTicks, this.zo, this.z) - camPos.z());
      Vec3 velocity = new Vec3(this.xd, this.yd, this.zd).normalize();
      if (!(velocity.lengthSqr() < 1.0E-4)) {
         Vec3 viewVector = new Vec3(x, y, z).normalize();
         Vec3 rightVector = velocity.cross(viewVector).normalize();
         if (rightVector.lengthSqr() < 1.0E-4) {
            rightVector = velocity.cross(UP).normalize();
            if (rightVector.lengthSqr() < 1.0E-4) {
               rightVector = velocity.cross(new Vec3(1.0, 0.0, 0.0)).normalize();
            }
         }

         Vec3 upVector = rightVector.cross(velocity).normalize();
         Vector3f[] vertices = new Vector3f[]{
            new Vector3f(x, y, z).add(upVector.scale(-this.length / 2.0F).add(rightVector.scale(this.width / 2.0F)).toVector3f()),
            new Vector3f(x, y, z).add(upVector.scale(this.length / 2.0F).add(rightVector.scale(this.width / 2.0F)).toVector3f()),
            new Vector3f(x, y, z).add(upVector.scale(this.length / 2.0F).add(rightVector.scale(-this.width / 2.0F)).toVector3f()),
            new Vector3f(x, y, z).add(upVector.scale(-this.length / 2.0F).add(rightVector.scale(-this.width / 2.0F)).toVector3f())
         };
         int worldLight = this.getLightColor(partialTicks);
         this.renderQuad(buffer, vertices, this.sprite, this.rCol, this.gCol, this.bCol, this.alpha, worldLight);
         TextureAtlasSprite emissiveSprite = this.spriteSet.get(1, 1);
         int fullBright = 15728880;
         this.renderQuad(buffer, vertices, emissiveSprite, 1.0F, 1.0F, 1.0F, this.alpha, fullBright);
      }
   }

   private void renderQuad(VertexConsumer buffer, Vector3f[] vertices, TextureAtlasSprite sprite, float r, float g, float b, float a, int light) {
      float u0 = sprite.getU0();
      float u1 = sprite.getU1();
      float v0 = sprite.getV0();
      float v1 = sprite.getV1();
      buffer.addVertex(vertices[0].x(), vertices[0].y(), vertices[0].z()).setUv(u1, v1).setColor(r, g, b, a).setLight(light);
      buffer.addVertex(vertices[1].x(), vertices[1].y(), vertices[1].z()).setUv(u1, v0).setColor(r, g, b, a).setLight(light);
      buffer.addVertex(vertices[2].x(), vertices[2].y(), vertices[2].z()).setUv(u0, v0).setColor(r, g, b, a).setLight(light);
      buffer.addVertex(vertices[3].x(), vertices[3].y(), vertices[3].z()).setUv(u0, v1).setColor(r, g, b, a).setLight(light);
   }
}

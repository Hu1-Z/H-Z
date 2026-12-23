package com.vinlanx.explosionoverhaul.client;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class BackgroundParticle {
   public float x;
   public float y;
   public float vx;
   public float vy;
   public float size;
   public float life;
   public float maxLife;
   public int color;
   public BackgroundParticle.ParticleType type;

   public BackgroundParticle(float x, float y, float vx, float vy, float size, float life, int color, BackgroundParticle.ParticleType type) {
      this.x = x;
      this.y = y;
      this.vx = vx;
      this.vy = vy;
      this.size = size;
      this.life = life;
      this.maxLife = life;
      this.color = color;
      this.type = type;
   }

   public void tick(float deltaTime) {
      this.x = this.x + this.vx * deltaTime * 60.0F;
      this.y = this.y + this.vy * deltaTime * 60.0F;
      this.life -= deltaTime;
      if (this.type == BackgroundParticle.ParticleType.EMBER) {
         this.vy += 0.5F * deltaTime * 60.0F;
      }

      if (this.type == BackgroundParticle.ParticleType.SMOKE) {
         this.size += 0.3F * deltaTime * 60.0F;
      }
   }

   public boolean isDead() {
      return this.life <= 0.0F;
   }

   public float getAlpha() {
      float lifeRatio = this.life / this.maxLife;
      if (this.type == BackgroundParticle.ParticleType.FLASH) {
         return lifeRatio > 0.7F ? 1.0F - (lifeRatio - 0.7F) / 0.3F : lifeRatio / 0.7F;
      } else {
         return Mth.clamp(lifeRatio, 0.0F, 1.0F);
      }
   }

   public static BackgroundParticle createSpark(RandomSource random, int screenWidth, int screenHeight) {
      float x = random.nextFloat() * screenWidth;
      float y = random.nextFloat() * screenHeight;
      float angle = random.nextFloat() * (float) Math.PI * 2.0F;
      float speed = 2.0F + random.nextFloat() * 4.0F;
      float vx = (float)Math.cos(angle) * speed;
      float vy = (float)Math.sin(angle) * speed;
      float size = 1.0F + random.nextFloat() * 2.0F;
      float life = 0.5F + random.nextFloat() * 1.5F;
      int[] colors = new int[]{-881908, -21965, -8841, -86};
      int color = colors[random.nextInt(colors.length)];
      return new BackgroundParticle(x, y, vx, vy, size, life, color, BackgroundParticle.ParticleType.SPARK);
   }

   public static BackgroundParticle createEmber(RandomSource random, int screenWidth, int screenHeight) {
      float x = random.nextFloat() * screenWidth;
      float y = -20.0F;
      float vx = (random.nextFloat() - 0.5F) * 2.0F;
      float vy = 1.0F + random.nextFloat() * 2.0F;
      float size = 2.0F + random.nextFloat() * 4.0F;
      float life = 3.0F + random.nextFloat() * 4.0F;
      int[] colors = new int[]{-4250588, -2529701, -10939115, -48094};
      int color = colors[random.nextInt(colors.length)];
      return new BackgroundParticle(x, y, vx, vy, size, life, color, BackgroundParticle.ParticleType.EMBER);
   }

   public static BackgroundParticle createFlash(RandomSource random, int screenWidth, int screenHeight) {
      float x = random.nextFloat() * screenWidth;
      float y = random.nextFloat() * screenHeight;
      float size = 30.0F + random.nextFloat() * 70.0F;
      float life = 0.2F + random.nextFloat() * 0.4F;
      int[] colors = new int[]{-881908, -4250588, -21948};
      int color = colors[random.nextInt(colors.length)];
      return new BackgroundParticle(x, y, 0.0F, 0.0F, size, life, color, BackgroundParticle.ParticleType.FLASH);
   }

   public static BackgroundParticle createSmoke(RandomSource random, int screenWidth, int screenHeight) {
      float x = random.nextFloat() * screenWidth;
      float y = screenHeight + 20.0F;
      float vx = (random.nextFloat() - 0.5F) * 1.0F;
      float vy = -1.0F - random.nextFloat() * 2.0F;
      float size = 15.0F + random.nextFloat() * 30.0F;
      float life = 4.0F + random.nextFloat() * 6.0F;
      int gray = 13 + random.nextInt(30);
      int color = 0xFF000000 | gray << 16 | gray << 8 | gray;
      return new BackgroundParticle(x, y, vx, vy, size, life, color, BackgroundParticle.ParticleType.SMOKE);
   }

   public enum ParticleType {
      SPARK,
      EMBER,
      FLASH,
      SMOKE;
   }
}

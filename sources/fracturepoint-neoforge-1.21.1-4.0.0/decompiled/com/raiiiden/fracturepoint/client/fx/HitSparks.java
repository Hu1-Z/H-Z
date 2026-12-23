package com.raiiiden.fracturepoint.client.fx;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.raiiiden.fracturepoint.FracturePoint;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class HitSparks extends Particle {
   private static final float DT = 0.05F;
   private static final float SIZE = 0.18F;
   private static final float SPEED = 0.35F;
   private static final float[][] SPARKLES = new float[][]{{1.0F, 0.86F, 0.36F}, {1.0F, 0.98F, 0.86F}, {1.0F, 0.6F, 0.18F}};
   private static final int FULL_BRIGHT = 15728880;
   private static final int SPARK = 0;
   private static final int FLASH = 1;
   private static final int STAR = 2;
   private static final int PLUS = 3;
   private static final int EMBER = 4;
   private static final int BLOB = 5;
   private static final int BLOB_FRAMES = 4;
   private static final int[][] SPRITES = new int[][]{
      {0, 0, 8}, {8, 0, 16}, {24, 0, 7}, {31, 0, 5}, {36, 0, 1}, {40, 0, 12}, {52, 0, 12}, {64, 0, 12}, {76, 0, 12}
   };
   private static final int ATLAS_WIDTH = 88;
   private static final int ATLAS_HEIGHT = 16;
   private static final float SOFT = 0.05F;
   private static final ResourceLocation ATLAS = FracturePoint.id("dynamic/hit_sparks");
   private static boolean made;
   private int sprite;
   private final boolean streak;
   private float vx;
   private float vy;
   private float vz;
   private float size;
   private float size0;
   private float grow;
   private float r;
   private float g;
   private float b;
   private float seconds;
   private float life;
   private float gravity;
   private float drag;
   private float twinkle;
   private float phase;
   private float fadeFrom = 0.5F;
   private float heat = 1.0F;
   private float alphaNow = 1.0F;
   private float erode;
   private boolean cools;
   private Vec3 face = Vec3.ZERO;
   private Vec3 away = new Vec3(0.0, 1.0, 0.0);
   private static Vector3f dirOut = new Vector3f(0.0F, 1.0F, 0.0F);
   private static final ParticleRenderType RENDER = new ParticleRenderType() {
      public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
         RenderSystem.depthMask(false);
         RenderSystem.setShader(GameRenderer::getParticleShader);
         RenderSystem.setShaderTexture(0, HitSparks.atlas(textures));
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
         return tesselator.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
      }

      @Override
      public String toString() {
         return "fracturepoint:hit_sparks";
      }
   };

   private HitSparks(ClientLevel level, Vec3 at, boolean streak) {
      super(level, at.x, at.y, at.z);
      this.streak = streak;
      this.setSize(0.02F, 0.02F);
      this.hasPhysics = true;
      this.lifetime = Integer.MAX_VALUE;
   }

   public static void burst(Vec3 at, Vec3 normal, Vec3 way) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         RandomSource random = mc.level.random;
         Vector3f n = new Vector3f((float)normal.x, (float)normal.y, (float)normal.z);
         if (n.lengthSquared() < 1.0E-6F) {
            n.set(0.0F, 1.0F, 0.0F);
         }

         n.normalize();
         Vector3f off = bounce(n, way);
         Vec3 p = at.add(n.x * 0.01, n.y * 0.01, n.z * 0.01);
         dirOut = n;
         glow(mc, 1, p, new Vector3f(), 0.0F, 0.5F, 1.0F, 1.0F, 0.55F, 0.25F, 0.1F, 0.0F, 0.0F);
         Vec3 away = new Vec3(n.x, n.y, n.z);

         for (int i = 0; i < 2; i++) {
            Vector3f dir = cone(random, off, 0.9F);
            float speed = 0.5F + random.nextFloat() * 1.5F;
            HitSparks core = glow(
               mc,
               5,
               p,
               dir,
               speed,
               0.22F + random.nextFloat() * 0.16F,
               0.6F,
               1.0F,
               0.28F + random.nextFloat() * 0.25F,
               0.1F,
               0.18F + random.nextFloat() * 0.12F,
               0.0F,
               3.0F
            );
            core.cools = true;
         }

         int i = 0;

         for (int count = 6 + random.nextInt(4); i < count; i++) {
            Vector3f dir = cone(random, off, 1.35F);
            float speed = 0.8F + random.nextFloat() * random.nextFloat() * 7.0F;
            float[] color = SPARKLES[random.nextInt(SPARKLES.length)];
            HitSparks star = glow(
               mc,
               random.nextFloat() < 0.5F ? 4 : 2,
               p,
               dir,
               speed,
               0.08F + random.nextFloat() * 0.1F,
               0.0F,
               color[0],
               color[1],
               color[2],
               0.3F + random.nextFloat() * 0.6F,
               2.5F,
               2.6F
            );
            star.vy += 0.21000001F;
            star.twinkle = 8.0F + random.nextFloat() * 8.0F;
            star.phase = random.nextFloat() * (float) (Math.PI * 2);
         }

         i = 0;

         for (int count = 1 + random.nextInt(2); i < count; i++) {
            Vector3f dir = cone(random, off, 1.1F);
            float speed = 1.0F + random.nextFloat() * 3.0F;
            HitSparks cross = glow(
               mc, 3, p, dir, speed, 0.2F + random.nextFloat() * 0.12F, 0.0F, 1.0F, 0.98F, 0.9F, 0.15F + random.nextFloat() * 0.2F, 1.0F, 2.0F
            );
            cross.fadeFrom = 0.4F;
         }

         i = 0;

         for (int count = 3 + random.nextInt(2); i < count; i++) {
            Vector3f dir = cone(random, off, 0.75F);
            float speed = (5.0F + random.nextFloat() * 9.0F) * 0.35F;
            HitSparks spark = new HitSparks(mc.level, p, true);
            spark.sprite = 0;
            spark.vx = dir.x * speed;
            spark.vy = dir.y * speed;
            spark.vz = dir.z * speed;
            spark.size = spark.size0 = (0.03F + random.nextFloat() * 0.02F) * 0.18F;
            spark.life = (0.12F + random.nextFloat() * 0.15F) * (0.6F + random.nextFloat() * 0.8F);
            spark.gravity = 9.81F;
            spark.drag = 1.6F;
            spark.face = p;
            spark.away = away;
            mc.particleEngine.add(spark);
         }
      }
   }

   private static HitSparks glow(
      Minecraft mc, int sprite, Vec3 at, Vector3f dir, float speed, float size, float grow, float r, float g, float b, float seconds, float gravity, float drag
   ) {
      HitSparks p = new HitSparks(mc.level, at, false);
      p.sprite = sprite;
      p.vx = dir.x * speed * 0.35F;
      p.vy = dir.y * speed * 0.35F;
      p.vz = dir.z * speed * 0.35F;
      p.size = p.size0 = size * 0.18F;
      p.grow = grow * 0.18F;
      p.r = r;
      p.g = g;
      p.b = b;
      p.life = seconds;
      p.gravity = gravity;
      p.drag = drag;
      p.face = at;
      p.away = new Vec3(dirOut.x, dirOut.y, dirOut.z);
      mc.particleEngine.add(p);
      return p;
   }

   private static Vector3f bounce(Vector3f normal, Vec3 way) {
      if (way != null && !(way.lengthSqr() < 1.0E-8)) {
         Vector3f d = new Vector3f((float)way.x, (float)way.y, (float)way.z).normalize();
         Vector3f back = new Vector3f(d).sub(new Vector3f(normal).mul(d.dot(normal))).mul(-0.6F);
         Vector3f off = back.add(new Vector3f(normal).mul(0.8F));
         return off.lengthSquared() < 1.0E-6F ? new Vector3f(normal) : off.normalize();
      } else {
         return new Vector3f(normal);
      }
   }

   private static Vector3f cone(RandomSource random, Vector3f around, float spread) {
      Vector3f d = new Vector3f(around)
         .add((random.nextFloat() - 0.5F) * 2.0F * spread, (random.nextFloat() - 0.5F) * 2.0F * spread, (random.nextFloat() - 0.5F) * 2.0F * spread);
      if (d.lengthSquared() < 1.0E-6F) {
         d.set(around);
      }

      return d.normalize();
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.seconds += 0.05F;
      if (this.seconds >= this.life) {
         this.remove();
      } else {
         this.vy = this.vy - this.gravity * 0.05F;
         float k = 1.0F - (float)Math.exp(-this.drag * 0.05F);
         this.vx = this.vx - this.vx * k;
         this.vy = this.vy - this.vy * k;
         this.vz = this.vz - this.vz * k;
         if (this.gravity > 0.0F) {
            double fx = this.x;
            double fy = this.y;
            double fz = this.z;
            this.move(this.vx * 0.05F, this.vy * 0.05F, this.vz * 0.05F);
            if (Math.abs(this.x - fx - this.vx * 0.05F) > 1.0E-5) {
               this.vx *= -0.3F;
            }

            if (Math.abs(this.y - fy - this.vy * 0.05F) > 1.0E-5) {
               this.vy *= -0.3F;
               this.vx *= 0.6F;
               this.vz *= 0.6F;
            }

            if (Math.abs(this.z - fz - this.vz * 0.05F) > 1.0E-5) {
               this.vz *= -0.3F;
            }
         } else {
            this.setPos(this.x + this.vx * 0.05F, this.y + this.vy * 0.05F, this.z + this.vz * 0.05F);
         }

         float t = Math.min(1.0F, this.seconds / this.life);
         this.heat = 1.0F - t;
         float clear = Mth.clamp((float)new Vec3(this.x, this.y, this.z).subtract(this.face).dot(this.away) / 0.05F, 0.0F, 1.0F);
         if (this.streak) {
            this.alphaNow = Math.min(1.0F, this.heat * 3.0F) * clear;
         } else {
            if (this.cools) {
               this.erode = 0.85F * smoothstep(0.35F, 1.0F, t);
            }

            this.size = Math.max(0.0F, this.size0 + this.grow * this.seconds);
            float out = 1.0F - smoothstep(this.fadeFrom, 1.0F, t);
            if (this.twinkle > 0.0F) {
               float wave = Mth.sin(this.seconds * this.twinkle * (float) (Math.PI * 2) + this.phase);
               this.sprite = wave > -0.2F ? 2 : 3;
               out *= 0.5F + 0.5F * Math.max(0.0F, wave * 0.5F + 0.5F);
            }

            this.alphaNow = out * clear;
         }
      }
   }

   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      Vec3 eye = camera.getPosition();
      float px = (float)(Mth.lerp(partialTicks, this.xo, this.x) - eye.x);
      float py = (float)(Mth.lerp(partialTicks, this.yo, this.y) - eye.y);
      float pz = (float)(Mth.lerp(partialTicks, this.zo, this.z) - eye.z);
      int[] s = SPRITES[this.sprite == 5 ? 5 + Math.min(3, Math.round(this.erode / 0.85F * 3.0F)) : this.sprite];
      float u0 = s[0] / 88.0F;
      float v0 = s[1] / 16.0F;
      float u1 = (s[0] + s[2]) / 88.0F;
      float v1 = (s[1] + s[2]) / 16.0F;
      if (this.streak) {
         Vector3f head = new Vector3f(px, py, pz);
         Vector3f along = new Vector3f(this.vx, this.vy, this.vz).mul(0.035F);
         float length = along.length();
         if (length < 1.0E-5F) {
            along.set(0.0F, this.size * 2.0F, 0.0F);
         } else if (length < this.size * 2.0F) {
            along.mul(this.size * 2.0F / length);
         }

         Vector3f tail = new Vector3f(head).sub(along);
         Vector3f front = new Vector3f(along).mul(0.3F).add(head);
         Vector3f side = new Vector3f(along).cross(head);
         if (side.lengthSquared() < 1.0E-10F) {
            side.set(this.size, 0.0F, 0.0F);
         }

         side.normalize(this.size);
         float[] hot = flame(this.heat * 0.6F + 0.4F);
         vertex(buffer, new Vector3f(tail).sub(side), u0, v0, hot, this.alphaNow);
         vertex(buffer, new Vector3f(tail).add(side), u1, v0, hot, this.alphaNow);
         vertex(buffer, new Vector3f(front).add(side), u1, v1, hot, this.alphaNow);
         vertex(buffer, new Vector3f(front).sub(side), u0, v1, hot, this.alphaNow);
      } else {
         float[] color = new float[]{this.r, this.g, this.b};
         if (this.cools) {
            float[] hot = flame(this.heat);
            color = new float[]{hot[0] * this.r, hot[1] * this.g, hot[2] * this.b};
         }

         Quaternionf turn = camera.rotation();
         float half = this.size / 2.0F;
         float[][] corners = new float[][]{{-1.0F, -1.0F, u1, v1}, {-1.0F, 1.0F, u1, v0}, {1.0F, 1.0F, u0, v0}, {1.0F, -1.0F, u0, v1}};

         for (float[] c : corners) {
            Vector3f at = new Vector3f(c[0], c[1], 0.0F).rotate(turn).mul(half).add(px, py, pz);
            vertex(buffer, at, c[2], c[3], color, this.alphaNow);
         }
      }
   }

   private static void vertex(VertexConsumer buffer, Vector3f at, float u, float v, float[] color, float alpha) {
      buffer.addVertex(at.x, at.y, at.z).setUv(u, v).setColor(color[0], color[1], color[2], Mth.clamp(alpha, 0.0F, 1.0F)).setLight(15728880);
   }

   protected int getLightColor(float partialTick) {
      return 15728880;
   }

   public ParticleRenderType getRenderType() {
      return RENDER;
   }

   private static float[] flame(float heat) {
      heat = Mth.clamp(heat, 0.0F, 1.0F);
      if (heat > 0.6F) {
         float t = (heat - 0.6F) / 0.4F;
         return new float[]{1.0F, Mth.lerp(t, 0.55F, 0.92F), Mth.lerp(t, 0.16F, 0.6F)};
      } else {
         float t = heat / 0.6F;
         return new float[]{Mth.lerp(t, 0.55F, 1.0F), Mth.lerp(t, 0.1F, 0.55F), Mth.lerp(t, 0.03F, 0.16F)};
      }
   }

   private static float smoothstep(float from, float to, float x) {
      float t = Mth.clamp((x - from) / (to - from), 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   public static void afterParticles() {
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(true);
   }

   private static ResourceLocation atlas(TextureManager textures) {
      if (made) {
         return ATLAS;
      }

      made = true;
      NativeImage image = new NativeImage(88, 16, true);
      image.fillRect(0, 0, 88, 16, 0);

      for (int i = 0; i < SPRITES.length; i++) {
         int[] s = SPRITES[i];

         for (int y = 0; y < s[2]; y++) {
            for (int x = 0; x < s[2]; x++) {
               float d = density(i, x, y, s[2]);
               image.setPixelRGBA(s[0] + x, s[1] + y, Math.round(Mth.clamp(d, 0.0F, 1.0F) * 255.0F) << 24 | 16777215);
            }
         }
      }

      textures.register(ATLAS, new DynamicTexture(image));
      return ATLAS;
   }

   private static float density(int sprite, int x, int y, int n) {
      switch (sprite) {
         case 0: {
            float px = x + 0.5F - n / 2.0F;
            float py = y + 0.5F - n / 2.0F;
            float r = Math.max(Math.abs(px), Math.abs(py));
            return r < 1.0F ? 1.0F : (r < 2.0F ? 0.55F : (r < 3.0F ? 0.15F : 0.0F));
         }
         case 1: {
            float px = x + 0.5F - n / 2.0F;
            float py = y + 0.5F - n / 2.0F;
            float r = (float)Math.sqrt(px * px + py * py) / 7.0F + (hash(x, y, 41) - 0.5F) * 0.12F;
            boolean rim = x == 0 || y == 0 || x == n - 1 || y == n - 1;
            return rim ? 0.0F : (r < 0.35F ? 1.0F : (r < 0.6F ? 0.8F : (r < 0.82F ? 0.55F : (r < 1.0F ? 0.28F : 0.0F))));
         }
         case 2: {
            int ax = Math.abs(x - 3);
            int ay = Math.abs(y - 3);
            return ax == 0 && ay == 0 ? 1.0F : (ax != 0 && ay != 0 ? 0.0F : (Math.max(ax, ay) == 1 ? 0.8F : (Math.max(ax, ay) == 2 ? 0.45F : 0.0F)));
         }
         case 3: {
            int ax = Math.abs(x - 2);
            int ay = Math.abs(y - 2);
            return ax == 0 && ay == 0 ? 1.0F : (ax + ay == 1 ? 0.6F : 0.0F);
         }
         case 4:
            return 1.0F;
         default: {
            float px = x + 0.5F - n / 2.0F;
            float py = y + 0.5F - n / 2.0F;
            float r = (float)Math.sqrt(px * px + py * py) / 5.5F + (hash(x, y, 17) - 0.5F) * 0.3F;
            boolean rim = x == 0 || y == 0 || x == n - 1 || y == n - 1;
            float d = rim ? 0.0F : (r < 0.4F ? 1.0F : (r < 0.7F ? 0.75F : (r < 1.0F ? 0.4F : 0.0F)));
            float e = 0.85F * (sprite - 5) / 3.0F;
            return Mth.clamp((d - e) / Math.max(1.0F - e, 0.05F), 0.0F, 1.0F);
         }
      }
   }

   private static float hash(int x, int y, int z) {
      int h = x * 374761393 + y * 668265263 + z * 1274126177;
      h = (h ^ h >>> 13) * 1103515245;
      h ^= h >>> 16;
      return (h & 16777215) / 1.6777216E7F;
   }
}

package net.mehvahdjukaar.supplementaries.client.particles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class WindSwirlParticle extends TextureSheetParticle {
   private static final float WIDTH = 0.25F;
   private static final float BOX_HEIGHT = 0.1875F;
   private static final float STREAK_THICKNESS = 0.0625F;
   private static final float STREAK_LENGTH = 0.5F;
   private static final float LAPS = 1.35F;
   private final Vector3f axisDir;
   private final Vector3f[] sideNormals;
   private final float startOffset;

   private WindSwirlParticle(ClientLevel level, double x, double y, double z, Axis rodAxis, SpriteSet sprites) {
      super(level, x, y, z);
      this.pickSprite(sprites);
      Vector3f right;
      Vector3f forward;
      switch (rodAxis) {
         case X:
            this.axisDir = new Vector3f(1.0F, 0.0F, 0.0F);
            right = new Vector3f(0.0F, 1.0F, 0.0F);
            forward = new Vector3f(0.0F, 0.0F, 1.0F);
            break;
         case Z:
            this.axisDir = new Vector3f(0.0F, 0.0F, 1.0F);
            right = new Vector3f(1.0F, 0.0F, 0.0F);
            forward = new Vector3f(0.0F, 1.0F, 0.0F);
            break;
         default:
            this.axisDir = new Vector3f(0.0F, 1.0F, 0.0F);
            right = new Vector3f(1.0F, 0.0F, 0.0F);
            forward = new Vector3f(0.0F, 0.0F, 1.0F);
      }

      if (this.random.nextBoolean()) {
         Vector3f swap = right;
         right = forward;
         forward = swap;
      }

      this.sideNormals = new Vector3f[]{forward.mul(-1.0F, new Vector3f()), right, forward, right.mul(-1.0F, new Vector3f())};
      this.startOffset = this.random.nextFloat();
      this.lifetime = 18 + this.random.nextInt(13);
      this.gravity = 0.0F;
      this.friction = 1.0F;
      this.hasPhysics = false;
      this.setSize(0.01F, 0.01F);
      float drift = 0.002F + this.random.nextFloat() * 0.004F;
      this.xd = this.axisDir.x() * drift;
      this.yd = this.axisDir.y() * drift;
      this.zd = this.axisDir.z() * drift;
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   private static float fadeEnvelope(float progress) {
      float in = Mth.clamp(progress / 0.25F, 0.0F, 1.0F);
      float out = Mth.clamp((1.0F - progress) / 0.4F, 0.0F, 1.0F);
      return in * out;
   }

   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float progress = Mth.clamp((this.age + partialTicks) / this.lifetime, 0.0F, 1.0F);
      float a = this.alpha * fadeEnvelope(progress);
      if (!(a <= 0.005F)) {
         Vec3 camPos = camera.getPosition();
         float cx = (float)(Mth.lerp(partialTicks, this.xo, this.x) - camPos.x);
         float cy = (float)(Mth.lerp(partialTicks, this.yo, this.y) - camPos.y);
         float cz = (float)(Mth.lerp(partialTicks, this.zo, this.z) - camPos.z);
         float head = this.startOffset + progress * 1.35F;
         float tail = head - 0.5F;
         float wrap = Mth.floor(tail);
         tail -= wrap;
         head -= wrap;
         float climb = (progress - 0.5F) * 0.125F;
         int light = this.getLightColor(partialTicks);
         int lu = VertexUtil.lightU(light);
         int lv = VertexUtil.lightV(light);
         PoseStack poseStack = new PoseStack();

         for (int side = 0; side < 4; side++) {
            for (int lap = 0; lap < 2; lap++) {
               float sideStart = side * 0.25F + lap;
               float from = Math.max(tail, sideStart);
               float to = Math.min(head, sideStart + 0.25F);
               if (!(to <= from)) {
                  this.drawSegment(
                     buffer,
                     poseStack,
                     side,
                     (from - sideStart) * 4.0F,
                     (to - sideStart) * 4.0F,
                     (from - tail) / 0.5F,
                     (to - tail) / 0.5F,
                     climb,
                     cx,
                     cy,
                     cz,
                     a,
                     lu,
                     lv
                  );
               }
            }
         }
      }
   }

   private void drawSegment(
      VertexConsumer buffer,
      PoseStack poseStack,
      int side,
      float from,
      float to,
      float u0,
      float u1,
      float climb,
      float cx,
      float cy,
      float cz,
      float a,
      int lu,
      int lv
   ) {
      Vector3f normal = this.sideNormals[side];
      Vector3f tangent = this.sideNormals[side + 1 & 3];
      float su0 = this.sprite.getU(u0);
      float su1 = this.sprite.getU(u1);
      float sv0 = this.sprite.getV(0.0F);
      float sv1 = this.sprite.getV(1.0F);
      float top = climb + 0.03125F;
      float bottom = climb - 0.03125F;
      this.vertex(buffer, poseStack, normal, tangent, from, top, su0, sv0, cx, cy, cz, a, lu, lv);
      this.vertex(buffer, poseStack, normal, tangent, to, top, su1, sv0, cx, cy, cz, a, lu, lv);
      this.vertex(buffer, poseStack, normal, tangent, to, bottom, su1, sv1, cx, cy, cz, a, lu, lv);
      this.vertex(buffer, poseStack, normal, tangent, from, bottom, su0, sv1, cx, cy, cz, a, lu, lv);
      this.vertex(buffer, poseStack, normal, tangent, from, bottom, su0, sv1, cx, cy, cz, a, lu, lv);
      this.vertex(buffer, poseStack, normal, tangent, to, bottom, su1, sv1, cx, cy, cz, a, lu, lv);
      this.vertex(buffer, poseStack, normal, tangent, to, top, su1, sv0, cx, cy, cz, a, lu, lv);
      this.vertex(buffer, poseStack, normal, tangent, from, top, su0, sv0, cx, cy, cz, a, lu, lv);
   }

   private void vertex(
      VertexConsumer buffer,
      PoseStack poseStack,
      Vector3f normal,
      Vector3f tangent,
      float alongSide,
      float alongAxis,
      float u,
      float v,
      float cx,
      float cy,
      float cz,
      float a,
      int lu,
      int lv
   ) {
      float outwards = 0.125F;
      float sideways = (alongSide - 0.5F) * 0.25F;
      float px = cx + normal.x() * outwards + tangent.x() * sideways + this.axisDir.x() * alongAxis;
      float py = cy + normal.y() * outwards + tangent.y() * sideways + this.axisDir.y() * alongAxis;
      float pz = cz + normal.z() * outwards + tangent.z() * sideways + this.axisDir.z() * alongAxis;
      VertexUtil.vert(buffer, poseStack, px, py, pz, u, v, this.rCol, this.gCol, this.bCol, a, lu, lv, normal.x(), normal.y(), normal.z());
   }

   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Factory(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(
         SimpleParticleType type, ClientLevel level, double x, double y, double z, double axisOrdinal, double unusedY, double unusedZ
      ) {
         return new WindSwirlParticle(level, x, y, z, Axis.values()[(int)axisOrdinal], this.sprites);
      }
   }
}

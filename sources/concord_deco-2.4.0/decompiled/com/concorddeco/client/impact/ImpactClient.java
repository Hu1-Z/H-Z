package com.concorddeco.client.impact;

import com.concorddeco.block.Blastproof;
import com.concorddeco.client.ClientConfig;
import com.concorddeco.platform.Ids;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class ImpactClient {
   private static final ResourceLocation TEXTURE = Ids.of("concord_deco", "textures/effect/concrete_cracks.png");
   private static final RenderType TYPE = RenderType.entityTranslucentCull(TEXTURE);
   private static final int VARIANTS = 4;
   private static final int MAX_CRACKS = 512;
   private static final long LIFETIME_MILLIS = 300000L;
   private static final long FADE_MILLIS = 20000L;
   private static final double RANGE = 96.0;
   private static final double LIFT = 0.002;
   private static final Deque<ImpactClient.Crack> CRACKS = new ArrayDeque<>();

   private ImpactClient() {
   }

   public static void impact(Vec3 at, Direction face, boolean cracks, int seed) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         RandomSource random = RandomSource.create(seed);
         Vec3 normal = Vec3.atLowerCornerOf(face.getNormal());
         BlockPos block = BlockPos.containing(at.subtract(normal.scale(0.01)));
         BlockState state = level.getBlockState(block);
         if (cracks && (Boolean)ClientConfig.IMPACT_CRACKS.get() && Blastproof.isConcrete(state)) {
            float size = 0.3F + random.nextFloat() * 0.15F;
            CRACKS.addLast(
               new ImpactClient.Crack(
                  block,
                  inside(block, at, face, size).add(normal.scale(0.002)),
                  face,
                  size,
                  random.nextFloat() * (float) (Math.PI * 2),
                  random.nextInt(4),
                  Util.getMillis()
               )
            );

            while (CRACKS.size() > 512) {
               CRACKS.removeFirst();
            }
         }

         if ((Boolean)ClientConfig.IMPACT_SMOKE.get()) {
            smoke(level, random, at.add(normal.scale(0.05)), normal, state);
         }
      }
   }

   private static Vec3 inside(BlockPos block, Vec3 at, Direction face, float size) {
      double half = size / 2.0;
      double x = face.getAxis() == Axis.X ? at.x : Mth.clamp(at.x, block.getX() + half, block.getX() + 1 - half);
      double y = face.getAxis() == Axis.Y ? at.y : Mth.clamp(at.y, block.getY() + half, block.getY() + 1 - half);
      double z = face.getAxis() == Axis.Z ? at.z : Mth.clamp(at.z, block.getZ() + half, block.getZ() + 1 - half);
      return new Vec3(x, y, z);
   }

   private static void smoke(ClientLevel level, RandomSource random, Vec3 at, Vec3 normal, BlockState state) {
      for (int i = 0; i < 6; i++) {
         Vec3 speed = normal.scale(0.03 + random.nextDouble() * 0.05).add(spread(random, 0.025));
         level.addParticle(ParticleTypes.SMOKE, at.x, at.y, at.z, speed.x, speed.y, speed.z);
      }

      for (int i = 0; i < 2; i++) {
         Vec3 speed = normal.scale(0.02 + random.nextDouble() * 0.02).add(spread(random, 0.01));
         level.addParticle(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, speed.x, speed.y + 0.01, speed.z);
      }

      level.addParticle(ParticleTypes.POOF, at.x, at.y, at.z, normal.x * 0.02, normal.y * 0.02, normal.z * 0.02);
      BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, state);

      for (int i = 0; i < 5; i++) {
         Vec3 speed = normal.scale(0.1 + random.nextDouble() * 0.15).add(spread(random, 0.08));
         level.addParticle(dust, at.x, at.y, at.z, speed.x, speed.y, speed.z);
      }
   }

   private static Vec3 spread(RandomSource random, double amount) {
      return new Vec3((random.nextDouble() - 0.5) * 2.0 * amount, (random.nextDouble() - 0.5) * 2.0 * amount, (random.nextDouble() - 0.5) * 2.0 * amount);
   }

   @SubscribeEvent
   public static void onLevelUnload(Unload event) {
      if (event.getLevel().isClientSide()) {
         CRACKS.clear();
      }
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_CUTOUT_BLOCKS && !CRACKS.isEmpty()) {
         Minecraft minecraft = Minecraft.getInstance();
         ClientLevel level = minecraft.level;
         if (level != null) {
            long now = Util.getMillis();
            Vec3 camera = event.getCamera().getPosition();
            PoseStack pose = event.getPoseStack();
            BufferSource buffers = minecraft.renderBuffers().bufferSource();
            VertexConsumer out = buffers.getBuffer(TYPE);
            Iterator<ImpactClient.Crack> it = CRACKS.iterator();

            while (it.hasNext()) {
               ImpactClient.Crack crack = it.next();
               long age = now - crack.born();
               if (age <= 300000L && level.isLoaded(crack.block()) && Blastproof.isConcrete(level.getBlockState(crack.block()))) {
                  if (!(crack.centre().distanceToSqr(camera) > 9216.0)) {
                     float fade = Mth.clamp((float)(300000L - age) / 20000.0F, 0.0F, 1.0F);
                     emit(out, pose, crack, camera, LevelRenderer.getLightColor(level, crack.block().relative(crack.face())), fade);
                  }
               } else {
                  it.remove();
               }
            }

            buffers.endBatch(TYPE);
         }
      }
   }

   private static void emit(VertexConsumer out, PoseStack pose, ImpactClient.Crack crack, Vec3 camera, int light, float fade) {
      Direction face = crack.face();
      Vec3 normal = Vec3.atLowerCornerOf(face.getNormal());
      Vec3 u = face.getAxis() == Axis.Y ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
      Vec3 v = normal.cross(u);
      u = v.cross(normal);
      double half = crack.size() / 2.0;
      double cos = Math.cos(crack.angle()) * half;
      double sin = Math.sin(crack.angle()) * half;
      Vec3 a = u.scale(cos).add(v.scale(sin));
      Vec3 b = v.scale(cos).subtract(u.scale(sin));
      Vec3 centre = crack.centre().subtract(camera);
      Vec3[] corners = new Vec3[]{centre.subtract(a).subtract(b), centre.add(a).subtract(b), centre.add(a).add(b), centre.subtract(a).add(b)};
      float u0 = crack.variant() / 4.0F;
      float u1 = (crack.variant() + 1) / 4.0F;
      float[][] uvs = new float[][]{{u0, 1.0F}, {u1, 1.0F}, {u1, 0.0F}, {u0, 0.0F}};
      Matrix4f matrix = pose.last().pose();
      Pose normals = pose.last();
      int alpha = Math.round(255.0F * fade);

      for (int i = 0; i < 4; i++) {
         out.addVertex(matrix, (float)corners[i].x, (float)corners[i].y, (float)corners[i].z)
            .setColor(255, 255, 255, alpha)
            .setUv(uvs[i][0], uvs[i][1])
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal(normals, (float)normal.x, (float)normal.y, (float)normal.z);
      }
   }

   private record Crack(BlockPos block, Vec3 centre, Direction face, float size, float angle, int variant, long born) {
   }
}

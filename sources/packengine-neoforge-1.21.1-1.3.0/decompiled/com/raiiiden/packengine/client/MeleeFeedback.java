package com.raiiiden.packengine.client;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.raiiiden.packengine.network.HitboxPacket;
import com.raiiiden.packengine.platform.Platform;
import com.raiiiden.packengine.runtime.MeleeAttacks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.world.phys.Vec3;

public final class MeleeFeedback {
   private static final long SHOW_MS = 1000L;
   private static final int MAX_SHOWN = 128;
   private static final long KICK_MS = 160L;
   private static final List<MeleeFeedback.Shown> SHOWN = new ArrayList<>();
   private static long kickStart = -1L;
   private static float kickPitch;
   private static float kickYaw;
   private static double clockOffset;
   private static double freezeAt = Double.NaN;
   private static double freezeUntil;
   private static boolean charging;

   private MeleeFeedback() {
   }

   public static void handle(HitboxPacket msg) {
      long now = Util.getMillis();
      boolean hit = msg.hits() > 0;
      if (msg.segments().length > 0) {
         SHOWN.add(new MeleeFeedback.Shown(msg.segments(), msg.radius(), hit, now + 1000L));

         while (SHOWN.size() > 128) {
            SHOWN.remove(0);
         }
      }

      if (hit) {
         if ((msg.kickPitch() != 0.0F || msg.kickYaw() != 0.0F) && PackEngineClientConfig.cameraKick()) {
            kickStart = now;
            kickPitch = msg.kickPitch();
            kickYaw = msg.kickYaw();
         }

         if (PackEngineClientConfig.hitstop() && PackEngineClientConfig.hitstopMs() > 0) {
            double clock = Blaze3D.getTime() * 20.0;
            double length = PackEngineClientConfig.hitstopMs() / 50.0;
            if (Double.isNaN(freezeAt)) {
               freezeAt = clock;
               freezeUntil = clock + length;
            } else {
               freezeUntil = Math.max(freezeUntil, clock + length);
            }
         }
      }
   }

   public static void startCharge() {
      charging = true;
      Platform.get().sendMeleeAttack(1);
   }

   public static boolean isCharging() {
      return charging;
   }

   public static void tick() {
      if (charging) {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         if (player == null) {
            charging = false;
         } else {
            if (!mc.options.keyAttack.isDown() || mc.screen != null || !MeleeAttacks.canCharge(player.getMainHandItem())) {
               charging = false;
               Platform.get().sendMeleeAttack(2);
            }
         }
      }
   }

   public static double animationClock(double now) {
      if (!Double.isNaN(freezeAt)) {
         if (now < freezeUntil) {
            return freezeAt - clockOffset;
         }

         clockOffset = clockOffset + (freezeUntil - freezeAt);
         freezeAt = Double.NaN;
      }

      return now - clockOffset;
   }

   public static boolean kickActive() {
      return kickStart >= 0L && Util.getMillis() - kickStart < 160L;
   }

   public static float kickPitch() {
      return kickPitch * kickAmount();
   }

   public static float kickYaw() {
      return kickYaw * kickAmount();
   }

   private static float kickAmount() {
      if (kickStart < 0L) {
         return 0.0F;
      }

      float t = (float)(Util.getMillis() - kickStart) / 160.0F;
      if (t >= 1.0F) {
         return 0.0F;
      }

      if (t < 0.2F) {
         return t / 0.2F;
      }

      float back = 1.0F - (t - 0.2F) / 0.8F;
      return back * back;
   }

   public static void renderDebug(PoseStack poseStack, BufferSource buffers, double camX, double camY, double camZ) {
      if (!SHOWN.isEmpty()) {
         long now = Util.getMillis();
         SHOWN.removeIf(shownx -> shownx.until < now);
         if (!SHOWN.isEmpty()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getEntityRenderDispatcher().shouldRenderHitBoxes()) {
               VertexConsumer lines = buffers.getBuffer(RenderType.lines());
               Pose pose = poseStack.last();

               for (MeleeFeedback.Shown shown : SHOWN) {
                  float r = shown.hit ? 0.2F : 1.0F;
                  float g = shown.hit ? 1.0F : 0.25F;
                  float b = 0.2F;
                  double[] s = shown.segments;

                  for (int i = 0; i + 5 < s.length; i += 6) {
                     box(
                        lines,
                        pose,
                        new Vec3(s[i] - camX, s[i + 1] - camY, s[i + 2] - camZ),
                        new Vec3(s[i + 3] - camX, s[i + 4] - camY, s[i + 5] - camZ),
                        shown.radius,
                        r,
                        g,
                        b
                     );
                  }
               }

               buffers.endBatch(RenderType.lines());
            }
         }
      }
   }

   private static void box(VertexConsumer lines, Pose pose, Vec3 a, Vec3 b, float radius, float r, float g, float bl) {
      Vec3 axis = b.subtract(a);
      if (!(axis.lengthSqr() < 1.0E-8)) {
         axis = axis.normalize();
         Vec3 helper = Math.abs(axis.y) < 0.9 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
         Vec3 u = axis.cross(helper).normalize().scale(radius);
         Vec3 v = axis.cross(u).normalize().scale(radius);
         Vec3[] ends = new Vec3[]{a, b};
         Vec3[][] corners = new Vec3[2][4];

         for (int e = 0; e < 2; e++) {
            corners[e][0] = ends[e].add(u).add(v);
            corners[e][1] = ends[e].add(u).subtract(v);
            corners[e][2] = ends[e].subtract(u).subtract(v);
            corners[e][3] = ends[e].subtract(u).add(v);
         }

         for (int e = 0; e < 2; e++) {
            for (int i = 0; i < 4; i++) {
               DebugLines.line(lines, pose, corners[e][i], corners[e][(i + 1) % 4], r, g, bl);
            }
         }

         for (int i = 0; i < 4; i++) {
            DebugLines.line(lines, pose, corners[0][i], corners[1][i], r, g, bl);
         }
      }
   }

   public static void clear() {
      SHOWN.clear();
      kickStart = -1L;
      charging = false;
      clockOffset = 0.0;
      freezeAt = Double.NaN;
   }

   private record Shown(double[] segments, float radius, boolean hit, long until) {
   }
}

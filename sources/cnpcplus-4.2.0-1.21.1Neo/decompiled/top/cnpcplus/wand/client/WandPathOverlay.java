package top.cnpcplus.wand.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcplus.wand.WandTools;

public final class WandPathOverlay {
   private static final int OUTLINE = -1071045603;
   private static final int ROUTE = -11443;
   private static final double OUTLINE_WIDTH = 0.045;
   private static final double ROUTE_WIDTH = 0.032;

   private WandPathOverlay() {
   }

   public static void render(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_BLOCK_ENTITIES) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null && (WandTools.showsPaths(mc.player.getMainHandItem()) || WandTools.showsPaths(mc.player.getOffhandItem()))) {
            PoseStack pose = event.getPoseStack();
            Vec3 camera = event.getCamera().getPosition();
            BufferSource buffers = mc.renderBuffers().bufferSource();
            VertexConsumer routeBuffer = buffers.getBuffer(RenderType.debugQuads());

            for (EntityNPCInterface npc : mc.level
               .getEntitiesOfClass(
                  EntityNPCInterface.class, mc.player.getBoundingBox().inflate(30.0), entity -> WandTools.inRange(entity.distanceToSqr(mc.player))
               )) {
               List<int[]> route = npc.ais.getMovingPath();
               if (route.size() >= 2) {
                  boolean closed = npc.ais.getMovingPathType() == 0;
                  int edges = route.size() - (closed ? 0 : 1);

                  for (int i = 0; i < route.size(); i++) {
                     if (isTurn(route, i, closed)) {
                        int[] point = route.get(i);
                        Vec3 center = ground(new Vec3(point[0] + 0.5, point[1], point[2] + 0.5), npc);
                        if (center.distanceToSqr(mc.player.position()) <= 900.0) {
                           waypoint(pose, routeBuffer, center.subtract(camera));
                        }
                     }
                  }

                  for (int i = 0; i < edges; i++) {
                     int[] a = route.get(i);
                     int[] b = route.get((i + 1) % route.size());
                     Vec3 start = new Vec3(a[0] + 0.5, a[1], a[2] + 0.5);
                     Vec3 end = new Vec3(b[0] + 0.5, b[1], b[2] + 0.5);
                     double length = start.distanceTo(end);
                     if (!(length < 0.01)) {
                        int steps = Math.min(512, Math.max(1, (int)Math.ceil(length * 2.0)));
                        int arrowSpacing = Math.max(16, (int)Math.round(8.0 * steps / length));
                        int arrowPhase = arrowSpacing / 2;
                        Vec3 previous = ground(start, npc);

                        for (int n = 1; n <= steps; n++) {
                           Vec3 point = start.lerp(end, (double)n / steps);
                           Vec3 next = ground(point, npc);
                           if (point.distanceToSqr(mc.player.position()) <= 900.0) {
                              route(pose, routeBuffer, previous.subtract(camera), next.subtract(camera));
                              if (n >= arrowPhase && (n - arrowPhase) % arrowSpacing == 0 && n <= steps - arrowPhase) {
                                 Vec3 direction = new Vec3(end.x - start.x, 0.0, end.z - start.z).normalize();
                                 if (direction.lengthSqr() > 1.0E-8) {
                                    Vec3 rear = point.subtract(direction.scale(0.28));
                                    Vec3 side = new Vec3(-direction.z, 0.0, direction.x).scale(0.13);
                                    Vec3 tip = next.subtract(camera);
                                    route(pose, routeBuffer, tip, ground(rear.add(side), npc).subtract(camera));
                                    route(pose, routeBuffer, tip, ground(rear.subtract(side), npc).subtract(camera));
                                 }
                              }
                           }

                           previous = next;
                        }
                     }
                  }
               }
            }

            buffers.endBatch(RenderType.debugQuads());
         }
      }
   }

   private static boolean isTurn(List<int[]> route, int index, boolean closed) {
      if (closed || index != 0 && index != route.size() - 1) {
         if (!closed && route.size() < 3) {
            return false;
         }

         int[] previous = route.get((index + route.size() - 1) % route.size());
         int[] current = route.get(index);
         int[] next = route.get((index + 1) % route.size());
         double ax = current[0] - previous[0];
         double ay = current[1] - previous[1];
         double az = current[2] - previous[2];
         double bx = next[0] - current[0];
         double by = next[1] - current[1];
         double bz = next[2] - current[2];
         double lengths = Math.sqrt((ax * ax + ay * ay + az * az) * (bx * bx + by * by + bz * bz));
         return lengths == 0.0 || (ax * bx + ay * by + az * bz) / lengths < 0.94;
      } else {
         return true;
      }
   }

   private static Vec3 ground(Vec3 point, EntityNPCInterface npc) {
      BlockHitResult hit = npc.level().clip(new ClipContext(point.add(0.0, 1.5, 0.0), point.add(0.0, -4.0, 0.0), Block.COLLIDER, Fluid.NONE, npc));
      return hit.getType() == Type.MISS ? point.add(0.0, 0.035, 0.0) : hit.getLocation().add(0.0, 0.035, 0.0);
   }

   private static void route(PoseStack pose, VertexConsumer buffer, Vec3 a, Vec3 b) {
      routeStrip(pose, buffer, a, b, 0.045, -1071045603);
      Vec3 lift = new Vec3(0.0, 0.004, 0.0);
      routeStrip(pose, buffer, a.add(lift), b.add(lift), 0.032, -11443);
   }

   private static void routeStrip(PoseStack pose, VertexConsumer buffer, Vec3 a, Vec3 b, double width, int color) {
      Vec3 delta = b.subtract(a);
      Vec3 side = new Vec3(-delta.z, 0.0, delta.x);
      if (side.lengthSqr() < 1.0E-8) {
         side = new Vec3(1.0, 0.0, 0.0);
      }

      side = side.normalize().scale(width);
      quad(pose, buffer, a.add(side), b.add(side), b.subtract(side), a.subtract(side), color);
   }

   private static void waypoint(PoseStack pose, VertexConsumer buffer, Vec3 center) {
      diamond(pose, buffer, center, 0.11, -1071045603);
      diamond(pose, buffer, center.add(0.0, 0.006, 0.0), 0.065, -11443);
   }

   private static void diamond(PoseStack pose, VertexConsumer buffer, Vec3 center, double radius, int color) {
      Vec3 middle = center.add(0.0, 0.012, 0.0);
      Vec3 north = middle.add(0.0, 0.0, -radius);
      Vec3 east = middle.add(radius, 0.0, 0.0);
      Vec3 south = middle.add(0.0, 0.0, radius);
      Vec3 west = middle.add(-radius, 0.0, 0.0);
      quad(pose, buffer, north, east, south, west, color);
   }

   private static void quad(PoseStack pose, VertexConsumer buffer, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
      vertex(pose, buffer, a, color);
      vertex(pose, buffer, b, color);
      vertex(pose, buffer, c, color);
      vertex(pose, buffer, d, color);
   }

   private static void vertex(PoseStack pose, VertexConsumer buffer, Vec3 point, int color) {
      Pose p = pose.last();
      buffer.addVertex(p.pose(), (float)point.x, (float)point.y, (float)point.z).setColor(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >>> 24);
   }
}

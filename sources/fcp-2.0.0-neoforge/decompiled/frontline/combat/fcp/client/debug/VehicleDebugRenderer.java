package frontline.combat.fcp.client.debug;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import frontline.combat.fcp.entity.vehicle.Trailers.AbstractTrailerEntity;
import frontline.combat.fcp.entity.vehicle.Trailers.TrailerDriverData;
import frontline.combat.fcp.init.TrailerDriverConfigs;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Vector4d;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT, bus = Bus.GAME)
public final class VehicleDebugRenderer {
   public static boolean enabled = false;
   private static final double RANGE = 96.0;
   public static final KeyMapping TOGGLE_KEY = new KeyMapping("key.fcp.vehicle_debug", KeyConflictContext.IN_GAME, Type.KEYSYM, 295, "key.categories.fcp");

   private VehicleDebugRenderer() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      while (TOGGLE_KEY.consumeClick()) {
         enabled = !enabled;
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("[FCP] Vehicle debug overlay " + (enabled ? "ON" : "OFF")), true);
         }
      }
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if (enabled) {
         if (event.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
               float pt = event.getPartialTick().getGameTimeDeltaPartialTick(true);
               Camera camera = mc.gameRenderer.getMainCamera();
               Vec3 cam = camera.getPosition();
               PoseStack pose = event.getPoseStack();
               BufferSource buffers = mc.renderBuffers().bufferSource();
               VertexConsumer lines = buffers.getBuffer(RenderType.lines());
               pose.pushPose();
               pose.translate(-cam.x, -cam.y, -cam.z);

               for (Entity e : mc.level.entitiesForRendering()) {
                  if (e instanceof VehicleEntity vehicle && !(e.position().distanceToSqr(cam) > 9216.0)) {
                     drawTerrainPoints(mc, vehicle, pt, pose, lines);
                     drawBarrel(vehicle, pt, pose, lines);
                     drawTurret(vehicle, pt, pose, lines);
                     drawShootPositions(vehicle, pt, pose, lines);
                     drawHitch(vehicle, pt, pose, lines);
                  }
               }

               pose.popPose();
               buffers.endBatch(RenderType.lines());
            }
         }
      }
   }

   private static void drawTerrainPoints(Minecraft mc, VehicleEntity v, float pt, PoseStack pose, VertexConsumer vc) {
      try {
         List<Vec3> points = v.computed().getTerrainCompat();
         if (points == null || points.isEmpty()) {
            return;
         }

         Matrix4d transform = v.getWheelsTransform(pt);
         Matrix4d modelTransform = v.getVehicleTransform(pt);

         for (Vec3 local : points) {
            Vector4d m = v.transformPosition(modelTransform, local.x, local.y, local.z);
            cross(pose, vc, new Vec3(m.x, m.y, m.z), 0.05, 1.0F, 0.0F, 1.0F, 1.0F);
            Vector4d w = v.transformPosition(transform, local.x, local.y, local.z);
            Vec3 p = new Vec3(w.x, w.y, w.z);
            cross(pose, vc, p, 0.08, 0.0F, 1.0F, 1.0F, 1.0F);
            Vec3 down = p.add(0.0, -20.0, 0.0);
            HitResult hit = mc.level.clip(new ClipContext(p, down, Block.COLLIDER, Fluid.NONE, v));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
               Vec3 g = hit.getLocation();
               line(pose, vc, p.x, p.y, p.z, g.x, g.y, g.z, 0.0F, 0.55F, 0.55F, 1.0F);
               cross(pose, vc, g, 0.12, 0.0F, 1.0F, 0.0F, 1.0F);
            }
         }
      } catch (Throwable var16) {
      }
   }

   private static void drawBarrel(VehicleEntity v, float pt, PoseStack pose, VertexConsumer vc) {
      try {
         Matrix4d bt = v.getBarrelTransform(pt);
         Vector4d bp = v.transformPosition(bt, 0.0, 0.0, 0.0);
         Vec3 pos = new Vec3(bp.x, bp.y, bp.z);
         cross(pose, vc, pos, 0.1, 1.0F, 0.0F, 0.0F, 1.0F);
         Vec3 dir = v.getBarrelVector(pt);
         if (dir.lengthSqr() > 1.0E-6) {
            Vec3 tip = pos.add(dir.normalize().scale(3.0));
            line(pose, vc, pos.x, pos.y, pos.z, tip.x, tip.y, tip.z, 1.0F, 0.6F, 0.0F, 1.0F);
         }
      } catch (Throwable var9) {
      }
   }

   private static void drawTurret(VehicleEntity v, float pt, PoseStack pose, VertexConsumer vc) {
      try {
         Matrix4d tt = v.getTurretTransform(pt);
         Vector4d tp = v.transformPosition(tt, 0.0, 0.0, 0.0);
         Vec3 pos = new Vec3(tp.x, tp.y, tp.z);
         cross(pose, vc, pos, 0.12, 1.0F, 1.0F, 0.0F, 1.0F);
         Vec3 dir = v.getTurretVector(pt);
         if (dir.lengthSqr() > 1.0E-6) {
            Vec3 tip = pos.add(dir.normalize().scale(2.0));
            line(pose, vc, pos.x, pos.y, pos.z, tip.x, tip.y, tip.z, 0.7F, 0.7F, 0.0F, 1.0F);
         }
      } catch (Throwable var9) {
      }
   }

   private static void drawShootPositions(VehicleEntity v, float pt, PoseStack pose, VertexConsumer vc) {
      try {
         for (String weaponName : v.getGunDataMap().keySet()) {
            Vec3 sp = v.getShootPos(weaponName, pt);
            cross(pose, vc, sp, 0.11, 0.7F, 0.2F, 1.0F, 1.0F);
         }
      } catch (Throwable var7) {
      }
   }

   private static void drawHitch(VehicleEntity v, float pt, PoseStack pose, VertexConsumer vc) {
      try {
         if (v instanceof AbstractTrailerEntity trailer) {
            Vec3 tow = trailer.getTowOffset();
            Vec3 tongue = localToWorld(trailer, tow, pt);
            cross(pose, vc, tongue, 0.14, 0.2F, 0.5F, 1.0F, 1.0F);
            if (trailer.isAttached()) {
               Entity driver = trailer.getDriver();
               if (driver != null) {
                  Vec3 hitchLocal = trailer.getHitchOffset();
                  Vec3 hitch = localToWorld(driver, hitchLocal, pt);
                  cross(pose, vc, hitch, 0.14, 1.0F, 0.0F, 1.0F, 1.0F);
                  double gap = hitch.distanceTo(tongue);
                  float bad = (float)Math.min(1.0, gap / 1.0);
                  line(pose, vc, tongue.x, tongue.y, tongue.z, hitch.x, hitch.y, hitch.z, 1.0F, 1.0F - bad, 1.0F - bad, 1.0F);
                  float dYaw = Mth.rotLerp(pt, driver.yRotO, driver.getYRot());
                  double dr = Math.toRadians(dYaw);
                  Vec3 fwd = new Vec3(-Math.sin(dr), 0.0, Math.cos(dr)).scale(1.5);
                  line(pose, vc, hitch.x, hitch.y, hitch.z, hitch.x + fwd.x, hitch.y + fwd.y, hitch.z + fwd.z, 1.0F, 1.0F, 0.0F, 1.0F);
               }
            }

            return;
         }
      } catch (Throwable var18) {
      }

      try {
         ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(v.getType());
         if (id == null) {
            return;
         }

         TrailerDriverData drv = TrailerDriverConfigs.get(id);
         if (drv == null) {
            return;
         }

         Vec3 hitch = localToWorld(v, new Vec3(drv.hitchX(), drv.hitchY(), drv.hitchZ()), pt);
         cross(pose, vc, hitch, 0.14, 1.0F, 0.0F, 1.0F, 1.0F);
      } catch (Throwable var17) {
      }
   }

   private static Vec3 localToWorld(Entity e, Vec3 local, float pt) {
      double ex = Mth.lerp(pt, e.xo, e.getX());
      double ey = Mth.lerp(pt, e.yo, e.getY());
      double ez = Mth.lerp(pt, e.zo, e.getZ());
      double theta = Math.toRadians(Mth.rotLerp(pt, e.yRotO, e.getYRot()));
      double cos = Math.cos(theta);
      double sin = Math.sin(theta);
      return new Vec3(ex + (local.x * cos - local.z * sin), ey + local.y, ez + (local.x * sin + local.z * cos));
   }

   private static void cross(PoseStack pose, VertexConsumer vc, Vec3 p, double s, float r, float g, float b, float a) {
      line(pose, vc, p.x - s, p.y, p.z, p.x + s, p.y, p.z, r, g, b, a);
      line(pose, vc, p.x, p.y - s, p.z, p.x, p.y + s, p.z, r, g, b, a);
      line(pose, vc, p.x, p.y, p.z - s, p.x, p.y, p.z + s, r, g, b, a);
   }

   private static void line(
      PoseStack pose, VertexConsumer vc, double x1, double y1, double z1, double x2, double y2, double z2, float r, float g, float b, float a
   ) {
      Matrix4f m = pose.last().pose();
      Pose n = pose.last();
      float nx = (float)(x2 - x1);
      float ny = (float)(y2 - y1);
      float nz = (float)(z2 - z1);
      float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
      if (!(len < 1.0E-6F)) {
         nx /= len;
         ny /= len;
         nz /= len;
         vc.addVertex(m, (float)x1, (float)y1, (float)z1).setColor(r, g, b, a).setNormal(n, nx, ny, nz);
         vc.addVertex(m, (float)x2, (float)y2, (float)z2).setColor(r, g, b, a).setNormal(n, nx, ny, nz);
      }
   }

   @EventBusSubscriber(modid = "fcp", value = Dist.CLIENT, bus = Bus.MOD)
   public static final class KeyReg {
      @SubscribeEvent
      public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
         event.register(VehicleDebugRenderer.TOGGLE_KEY);
      }
   }
}

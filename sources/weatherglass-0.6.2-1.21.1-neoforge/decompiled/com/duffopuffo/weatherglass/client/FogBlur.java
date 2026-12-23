package com.duffopuffo.weatherglass.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public final class FogBlur {
   public static final double REACH = 48.0;
   private static final Set<FogBlur.Face> FACES = ConcurrentHashMap.newKeySet();
   private static volatile boolean selfDrawn;
   private static ClientLevel lastLevel;
   private static int ticks;
   public static long renderNanos;
   public static volatile Runnable devFrame;

   private FogBlur() {
   }

   public static void note(BlockPos pos, Direction side) {
      FACES.add(new FogBlur.Face(pos.immutable(), side));
   }

   public static float strength() {
      return Math.min(1.0F, FilmSprites.frost() * 1.25F);
   }

   public static List<FogBlur.Face> visible(Vec3 camera) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      List<FogBlur.Face> out = new ArrayList<>();
      if (level == null) {
         return out;
      }

      if (level != lastLevel) {
         FACES.clear();
         lastLevel = level;
         return out;
      }

      boolean check = ++ticks % 30 == 0;

      for (FogBlur.Face face : FACES) {
         BlockPos pos = face.pos();
         double cx = pos.getX() + 0.5 + face.side().getStepX() * 0.5;
         double cy = pos.getY() + 0.5;
         double cz = pos.getZ() + 0.5 + face.side().getStepZ() * 0.5;
         double dx = camera.x - cx;
         double dy = camera.y - cy;
         double dz = camera.z - cz;
         if (!check || !(dx * dx + dy * dy + dz * dz > 9216.0) && GlassBlocks.is(level.getBlockState(pos)) && !PlainGlass.has(pos)) {
            double fromMiddle = (camera.x - pos.getX() - 0.5) * face.side().getStepX() + (camera.z - pos.getZ() - 0.5) * face.side().getStepZ();
            if (fromMiddle > 0.0 && dx * dx + dy * dy + dz * dz < 2304.0) {
               out.add(face);
            }
         } else {
            FACES.remove(face);
         }
      }

      return out;
   }

   public static boolean selfDrawn() {
      return selfDrawn;
   }

   public static void setSelfDrawn(boolean value) {
      selfDrawn = value;
   }

   public static void frame() {
      Runnable hook = devFrame;
      if (hook != null) {
         hook.run();
      }
   }

   public static int noted() {
      return FACES.size();
   }

   public record Face(BlockPos pos, Direction side) {
   }
}

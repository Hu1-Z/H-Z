package dev.swingingsigns.client;

import dev.swingingsigns.config.SwingingSignsConfig;
import dev.swingingsigns.core.SignSpring;
import dev.swingingsigns.core.SwayMath;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.AABB;

public final class Swing {
   private static final int FORGET_TICKS = 200;
   private static final int SHELTER_REFRESH = 100;
   private static final double MIN_SPEED = 0.003;
   private static final float COUPLING = 0.35F;
   private static final Map<Long, Swing.SignState> SIGNS = new HashMap<>();
   private static ClientLevel lastLevel;
   private static long time;
   private static float rain;
   private static float thunder;
   private static volatile boolean hideCeiling;
   private static volatile boolean hideWall;

   private Swing() {
   }

   public static void clear() {
      SIGNS.clear();
      lastLevel = null;
   }

   public static boolean hideCeiling() {
      return hideCeiling;
   }

   public static boolean hideWall() {
      return hideWall;
   }

   public static boolean hidden(BlockState state) {
      if (state == null) {
         return false;
      } else {
         return hideCeiling && state.getBlock() instanceof CeilingHangingSignBlock ? true : hideWall && state.getBlock() instanceof WallHangingSignBlock;
      }
   }

   public static boolean updateHiding(boolean supported) {
      boolean active = supported && SwingingSignsClient.active();
      boolean ceiling = active;
      boolean wall = active && SwingingSignsClient.config().wallSigns();
      boolean changed = ceiling != hideCeiling || wall != hideWall;
      hideCeiling = ceiling;
      hideWall = wall;
      return changed;
   }

   public static boolean swings(BlockState state) {
      if (state == null || !SwingingSignsClient.active()) {
         return false;
      } else {
         return state.getBlock() instanceof CeilingHangingSignBlock
            ? true
            : state.getBlock() instanceof WallHangingSignBlock && SwingingSignsClient.config().wallSigns();
      }
   }

   public static boolean wall(BlockState state) {
      return state.getBlock() instanceof WallHangingSignBlock;
   }

   public static float yawDegrees(BlockState state) {
      if (state.getBlock() instanceof CeilingHangingSignBlock) {
         return RotationSegment.convertToDegrees((Integer)state.getValue(CeilingHangingSignBlock.ROTATION));
      } else {
         return state.getBlock() instanceof WallHangingSignBlock ? ((Direction)state.getValue(WallHangingSignBlock.FACING)).toYRot() : 0.0F;
      }
   }

   public static float pivotY(BlockState state) {
      return wall(state) ? 0.9375F : 1.0F;
   }

   public static float angle(BlockPos pos, BlockState state, float partialTick) {
      if (pos != null && swings(state)) {
         long key = pos.asLong();
         Swing.SignState sign = SIGNS.get(key);
         float yaw = (float)Math.toRadians(yawDegrees(state));
         if (sign == null) {
            sign = new Swing.SignState(key, yaw);
            SIGNS.put(key, sign);
         }

         sign.yaw = yaw;
         sign.lastSeen = time;
         SwingingSignsConfig config = SwingingSignsClient.config();
         boolean weather = config.weather();
         float sway = SwayMath.sway(
            sign.seed, (float)time + partialTick, yaw, weather ? rain : 0.0F, weather ? thunder : 0.0F, sign.sheltered, config.windStrength()
         );
         float result = sway + sign.spring.angle(partialTick);
         return Float.isFinite(result) ? result : 0.0F;
      } else {
         return 0.0F;
      }
   }

   public static void tick(Minecraft mc) {
      ClientLevel level = mc.level;
      if (level != null && SwingingSignsClient.active()) {
         if (level != lastLevel) {
            SIGNS.clear();
            lastLevel = level;
         }

         if (!mc.isPaused() && TickGate.runsNormally(level)) {
            time++;
            rain = level.getRainLevel(1.0F);
            thunder = level.getThunderLevel(1.0F);
            if (!SIGNS.isEmpty()) {
               Iterator<Swing.SignState> it = SIGNS.values().iterator();

               while (it.hasNext()) {
                  Swing.SignState sign = it.next();
                  if (time - sign.lastSeen > 200L) {
                     it.remove();
                  } else {
                     if (time >= sign.shelterCheck) {
                        sign.shelterCheck = time + 100L;
                        sign.sheltered = level.dimensionType().hasSkyLight() && !level.canSeeSky(BlockPos.of(sign.key).above(2));
                     }

                     sign.spring.step();
                  }
               }

               float push = SwingingSignsClient.config().pushStrength();
               if (!(push <= 0.0F)) {
                  for (Entity entity : level.entitiesForRendering()) {
                     if (entity != null && !entity.isSpectator() && !(entity instanceof Display) && entity.getVehicle() == null) {
                        double dx = entity.getX() - entity.xo;
                        double dz = entity.getZ() - entity.zo;
                        if (!(dx * dx + dz * dz < 9.0E-6)) {
                           AABB box = entity.getBoundingBox();
                           int minX = (int)Math.floor(box.minX - 0.15);
                           int maxX = (int)Math.floor(box.maxX + 0.15);
                           int minY = (int)Math.floor(box.minY);
                           int maxY = (int)Math.floor(box.maxY + 0.2);
                           int minZ = (int)Math.floor(box.minZ - 0.15);
                           int maxZ = (int)Math.floor(box.maxZ + 0.15);
                           if ((long)(maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1) <= 64L) {
                              for (int x = minX; x <= maxX; x++) {
                                 for (int y = minY; y <= maxY; y++) {
                                    for (int z = minZ; z <= maxZ; z++) {
                                       Swing.SignState sign = SIGNS.get(BlockPos.asLong(x, y, z));
                                       if (sign != null) {
                                          AABB zone = new AABB(x - 0.15, y - 0.2, z - 0.15, x + 1.15, y + 1.0, z + 1.15);
                                          if (zone.intersects(box)) {
                                             sign.spring.drag(SwayMath.pushTarget(dx, dz, sign.yaw, push), 0.35F);
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         if (!SIGNS.isEmpty() || lastLevel != null) {
            clear();
         }
      }
   }

   public static int tracked() {
      return SIGNS.size();
   }

   public static SignSpring spring(BlockPos pos) {
      Swing.SignState sign = SIGNS.get(pos.asLong());
      return sign == null ? null : sign.spring;
   }

   private static final class SignState {
      final long key;
      final int seed;
      final SignSpring spring = new SignSpring();
      float yaw;
      long lastSeen;
      long shelterCheck;
      boolean sheltered;

      SignState(long key, float yaw) {
         this.key = key;
         this.seed = SwayMath.seed(key);
         this.yaw = yaw;
      }
   }
}

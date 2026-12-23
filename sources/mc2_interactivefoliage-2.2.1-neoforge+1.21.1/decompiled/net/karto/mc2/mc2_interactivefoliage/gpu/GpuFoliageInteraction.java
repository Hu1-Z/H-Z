package net.karto.mc2.mc2_interactivefoliage.gpu;

import com.github.razorplay01.sway.api.behavior.context.SwayBehaviorContext;
import com.github.razorplay01.sway.client.SwayData;
import com.github.razorplay01.sway.client.SwayEngine;
import com.github.razorplay01.sway.config.SwayConfig;
import com.mojang.blaze3d.platform.GlStateManager;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

public final class GpuFoliageInteraction {
   static final int MAX_CELLS = 128;
   static final String UNIFORM = "FoliageInteraction";
   public static final double PLANT_HITBOX_SCALE = 1.5;
   private static final float PUSH_BOOST = 1.5F;
   private static final float SWAY_PUSH_CAP = 2.0F;
   private static final float MAX_SLIDER_INTENSITY = 2.0F;
   private static final float CELL_STIFFNESS = 90.0F;
   private static final float CELL_DAMPING = 7.0F;
   private static final float CELL_SETTLED = 0.005F;
   private static final Map<BlockPos, SwayData> SWAY_FORCES = findSwayForces();
   private static final Map<BlockPos, GpuFoliageInteraction.Cell> CELLS = new HashMap<>();
   private static final double CELL_REACH_SQ = 65536.0;
   private static final List<GpuFoliageInteraction.Cell> NEAREST = new ArrayList<>();
   private static final Comparator<GpuFoliageInteraction.Cell> BY_DISTANCE = Comparator.comparingDouble(cell -> cell.distanceSq);
   private static final float[] CELL_POSITIONS = new float[512];
   private static final float[] CELL_FORCES = new float[512];
   private static final float[] CELL_BOUNDS = new float[6];
   private static long lastNanos;
   private static final int LEGACY_VEC4_START = 16;
   private static final int LEGACY_BUFFER_SIZE = 4144;
   private static ByteBuffer legacyData;
   private static int legacyBuffer;
   private static final Map<BlockPos, SwayData> PLOT_FORCES = new HashMap<>();
   private static Method processBlock;
   private static boolean processBlockSought;
   private static Entity standIn;

   static Map<BlockPos, SwayData> swayForces() {
      return SWAY_FORCES;
   }

   private GpuFoliageInteraction() {
   }

   public static AABB plantHitbox(AABB hitbox) {
      double growX = (hitbox.maxX - hitbox.minX) * 0.5 * 0.5;
      double growZ = (hitbox.maxZ - hitbox.minZ) * 0.5 * 0.5;
      return hitbox.inflate(growX, 0.0, growZ);
   }

   public static float plantPushIntensity(float intensity) {
      return intensity * 1.5F;
   }

   static void reset() {
      CELLS.clear();
      lastNanos = 0L;
   }

   private static int update(Vec3 camera) {
      long now = System.nanoTime();
      float delta = lastNanos == 0L ? 0.0F : Math.min((float)(now - lastNanos) / 1.0E9F, 0.1F);
      lastNanos = now;
      Arrays.fill(CELL_POSITIONS, 0.0F);
      Arrays.fill(CELL_FORCES, 0.0F);
      Arrays.fill(CELL_BOUNDS, 0.0F);
      if (!SwayConfig.INSTANCE.enabled) {
         CELLS.clear();
         return 0;
      } else {
         followSway(delta);
         return collectCells(camera);
      }
   }

   private static void followSway(float delta) {
      for (GpuFoliageInteraction.Cell cell : CELLS.values()) {
         cell.touched = false;
         cell.targetX = 0.0F;
         cell.targetZ = 0.0F;
      }

      followForces(SWAY_FORCES);
      followForces(PLOT_FORCES);
      stepSprings(delta);
   }

   private static void followForces(Map<BlockPos, SwayData> forces) {
      for (Entry<BlockPos, SwayData> entry : forces.entrySet()) {
         SwayData force = entry.getValue();
         if (!(force.intensity < 0.01F)) {
            GpuFoliageInteraction.Cell cell = CELLS.get(entry.getKey());
            if (cell == null) {
               cell = new GpuFoliageInteraction.Cell(entry.getKey().immutable());
               CELLS.put(cell.pos, cell);
            }

            cell.touched = true;
            cell.targetX = force.nx * force.intensity;
            cell.targetZ = force.nz * force.intensity;
         }
      }
   }

   private static void stepSprings(float delta) {
      Iterator<GpuFoliageInteraction.Cell> iterator = CELLS.values().iterator();

      while (iterator.hasNext()) {
         GpuFoliageInteraction.Cell cell = iterator.next();
         cell.velocityX = cell.velocityX + ((cell.targetX - cell.pushX) * 90.0F - cell.velocityX * 7.0F) * delta;
         cell.velocityZ = cell.velocityZ + ((cell.targetZ - cell.pushZ) * 90.0F - cell.velocityZ * 7.0F) * delta;
         cell.pushX = cell.pushX + cell.velocityX * delta;
         cell.pushZ = cell.pushZ + cell.velocityZ * delta;
         if (!cell.touched
            && Math.abs(cell.pushX) < 0.005F
            && Math.abs(cell.pushZ) < 0.005F
            && Math.abs(cell.velocityX) < 0.005F
            && Math.abs(cell.velocityZ) < 0.005F) {
            iterator.remove();
         }
      }
   }

   private static int collectCells(Vec3 camera) {
      float limit = 2.0F * Math.min(SwayConfig.INSTANCE.intensity, 2.0F);
      NEAREST.clear();

      for (GpuFoliageInteraction.Cell cell : CELLS.values()) {
         double dx = cell.pos.getX() + 0.5 - camera.x;
         double dy = cell.pos.getY() + 0.5 - camera.y;
         double dz = cell.pos.getZ() + 0.5 - camera.z;
         cell.distanceSq = dx * dx + dy * dy + dz * dz;
         if (cell.distanceSq < 65536.0) {
            NEAREST.add(cell);
         }
      }

      NEAREST.sort(BY_DISTANCE);
      int count = Math.min(NEAREST.size(), 128);

      for (int i = 0; i < count; i++) {
         GpuFoliageInteraction.Cell cell = NEAREST.get(i);
         float x = (float)(cell.pos.getX() - camera.x);
         float y = (float)(cell.pos.getY() - camera.y);
         float z = (float)(cell.pos.getZ() - camera.z);
         CELL_POSITIONS[i * 4] = x;
         CELL_POSITIONS[i * 4 + 1] = y;
         CELL_POSITIONS[i * 4 + 2] = z;
         CELL_FORCES[i * 4] = cell.pushX;
         CELL_FORCES[i * 4 + 1] = cell.pushZ;
         CELL_FORCES[i * 4 + 2] = limit;
         if (i == 0) {
            CELL_BOUNDS[0] = CELL_BOUNDS[3] = x;
            CELL_BOUNDS[1] = CELL_BOUNDS[4] = y;
            CELL_BOUNDS[2] = CELL_BOUNDS[5] = z;
         } else {
            CELL_BOUNDS[0] = Math.min(CELL_BOUNDS[0], x);
            CELL_BOUNDS[1] = Math.min(CELL_BOUNDS[1], y);
            CELL_BOUNDS[2] = Math.min(CELL_BOUNDS[2], z);
            CELL_BOUNDS[3] = Math.max(CELL_BOUNDS[3], x);
            CELL_BOUNDS[4] = Math.max(CELL_BOUNDS[4], y);
            CELL_BOUNDS[5] = Math.max(CELL_BOUNDS[5], z);
         }
      }

      return count;
   }

   private static Map<BlockPos, SwayData> findSwayForces() {
      try {
         Field current = SwayEngine.class.getDeclaredField("CURRENT");
         current.setAccessible(true);
         return (Map<BlockPos, SwayData>)current.get(null);
      } catch (ReflectiveOperationException | RuntimeException e) {
         ModTemplate.LOGGER.warn("Could not read Sway's forces; foliage drawn on the GPU will not react to entities", e);
         return Map.of();
      }
   }

   static void uploadLegacy(Vec3 camera, int binding) {
      ByteBuffer data = legacyCells(camera);
      if (legacyBuffer == 0) {
         legacyBuffer = GlStateManager._glGenBuffers();
         GL15.glBindBuffer(35345, legacyBuffer);
         GL15.glBufferData(35345, 4144L, 35048);
      }

      GL15.glBindBuffer(35345, legacyBuffer);
      GL15.glBufferSubData(35345, 0L, data);
      GL30.glBindBufferBase(35345, binding, legacyBuffer);
   }

   static void beginPlotForces() {
      PLOT_FORCES.clear();
   }

   static void pushPlot(ClientLevel level, AABB box) {
      try {
         if (!processBlockSought) {
            processBlockSought = true;
            processBlock = SwayEngine.class
               .getDeclaredMethod(
                  "processBlock", MutableBlockPos.class, ClientLevel.class, Entity.class, SwayBehaviorContext.class, Map.class, float.class, float.class
               );
            processBlock.setAccessible(true);
         }

         if (processBlock == null) {
            return;
         }

         if (standIn == null || standIn.level() != level) {
            standIn = new Marker(EntityType.MARKER, level);
         }

         standIn.setPos((box.minX + box.maxX) * 0.5, box.minY, (box.minZ + box.maxZ) * 0.5);
         standIn.setBoundingBox(box);
         SwayBehaviorContext context = new SwayBehaviorContext(level, standIn, SwayConfig.INSTANCE, 0.016F);
         float radius = SwayConfig.INSTANCE.influenceRadius;
         int reach = (int)Math.ceil(radius);
         MutableBlockPos pos = new MutableBlockPos();

         for (int x = (int)Math.floor(box.minX - reach); x <= (int)Math.floor(box.maxX + reach); x++) {
            for (int z = (int)Math.floor(box.minZ - reach); z <= (int)Math.floor(box.maxZ + reach); z++) {
               for (int y = (int)Math.floor(box.minY - reach); y <= (int)Math.floor(box.maxY + reach); y++) {
                  pos.set(x, y, z);
                  processBlock.invoke(null, pos, level, standIn, context, PLOT_FORCES, radius, SwayConfig.INSTANCE.intensity);
               }
            }
         }
      } catch (ReflectiveOperationException | RuntimeException e) {
         processBlock = null;
         ModTemplate.LOGGER.warn("Sway's forces can't be worked out for the plants of Sable's sub-levels; they sway but are not pushed", e);
      }
   }

   static ByteBuffer legacyCells(Vec3 camera) {
      int cellCount = update(camera);
      if (legacyData == null) {
         legacyData = MemoryUtil.memCalloc(4144);
      }

      ByteBuffer data = legacyData;
      data.putInt(0, cellCount);
      putVec4(data, 0, CELL_BOUNDS[0], CELL_BOUNDS[1], CELL_BOUNDS[2], 0.0F);
      putVec4(data, 1, CELL_BOUNDS[3], CELL_BOUNDS[4], CELL_BOUNDS[5], 0.0F);

      for (int i = 0; i < 128; i++) {
         int at = i * 4;
         putVec4(data, 2 + i, CELL_POSITIONS[at], CELL_POSITIONS[at + 1], CELL_POSITIONS[at + 2], CELL_POSITIONS[at + 3]);
         putVec4(data, 130 + i, CELL_FORCES[at], CELL_FORCES[at + 1], CELL_FORCES[at + 2], CELL_FORCES[at + 3]);
      }

      return data;
   }

   private static void putVec4(ByteBuffer data, int vec4, float x, float y, float z, float w) {
      int at = 16 + vec4 * 16;
      data.putFloat(at, x).putFloat(at + 4, y).putFloat(at + 8, z).putFloat(at + 12, w);
   }

   private static final class Cell {
      final BlockPos pos;
      float pushX;
      float pushZ;
      float velocityX;
      float velocityZ;
      float targetX;
      float targetZ;
      boolean touched;
      double distanceSq;

      Cell(BlockPos pos) {
         this.pos = pos;
      }
   }
}

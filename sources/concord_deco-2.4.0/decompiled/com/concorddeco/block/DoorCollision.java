package com.concorddeco.block;

import com.concorddeco.block.entity.ReinforcedDoorBlockEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class DoorCollision {
   private static final double REACH = 4.0;
   private static final Map<Level, Map<Long, Set<ReinforcedDoorBlockEntity>>> LEVELS = Collections.synchronizedMap(new WeakHashMap<>());

   private DoorCollision() {
   }

   private static Map<Long, Set<ReinforcedDoorBlockEntity>> chunks(Level level) {
      return LEVELS.computeIfAbsent(level, key -> new HashMap<>());
   }

   public static void add(ReinforcedDoorBlockEntity door) {
      Level level = door.getLevel();
      if (level != null) {
         chunks(level).computeIfAbsent(ChunkPos.asLong(door.getBlockPos()), key -> Collections.newSetFromMap(new IdentityHashMap<>())).add(door);
      }
   }

   public static void remove(ReinforcedDoorBlockEntity door) {
      Level level = door.getLevel();
      Map<Long, Set<ReinforcedDoorBlockEntity>> chunks = level == null ? null : LEVELS.get(level);
      if (chunks != null) {
         long key = ChunkPos.asLong(door.getBlockPos());
         Set<ReinforcedDoorBlockEntity> doors = chunks.get(key);
         if (doors != null && doors.remove(door) && doors.isEmpty()) {
            chunks.remove(key);
         }
      }
   }

   public static List<VoxelShape> withLeaves(Level level, Entity entity, AABB area, List<VoxelShape> shapes) {
      Map<Long, Set<ReinforcedDoorBlockEntity>> chunks = LEVELS.get(level);
      if (chunks != null && !chunks.isEmpty()) {
         AABB reach = area.inflate(4.0);
         List<VoxelShape> result = null;

         for (int x = Mth.floor(reach.minX) >> 4; x <= Mth.floor(reach.maxX) >> 4; x++) {
            for (int z = Mth.floor(reach.minZ) >> 4; z <= Mth.floor(reach.maxZ) >> 4; z++) {
               Set<ReinforcedDoorBlockEntity> doors = chunks.get(ChunkPos.asLong(x, z));
               if (doors != null) {
                  for (ReinforcedDoorBlockEntity door : doors) {
                     BlockState state = door.getBlockState();
                     if (!door.isRemoved()
                        && state.getBlock() instanceof ReinforcedDoorBlock block
                        && (Boolean)state.getValue(ReinforcedDoorBlock.OPEN)
                        && reach.contains(door.getBlockPos().getCenter())) {
                        for (AABB box : block.openLeafBoxes(state, door.getBlockPos())) {
                           if (box.intersects(area)) {
                              if (result == null) {
                                 result = new ArrayList<>(shapes);
                              }

                              result.add(Shapes.create(box));
                           }
                        }
                     }
                  }
               }
            }
         }

         return result == null ? shapes : result;
      } else {
         return shapes;
      }
   }
}

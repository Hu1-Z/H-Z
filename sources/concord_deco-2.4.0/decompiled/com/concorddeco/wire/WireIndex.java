package com.concorddeco.wire;

import com.concorddeco.block.entity.WirePostBlockEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class WireIndex {
   private static final Map<Level, Map<Long, Set<WirePostBlockEntity>>> LEVELS = Collections.synchronizedMap(new WeakHashMap<>());

   private WireIndex() {
   }

   private static Map<Long, Set<WirePostBlockEntity>> chunks(Level level) {
      return LEVELS.computeIfAbsent(level, key -> new HashMap<>());
   }

   public static void add(WirePostBlockEntity post) {
      Level level = post.getLevel();
      if (level != null) {
         chunks(level).computeIfAbsent(ChunkPos.asLong(post.getBlockPos()), key -> Collections.newSetFromMap(new IdentityHashMap<>())).add(post);
      }
   }

   public static void remove(WirePostBlockEntity post) {
      Level level = post.getLevel();
      if (level != null) {
         Map<Long, Set<WirePostBlockEntity>> chunks = LEVELS.get(level);
         if (chunks != null) {
            long key = ChunkPos.asLong(post.getBlockPos());
            Set<WirePostBlockEntity> posts = chunks.get(key);
            if (posts != null && posts.remove(post) && posts.isEmpty()) {
               chunks.remove(key);
            }
         }
      }
   }

   public static List<WirePostBlockEntity> near(Level level, AABB area) {
      Map<Long, Set<WirePostBlockEntity>> chunks = LEVELS.get(level);
      if (chunks != null && !chunks.isEmpty()) {
         AABB reach = area.inflate(6.0);
         List<WirePostBlockEntity> found = new ArrayList<>();

         for (int x = Mth.floor(reach.minX) >> 4; x <= Mth.floor(reach.maxX) >> 4; x++) {
            for (int z = Mth.floor(reach.minZ) >> 4; z <= Mth.floor(reach.maxZ) >> 4; z++) {
               Set<WirePostBlockEntity> posts = chunks.get(ChunkPos.asLong(x, z));
               if (posts != null) {
                  for (WirePostBlockEntity post : posts) {
                     BlockPos pos = post.getBlockPos();
                     if (!post.isRemoved() && reach.contains(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)) {
                        found.add(post);
                     }
                  }
               }
            }
         }

         return found;
      } else {
         return List.of();
      }
   }
}

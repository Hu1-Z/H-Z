package net.geforcemods.securitycraft.misc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.blockentities.SecureRedstoneInterfaceBlockEntity;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.blockentities.SonicSecuritySystemBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BlockEntityTracker<BE extends BlockEntity> {
   public static final BlockEntityTracker<SonicSecuritySystemBlockEntity> SONIC_SECURITY_SYSTEM = new BlockEntityTracker<>(be -> 30);
   public static final BlockEntityTracker<BlockChangeDetectorBlockEntity> BLOCK_CHANGE_DETECTOR = new BlockEntityTracker<>(be -> be.getRange());
   public static final BlockEntityTracker<RiftStabilizerBlockEntity> RIFT_STABILIZER = new BlockEntityTracker<>(RiftStabilizerBlockEntity::getRange);
   public static final BlockEntityTracker<SecureRedstoneInterfaceBlockEntity> SECURE_REDSTONE_INTERFACE_SENDER = new BlockEntityTracker<>(
      SecureRedstoneInterfaceBlockEntity::getSenderRange
   );
   public static final BlockEntityTracker<SecureRedstoneInterfaceBlockEntity> SECURE_REDSTONE_INTERFACE_RECEIVER = new BlockEntityTracker<>(
      be -> Integer.MAX_VALUE
   );
   public static final BlockEntityTracker<SecurityCameraBlockEntity> FRAME_VIEWED_SECURITY_CAMERAS = new BlockEntityTracker<>(be -> 0);
   private final Map<ResourceKey<Level>, Collection<BlockPos>> trackedBlockEntities = new ConcurrentHashMap<>();
   private final Function<BE, Integer> range;

   private BlockEntityTracker(Function<BE, Integer> range) {
      this.range = range;
   }

   public void track(BE be) {
      this.getTrackedBlockEntities(be.getLevel()).add(be.getBlockPos().immutable());
   }

   public void stopTracking(BE be) {
      this.getTrackedBlockEntities(be.getLevel()).remove(be.getBlockPos());
   }

   public void clear() {
      this.trackedBlockEntities.clear();
   }

   public List<BE> getBlockEntitiesInRange(Level level, BlockPos pos) {
      return this.getBlockEntitiesInRange(level, new Vec3(pos.getX(), pos.getY(), pos.getZ()));
   }

   public List<BE> getBlockEntitiesInRange(Level level, Vec3 pos) {
      return this.getBlockEntitiesWithCondition(level, be -> this.canReach(be, pos));
   }

   public List<BE> getBlockEntitiesAround(Level level, BlockPos pos, int range) {
      return this.iterate(level, (list, bePos) -> {
         if (this.isInRange(pos, range, new Vec3(bePos.getX(), bePos.getY(), bePos.getZ()))) {
            list.add((BE)level.getBlockEntity(bePos));
         }
      });
   }

   public List<BE> getBlockEntitiesWithCondition(Level level, Predicate<BE> condition) {
      return this.iterate(level, (list, bePos) -> {
         BE be = (BE)level.getBlockEntity(bePos);
         if (be != null && condition.test(be)) {
            list.add(be);
         }
      });
   }

   private List<BE> iterate(Level level, BiConsumer<List<BE>, BlockPos> listAdder) {
      Collection<BlockPos> blockEntities = this.getTrackedBlockEntities(level);
      List<BE> returnValue = new ArrayList<>();
      Iterator<BlockPos> it = blockEntities.iterator();

      while (true) {
         while (true) {
            if (!it.hasNext()) {
               return returnValue;
            }

            BlockPos bePos = it.next();
            if (bePos == null) {
               break;
            }

            try {
               listAdder.accept(returnValue, bePos);
            } catch (Exception var8) {
               break;
            }
         }

         it.remove();
      }
   }

   public Collection<BlockPos> getTrackedBlockEntities(Level level) {
      Collection<BlockPos> blockEntities = this.trackedBlockEntities.get(level.dimension());
      if (blockEntities == null) {
         blockEntities = ConcurrentHashMap.newKeySet();
         this.trackedBlockEntities.put(level.dimension(), blockEntities);
      }

      return blockEntities;
   }

   public boolean canReach(BE be, Vec3 pos) {
      return this.isInRange(be.getBlockPos(), this.range.apply(be), pos);
   }

   public boolean isInRange(BlockPos around, int range, Vec3 pos) {
      AABB testRange = new AABB(around).inflate(range);
      return testRange.minX <= pos.x
         && testRange.minY <= pos.y
         && testRange.minZ <= pos.z
         && testRange.maxX >= pos.x
         && testRange.maxY >= pos.y
         && testRange.maxZ >= pos.z;
   }
}

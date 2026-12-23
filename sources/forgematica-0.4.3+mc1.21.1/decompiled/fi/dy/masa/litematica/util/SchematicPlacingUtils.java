package fi.dy.masa.litematica.util;

import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.container.LitematicaBlockStateContainer;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import fi.dy.masa.litematica.world.WorldSchematic;
import fi.dy.masa.malilib.util.IntBoundingBox;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.ticks.ScheduledTick;

public class SchematicPlacingUtils {
   public static boolean placeToWorldWithinChunk(
      Level world, ChunkPos chunkPos, SchematicPlacement schematicPlacement, ReplaceBehavior replace, PasteLayerBehavior layerBehavior, boolean notifyNeighbors
   ) {
      LitematicaSchematic schematic = schematicPlacement.getSchematic();
      Set<String> regionsTouchingChunk = schematicPlacement.getRegionsTouchingChunk(chunkPos.x, chunkPos.z);
      BlockPos origin = schematicPlacement.getOrigin();
      boolean allSuccess = true;
      if (world instanceof WorldSchematic && layerBehavior != PasteLayerBehavior.ALL) {
         layerBehavior = PasteLayerBehavior.ALL;
      }

      try {
         if (!notifyNeighbors) {
            WorldUtils.setShouldPreventBlockUpdates(world, true);
         }

         for (String regionName : regionsTouchingChunk) {
            LitematicaBlockStateContainer container = schematic.getSubRegionContainer(regionName);
            if (container == null) {
               allSuccess = false;
            } else {
               SubRegionPlacement placement = schematicPlacement.getRelativeSubRegionPlacement(regionName);
               if (placement.isEnabled()) {
                  Map<BlockPos, CompoundTag> blockEntityMap = schematic.getBlockEntityMapForRegion(regionName);
                  Map<BlockPos, ScheduledTick<Block>> scheduledBlockTicks = schematic.getScheduledBlockTicksForRegion(regionName);
                  Map<BlockPos, ScheduledTick<Fluid>> scheduledFluidTicks = schematic.getScheduledFluidTicksForRegion(regionName);
                  if (!placeBlocksWithinChunk(
                     world,
                     chunkPos,
                     regionName,
                     container,
                     blockEntityMap,
                     origin,
                     schematicPlacement,
                     placement,
                     scheduledBlockTicks,
                     scheduledFluidTicks,
                     replace,
                     layerBehavior,
                     notifyNeighbors
                  )) {
                     allSuccess = false;
                     Litematica.LOGGER
                        .warn("Invalid/missing schematic data in schematic '{}' for sub-region '{}'", schematic.getMetadata().getName(), regionName);
                  }

                  List<LitematicaSchematic.EntityInfo> entityList = schematic.getEntityListForRegion(regionName);
                  if (!schematicPlacement.ignoreEntities() && !placement.ignoreEntities() && entityList != null) {
                     placeEntitiesToWorldWithinChunk(world, chunkPos, entityList, origin, schematicPlacement, placement, layerBehavior);
                  }
               }
            }
         }
      } finally {
         WorldUtils.setShouldPreventBlockUpdates(world, false);
      }

      return allSuccess;
   }

   public static boolean placeBlocksWithinChunk(
      Level world,
      ChunkPos chunkPos,
      String regionName,
      LitematicaBlockStateContainer container,
      Map<BlockPos, CompoundTag> blockEntityMap,
      BlockPos origin,
      SchematicPlacement schematicPlacement,
      SubRegionPlacement placement,
      @Nullable Map<BlockPos, ScheduledTick<Block>> scheduledBlockTicks,
      @Nullable Map<BlockPos, ScheduledTick<Fluid>> scheduledFluidTicks,
      ReplaceBehavior replace,
      PasteLayerBehavior layerBehavior,
      boolean notifyNeighbors
   ) {
      IntBoundingBox bounds = schematicPlacement.getBoxWithinChunkForRegion(regionName, chunkPos.x, chunkPos.z);
      Vec3i regionSize = schematicPlacement.getSchematic().getAreaSizeAsVec3i(regionName);
      if (bounds != null && container != null && blockEntityMap != null && regionSize != null) {
         BlockPos regionPos = placement.getPos();
         BlockPos posEndRel = new BlockPos(PositionUtils.getRelativeEndPositionFromAreaSize(regionSize)).offset(regionPos);
         BlockPos posMinRel = PositionUtils.getMinCorner(regionPos, posEndRel);
         BlockPos regionPosTransformed = PositionUtils.getTransformedBlockPos(regionPos, schematicPlacement.getMirror(), schematicPlacement.getRotation());
         BlockPos boxMinRel = new BlockPos(
            bounds.minX - origin.getX() - regionPosTransformed.getX(), 0, bounds.minZ - origin.getZ() - regionPosTransformed.getZ()
         );
         BlockPos boxMaxRel = new BlockPos(
            bounds.maxX - origin.getX() - regionPosTransformed.getX(), 0, bounds.maxZ - origin.getZ() - regionPosTransformed.getZ()
         );
         boxMinRel = PositionUtils.getReverseTransformedBlockPos(boxMinRel, placement.getMirror(), placement.getRotation());
         boxMaxRel = PositionUtils.getReverseTransformedBlockPos(boxMaxRel, placement.getMirror(), placement.getRotation());
         boxMinRel = PositionUtils.getReverseTransformedBlockPos(boxMinRel, schematicPlacement.getMirror(), schematicPlacement.getRotation());
         boxMaxRel = PositionUtils.getReverseTransformedBlockPos(boxMaxRel, schematicPlacement.getMirror(), schematicPlacement.getRotation());
         boxMinRel = boxMinRel.subtract(posMinRel.subtract(regionPos));
         boxMaxRel = boxMaxRel.subtract(posMinRel.subtract(regionPos));
         BlockPos posMin = PositionUtils.getMinCorner(boxMinRel, boxMaxRel);
         BlockPos posMax = PositionUtils.getMaxCorner(boxMinRel, boxMaxRel);
         BlockPos totalRegionPosTransformed = regionPosTransformed.offset(origin);
         int startX = posMin.getX();
         int startZ = posMin.getZ();
         int endX = posMax.getX();
         int endZ = posMax.getZ();
         int startY = 0;
         int endY = Math.abs(regionSize.getY()) - 1;
         MutableBlockPos posMutable = new MutableBlockPos();
         if (startX >= 0 && startZ >= 0 && endX < container.getSize().getX() && endZ < container.getSize().getZ()) {
            Rotation rotationCombined = schematicPlacement.getRotation().getRotated(placement.getRotation());
            Mirror mirrorMain = schematicPlacement.getMirror();
            BlockState barrier = Blocks.BARRIER.defaultBlockState();
            Mirror mirrorSub = placement.getMirror();
            boolean ignoreInventories = Configs.Generic.PASTE_IGNORE_INVENTORY.getBooleanValue();
            if (mirrorSub != Mirror.NONE
               && (schematicPlacement.getRotation() == Rotation.CLOCKWISE_90 || schematicPlacement.getRotation() == Rotation.COUNTERCLOCKWISE_90)) {
               mirrorSub = mirrorSub == Mirror.FRONT_BACK ? Mirror.LEFT_RIGHT : Mirror.FRONT_BACK;
            }

            int posMinRelMinusRegX = posMinRel.getX() - regionPos.getX();
            int posMinRelMinusRegY = posMinRel.getY() - regionPos.getY();
            int posMinRelMinusRegZ = posMinRel.getZ() - regionPos.getZ();

            for (int y = 0; y <= endY; y++) {
               for (int z = startZ; z <= endZ; z++) {
                  for (int x = startX; x <= endX; x++) {
                     BlockState state = container.get(x, y, z);
                     if (state.getBlock() != Blocks.STRUCTURE_VOID) {
                        posMutable.set(x, y, z);
                        CompoundTag teNBT = blockEntityMap.get(posMutable);
                        BlockPos origPos = posMutable.immutable();
                        posMutable.set(posMinRelMinusRegX + x, posMinRelMinusRegY + y, posMinRelMinusRegZ + z);
                        BlockPos pos = PositionUtils.getTransformedPlacementPosition(posMutable, schematicPlacement, placement);
                        pos = pos.offset(totalRegionPosTransformed);
                        if (shouldPasteBlock(pos, layerBehavior)) {
                           BlockState stateOld = world.getBlockState(pos);
                           if ((replace != ReplaceBehavior.NONE || stateOld.isAir()) && (replace != ReplaceBehavior.WITH_NON_AIR || !state.isAir())) {
                              if (state.hasBlockEntity()
                                 && state.is(Blocks.CHEST)
                                 && !ignoreInventories
                                 && mirrorMain != Mirror.NONE
                                 && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                                 && Configs.Generic.FIX_CHEST_MIRROR.getBooleanValue()) {
                                 Direction facing = (Direction)state.getValue(ChestBlock.FACING);
                                 Axis axis = facing.getAxis();
                                 ChestType type = ((ChestType)state.getValue(ChestBlock.TYPE)).getOpposite();
                                 if (mirrorMain != Mirror.NONE && axis != Axis.Y) {
                                    Direction facingAdj = type == ChestType.LEFT ? facing.getCounterClockWise(Axis.Y) : facing.getClockWise(Axis.Y);
                                    BlockPos posAdj = origPos.relative(facingAdj);
                                    teNBT = blockEntityMap.getOrDefault(posAdj, teNBT).copy();
                                 }
                              }

                              if (mirrorMain != Mirror.NONE) {
                                 state = state.mirror(mirrorMain);
                              }

                              if (mirrorSub != Mirror.NONE) {
                                 state = state.mirror(mirrorSub);
                              }

                              if (rotationCombined != Rotation.NONE) {
                                 state = state.rotate(rotationCombined);
                              }

                              BlockEntity te = world.getBlockEntity(pos);
                              if (te != null) {
                                 if (te instanceof Container) {
                                    ((Container)te).clearContent();
                                 }

                                 world.setBlock(pos, barrier, 20);
                              }

                              if (world.setBlock(pos, state, 18) && teNBT != null) {
                                 te = world.getBlockEntity(pos);
                                 if (te != null) {
                                    teNBT = teNBT.copy();
                                    teNBT.putInt("x", pos.getX());
                                    teNBT.putInt("y", pos.getY());
                                    teNBT.putInt("z", pos.getZ());
                                    if (ignoreInventories) {
                                       teNBT.remove("Items");
                                    }

                                    try {
                                       te.loadWithComponents(teNBT, world.registryAccess());
                                       if (ignoreInventories && te instanceof Container) {
                                          ((Container)te).clearContent();
                                       }
                                    } catch (Exception e) {
                                       Litematica.LOGGER.warn("Failed to load BlockEntity data for {} @ {}", state, pos);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (world instanceof ServerLevel serverWorld) {
               IntBoundingBox box = new IntBoundingBox(startX, 0, startZ, endX, endY, endZ);
               if (scheduledBlockTicks != null && !scheduledBlockTicks.isEmpty()) {
                  LevelTicks<Block> scheduler = serverWorld.getBlockTicks();

                  for (Entry<BlockPos, ScheduledTick<Block>> entry : scheduledBlockTicks.entrySet()) {
                     BlockPos pos = entry.getKey();
                     if (box.containsPos(pos)) {
                        posMutable.set(posMinRelMinusRegX + pos.getX(), posMinRelMinusRegY + pos.getY(), posMinRelMinusRegZ + pos.getZ());
                        pos = PositionUtils.getTransformedPlacementPosition(posMutable, schematicPlacement, placement);
                        pos = pos.offset(totalRegionPosTransformed);
                        ScheduledTick<Block> tick = entry.getValue();
                        if (world.getBlockState(pos).getBlock() == tick.type()) {
                           scheduler.schedule(new ScheduledTick((Block)tick.type(), pos, tick.triggerTick(), tick.priority(), tick.subTickOrder()));
                        }
                     }
                  }
               }

               if (scheduledFluidTicks != null && !scheduledFluidTicks.isEmpty()) {
                  LevelTicks<Fluid> scheduler = serverWorld.getFluidTicks();

                  for (Entry<BlockPos, ScheduledTick<Fluid>> entry : scheduledFluidTicks.entrySet()) {
                     BlockPos pos = entry.getKey();
                     if (box.containsPos(pos)) {
                        posMutable.set(posMinRelMinusRegX + pos.getX(), posMinRelMinusRegY + pos.getY(), posMinRelMinusRegZ + pos.getZ());
                        pos = PositionUtils.getTransformedPlacementPosition(posMutable, schematicPlacement, placement);
                        pos = pos.offset(totalRegionPosTransformed);
                        ScheduledTick<Fluid> tick = entry.getValue();
                        if (world.getBlockState(pos).getFluidState().getType() == tick.type()) {
                           scheduler.schedule(new ScheduledTick((Fluid)tick.type(), pos, tick.triggerTick(), tick.priority(), tick.subTickOrder()));
                        }
                     }
                  }
               }
            }

            if (notifyNeighbors) {
               for (int y = 0; y <= endY; y++) {
                  for (int z = startZ; z <= endZ; z++) {
                     for (int x = startX; x <= endX; x++) {
                        posMutable.set(posMinRelMinusRegX + x, posMinRelMinusRegY + y, posMinRelMinusRegZ + z);
                        BlockPos pos = PositionUtils.getTransformedPlacementPosition(posMutable, schematicPlacement, placement);
                        pos = pos.offset(totalRegionPosTransformed);
                        world.blockUpdated(pos, world.getBlockState(pos).getBlock());
                     }
                  }
               }
            }

            return true;
         } else {
            System.out
               .printf(
                  "DEBUG ============= OUT OF BOUNDS - region: %s, sx: %d, sz: %d, ex: %d, ez: %d - size x: %d z: %d =============\n",
                  regionName,
                  startX,
                  startZ,
                  endX,
                  endZ,
                  container.getSize().getX(),
                  container.getSize().getZ()
               );
            return false;
         }
      } else {
         return false;
      }
   }

   private static void dumpBlockEntityMap(Map<BlockPos, CompoundTag> teMap) {
      System.out.print("DUMP TE-MAP:\n");

      for (BlockPos pos : teMap.keySet()) {
         CompoundTag nbt = teMap.get(pos);
         System.out.printf("  pos[%s]: %s\n", pos.toShortString(), nbt.toString());
      }

      System.out.print("DUMP TE-MAP -- END\n");
   }

   public static void placeEntitiesToWorldWithinChunk(
      Level world,
      ChunkPos chunkPos,
      List<LitematicaSchematic.EntityInfo> entityList,
      BlockPos origin,
      SchematicPlacement schematicPlacement,
      SubRegionPlacement placement,
      PasteLayerBehavior layerBehavior
   ) {
      BlockPos regionPos = placement.getPos();
      if (entityList != null) {
         BlockPos regionPosRelTransformed = PositionUtils.getTransformedBlockPos(regionPos, schematicPlacement.getMirror(), schematicPlacement.getRotation());
         int offX = regionPosRelTransformed.getX() + origin.getX();
         int offY = regionPosRelTransformed.getY() + origin.getY();
         int offZ = regionPosRelTransformed.getZ() + origin.getZ();
         double minX = chunkPos.x << 4;
         double minZ = chunkPos.z << 4;
         double maxX = (chunkPos.x << 4) + 16;
         double maxZ = (chunkPos.z << 4) + 16;
         Rotation rotationCombined = schematicPlacement.getRotation().getRotated(placement.getRotation());
         Mirror mirrorMain = schematicPlacement.getMirror();
         Mirror mirrorSub = placement.getMirror();
         if (mirrorSub != Mirror.NONE
            && (schematicPlacement.getRotation() == Rotation.CLOCKWISE_90 || schematicPlacement.getRotation() == Rotation.COUNTERCLOCKWISE_90)) {
            mirrorSub = mirrorSub == Mirror.FRONT_BACK ? Mirror.LEFT_RIGHT : Mirror.FRONT_BACK;
         }

         for (LitematicaSchematic.EntityInfo info : entityList) {
            Vec3 pos = info.posVec;
            pos = PositionUtils.getTransformedPosition(pos, schematicPlacement.getMirror(), schematicPlacement.getRotation());
            pos = PositionUtils.getTransformedPosition(pos, placement.getMirror(), placement.getRotation());
            double x = pos.x + offX;
            double y = pos.y + offY;
            double z = pos.z + offZ;
            float[] origRot = new float[2];
            if (shouldPasteEntity(new Vec3(x, y, z), layerBehavior) && x >= minX && x < maxX && z >= minZ && z < maxZ) {
               CompoundTag tag = info.nbt.copy();
               String id = tag.getString("id");
               if (id.equals("minecraft:glow_item_frame")
                  || id.equals("minecraft:item_frame")
                  || id.equals("minecraft:leash_knot")
                  || id.equals("minecraft:painting")) {
                  Vec3 p = fi.dy.masa.malilib.util.nbt.NbtUtils.readEntityPositionFromTag(tag);
                  if (p == null) {
                     p = new Vec3(x, y, z);
                     fi.dy.masa.malilib.util.nbt.NbtUtils.writeEntityPositionToTag(p, tag);
                  }

                  tag.putInt("TileX", (int)p.x);
                  tag.putInt("TileY", (int)p.y);
                  tag.putInt("TileZ", (int)p.z);
               }

               ListTag rotation = tag.getList("Rotation", 5);
               origRot[0] = rotation.getFloat(0);
               origRot[1] = rotation.getFloat(1);
               Entity entity = EntityUtils.createEntityAndPassengersFromNBT(tag, world);
               if (entity != null) {
                  rotateEntity(entity, x, y, z, rotationCombined, mirrorMain, mirrorSub);
                  if (entity instanceof LivingEntity living && living.isSleeping()) {
                     living.setSleepingPos(BlockPos.containing(x, y, z));
                  }

                  if (entity instanceof Painting paintingEntity) {
                     Direction right = paintingEntity.getDirection().getCounterClockWise();
                     if (((PaintingVariant)paintingEntity.getVariant().value()).width() % 2 == 0 && right.getAxisDirection() == AxisDirection.POSITIVE) {
                        x -= 1.0 * right.getStepX();
                        z -= 1.0 * right.getStepZ();
                     }

                     if (((PaintingVariant)paintingEntity.getVariant().value()).height() % 2 == 0) {
                        y--;
                     }

                     entity.setPos(x, y, z);
                  }

                  if (entity instanceof ItemFrame frameEntity
                     && frameEntity.getYRot() != origRot[0]
                     && (frameEntity.getXRot() == 90.0F || frameEntity.getXRot() == -90.0F)) {
                     frameEntity.setYRot(origRot[0]);
                  }

                  EntityUtils.spawnEntityAndPassengersInWorld(entity, world);
                  if (entity instanceof Display) {
                     entity.tick();
                  }
               }
            }
         }
      }
   }

   public static void rotateEntity(Entity entity, double x, double y, double z, Rotation rotationCombined, Mirror mirrorMain, Mirror mirrorSub) {
      float rotationYaw = entity.getYRot();
      if (mirrorMain != Mirror.NONE) {
         rotationYaw = entity.mirror(mirrorMain);
      }

      if (mirrorSub != Mirror.NONE) {
         rotationYaw = entity.mirror(mirrorSub);
      }

      if (rotationCombined != Rotation.NONE) {
         rotationYaw += entity.getYRot() - entity.rotate(rotationCombined);
      }

      entity.moveTo(x, y, z, rotationYaw, entity.getXRot());
      EntityUtils.setEntityRotations(entity, rotationYaw, entity.getXRot());
   }

   public static boolean shouldPasteBlock(BlockPos pos, PasteLayerBehavior layerBehavior) {
      return layerBehavior == PasteLayerBehavior.ALL ? true : DataManager.getRenderLayerRange().isPositionWithinRange(pos);
   }

   public static boolean shouldPasteEntity(Vec3 pos, PasteLayerBehavior layerBehavior) {
      return layerBehavior == PasteLayerBehavior.ALL ? true : DataManager.getRenderLayerRange().isPositionWithinRange((int)pos.x(), (int)pos.y(), (int)pos.z());
   }
}

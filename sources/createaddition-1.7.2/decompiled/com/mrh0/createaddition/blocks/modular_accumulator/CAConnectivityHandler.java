package com.mrh0.createaddition.blocks.modular_accumulator;

import com.mrh0.createaddition.energy.InternalEnergyStorage;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import javax.annotation.Nullable;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.apache.commons.lang3.tuple.Pair;

public class CAConnectivityHandler {
   public static <T extends BlockEntity & IMultiBlockEntityContainer> void formMulti(T be) {
      CAConnectivityHandler.SearchCache<T> cache = new CAConnectivityHandler.SearchCache<>();
      List<T> frontier = new ArrayList<>();
      frontier.add(be);
      formMulti(be.getType(), be.getLevel(), cache, frontier);
   }

   private static <T extends BlockEntity & IMultiBlockEntityContainer> void formMulti(
      BlockEntityType<?> type, BlockGetter level, CAConnectivityHandler.SearchCache<T> cache, List<T> frontier
   ) {
      PriorityQueue<Pair<Integer, T>> creationQueue = makeCreationQueue();
      Set<BlockPos> visited = new HashSet<>();
      Axis mainAxis = frontier.getFirst().getMainConnectionAxis();
      int minX = mainAxis == Axis.Y ? Integer.MAX_VALUE : Integer.MIN_VALUE;
      int minY = mainAxis != Axis.Y ? Integer.MAX_VALUE : Integer.MIN_VALUE;
      int minZ = mainAxis == Axis.Y ? Integer.MAX_VALUE : Integer.MIN_VALUE;

      for (T be : frontier) {
         BlockPos pos = be.getBlockPos();
         minX = Math.min(pos.getX(), minX);
         minY = Math.min(pos.getY(), minY);
         minZ = Math.min(pos.getZ(), minZ);
      }

      if (mainAxis == Axis.Y) {
         minX -= frontier.getFirst().getMaxWidth();
      }

      if (mainAxis != Axis.Y) {
         minY -= frontier.getFirst().getMaxWidth();
      }

      if (mainAxis == Axis.Y) {
         minZ -= frontier.getFirst().getMaxWidth();
      }

      while (!frontier.isEmpty()) {
         T part = (T)frontier.removeFirst();
         BlockPos partPos = part.getBlockPos();
         if (!visited.contains(partPos)) {
            visited.add(partPos);
            int amount = tryToFormNewMulti(part, cache, true);
            if (amount > 1) {
               creationQueue.add(Pair.of(amount, part));
            }

            for (Axis axis : Iterate.axes) {
               Direction dir = Direction.get(AxisDirection.NEGATIVE, axis);
               BlockPos next = partPos.relative(dir);
               if (next.getX() > minX && next.getY() > minY && next.getZ() > minZ && !visited.contains(next)) {
                  T nextBe = partAt(type, level, next);
                  if (nextBe != null && !nextBe.isRemoved()) {
                     frontier.add(nextBe);
                  }
               }
            }
         }
      }

      visited.clear();

      while (!creationQueue.isEmpty()) {
         Pair<Integer, T> next = creationQueue.poll();
         T toCreate = (T)next.getValue();
         if (!visited.contains(toCreate.getBlockPos())) {
            visited.add(toCreate.getBlockPos());
            tryToFormNewMulti(toCreate, cache, false);
         }
      }
   }

   private static <T extends BlockEntity & IMultiBlockEntityContainer> int tryToFormNewMulti(T be, CAConnectivityHandler.SearchCache<T> cache, boolean simulate) {
      int bestWidth = 1;
      int bestAmount = -1;
      if (!be.isController()) {
         return 0;
      }

      int radius = be.getMaxWidth();

      for (int w = 1; w <= radius; w++) {
         int amount = tryToFormNewMultiOfWidth(be, w, cache, true);
         if (amount >= bestAmount) {
            bestWidth = w;
            bestAmount = amount;
         }
      }

      if (!simulate) {
         int beWidth = be.getWidth();
         if (beWidth == bestWidth && beWidth * beWidth * be.getHeight() == bestAmount) {
            return bestAmount;
         }

         splitMultiAndInvalidate(be, cache, false);
         if (be instanceof ModularAccumulatorBlockEntity ienergy && ienergy.hasAccumulator()) {
            ienergy.setSize(0, bestAmount);
         }

         tryToFormNewMultiOfWidth(be, bestWidth, cache, false);
         be.preventConnectivityUpdate();
         be.setWidth(bestWidth);
         be.setHeight(bestAmount / bestWidth / bestWidth);
         be.notifyMultiUpdated();
      }

      return bestAmount;
   }

   private static <T extends BlockEntity & IMultiBlockEntityContainer> int tryToFormNewMultiOfWidth(
      T be, int width, CAConnectivityHandler.SearchCache<T> cache, boolean simulate
   ) {
      int amount = 0;
      int height = 0;
      BlockEntityType<?> type = be.getType();
      Level level = be.getLevel();
      if (level == null) {
         return 0;
      }

      BlockPos origin = be.getBlockPos();
      InternalEnergyStorage beEnergy = null;
      if (be instanceof ModularAccumulatorBlockEntity ienergy && ienergy.hasAccumulator()) {
         beEnergy = ienergy.getEnergy();
      }

      Axis axis = be.getMainConnectionAxis();

      label178:
      for (int yOffset = 0; yOffset < be.getMaxLength(axis, width); yOffset++) {
         for (int xOffset = 0; xOffset < width; xOffset++) {
            for (int zOffset = 0; zOffset < width; zOffset++) {
               BlockPos pos = switch (axis) {
                  case X -> origin.offset(yOffset, xOffset, zOffset);
                  case Y -> origin.offset(xOffset, yOffset, zOffset);
                  case Z -> origin.offset(xOffset, zOffset, yOffset);
                  default -> throw new MatchException(null, null);
               };
               Optional<T> part = cache.getOrCache(type, level, pos);
               if (part.isEmpty()) {
                  break label178;
               }

               T controller = (T)part.get();
               int otherWidth = controller.getWidth();
               if (otherWidth > width || otherWidth == width && controller.getHeight() == be.getMaxLength(axis, width)) {
                  break label178;
               }

               Axis conAxis = controller.getMainConnectionAxis();
               if (axis != conAxis) {
                  break label178;
               }

               BlockPos conPos = controller.getBlockPos();
               if (!conPos.equals(origin)
                  && (
                     axis == Axis.Y
                        ? conPos.getX() < origin.getX()
                           || conPos.getZ() < origin.getZ()
                           || conPos.getX() + otherWidth > origin.getX() + width
                           || conPos.getZ() + otherWidth > origin.getZ() + width
                        : axis == Axis.Z && conPos.getX() < origin.getX()
                           || conPos.getY() < origin.getY()
                           || axis == Axis.X && conPos.getZ() < origin.getZ()
                           || axis == Axis.Z && conPos.getX() + otherWidth > origin.getX() + width
                           || conPos.getY() + otherWidth > origin.getY() + width
                           || axis == Axis.X && conPos.getZ() + otherWidth > origin.getZ() + width
                  )) {
                  break label178;
               }

               if (controller instanceof ModularAccumulatorBlockEntity ienergyCon && ienergyCon.hasAccumulator()) {
               }
            }
         }

         amount += width * width;
         height++;
      }

      if (simulate) {
         return amount;
      }

      Object extraData = be.getExtraData();

      for (int yOffset = 0; yOffset < height; yOffset++) {
         for (int xOffset = 0; xOffset < width; xOffset++) {
            for (int zOffset = 0; zOffset < width; zOffset++) {
               BlockPos pos = switch (axis) {
                  case X -> origin.offset(yOffset, xOffset, zOffset);
                  case Y -> origin.offset(xOffset, yOffset, zOffset);
                  case Z -> origin.offset(xOffset, zOffset, yOffset);
                  default -> throw new MatchException(null, null);
               };
               T part = partAt(type, level, pos);
               if (part != null && part != be) {
                  extraData = be.modifyExtraData(extraData);
                  if (part instanceof ModularAccumulatorBlockEntity ienergyPart && ienergyPart.hasAccumulator()) {
                     InternalEnergyStorage storageAt = ienergyPart.getEnergy();
                     int energyAt = storageAt.getEnergyStored();
                     if (energyAt > 0 && be instanceof ModularAccumulatorBlockEntity ienergyBE && ienergyBE.hasAccumulator() && beEnergy != null) {
                        beEnergy.internalProduceEnergy(energyAt);
                     }

                     storageAt.internalConsumeEnergy(storageAt.getMaxEnergyStored());
                  }

                  splitMultiAndInvalidate(part, cache, false);
                  part.setController(origin);
                  part.preventConnectivityUpdate();
                  cache.put(pos, be);
                  part.setHeight(height);
                  part.setWidth(width);
                  part.notifyMultiUpdated();
               }
            }
         }
      }

      be.setExtraData(extraData);
      be.notifyMultiUpdated();
      return amount;
   }

   public static <T extends BlockEntity & IMultiBlockEntityContainer> void splitMulti(T be) {
      splitMultiAndInvalidate(be, null, false);
   }

   private static <T extends BlockEntity & IMultiBlockEntityContainer> void splitMultiAndInvalidate(
      T be, @Nullable CAConnectivityHandler.SearchCache<T> cache, boolean tryReconnect
   ) {
      Level level = be.getLevel();
      if (level != null) {
         be = (T)be.getControllerBE();
         if (be != null) {
            int height = be.getHeight();
            int width = be.getWidth();
            if (width != 1 || height != 1) {
               BlockPos origin = be.getBlockPos();
               List<T> frontier = new ArrayList<>();
               Axis axis = be.getMainConnectionAxis();
               int toDistribute = 0;
               int maxCapacity = 0;
               if (be instanceof ModularAccumulatorBlockEntity ienergyBE && ienergyBE.hasAccumulator()) {
                  toDistribute = ienergyBE.getEnergy().getEnergyStored();
                  maxCapacity = ienergyBE.getSize(0);
                  if (!be.isRemoved()) {
                     ienergyBE.getEnergy().internalConsumeEnergy(maxCapacity);
                  }

                  ienergyBE.setSize(0, 1);
               }

               for (int yOffset = 0; yOffset < height; yOffset++) {
                  for (int xOffset = 0; xOffset < width; xOffset++) {
                     for (int zOffset = 0; zOffset < width; zOffset++) {
                        BlockPos pos = switch (axis) {
                           case X -> origin.offset(yOffset, xOffset, zOffset);
                           case Y -> origin.offset(xOffset, yOffset, zOffset);
                           case Z -> origin.offset(xOffset, zOffset, yOffset);
                           default -> throw new MatchException(null, null);
                        };
                        T partAt = partAt(be.getType(), level, pos);
                        if (partAt != null && partAt.getController().equals(origin)) {
                           T controllerBE = (T)partAt.getControllerBE();
                           partAt.setExtraData(controllerBE == null ? null : controllerBE.getExtraData());
                           partAt.removeController(true);
                           if (partAt != be) {
                              InternalEnergyStorage tank = partAt instanceof ModularAccumulatorBlockEntity ienergyPart ? ienergyPart.getEnergy() : null;
                              int split = Math.min(maxCapacity, toDistribute);
                              int copy = split;
                              toDistribute -= split;
                              if (tank != null) {
                                 tank.internalProduceEnergy(copy);
                              }
                           }

                           if (tryReconnect) {
                              frontier.add(partAt);
                              partAt.preventConnectivityUpdate();
                           }

                           if (cache != null) {
                              cache.put(pos, partAt);
                           }
                        }
                     }
                  }
               }

               if (be instanceof ModularAccumulatorBlockEntity ienergyBE && ienergyBE.hasAccumulator()) {
                  ienergyBE.getEnergy().setEnergy(toDistribute);
               }

               if (be instanceof ModularAccumulatorBlockEntity ienergy && ienergy.hasAccumulator()) {
                  be.getLevel().invalidateCapabilities(be.getBlockPos());
               }

               if (tryReconnect) {
                  formMulti(be.getType(), level, cache == null ? new CAConnectivityHandler.SearchCache<>() : cache, frontier);
               }
            }
         }
      }
   }

   private static <T extends BlockEntity & IMultiBlockEntityContainer> PriorityQueue<Pair<Integer, T>> makeCreationQueue() {
      return new PriorityQueue<>((one, two) -> (Integer)two.getKey() - (Integer)one.getKey());
   }

   @Nullable
   public static <T extends BlockEntity & IMultiBlockEntityContainer> T partAt(BlockEntityType<?> type, BlockGetter level, BlockPos pos) {
      BlockEntity be = level.getBlockEntity(pos);
      return be != null && be.getType() == type && !be.isRemoved() ? checked(be) : null;
   }

   @Nullable
   private static <T extends BlockEntity & IMultiBlockEntityContainer> T checked(BlockEntity be) {
      return (T)(be instanceof IMultiBlockEntityContainer ? be : null);
   }

   public static <T extends BlockEntity & IMultiBlockEntityContainer> boolean isConnected(BlockGetter level, BlockPos pos, BlockPos other) {
      T one = checked(level.getBlockEntity(pos));
      T two = checked(level.getBlockEntity(other));
      return one != null && two != null ? one.getController().equals(two.getController()) : false;
   }

   private static class SearchCache<T extends BlockEntity & IMultiBlockEntityContainer> {
      Map<BlockPos, Optional<T>> controllerMap = new HashMap<>();

      public SearchCache() {
      }

      void put(BlockPos pos, T target) {
         this.controllerMap.put(pos, Optional.of(target));
      }

      void putEmpty(BlockPos pos) {
         this.controllerMap.put(pos, Optional.empty());
      }

      boolean hasVisited(BlockPos pos) {
         return this.controllerMap.containsKey(pos);
      }

      Optional<T> getOrCache(BlockEntityType<?> type, BlockGetter level, BlockPos pos) {
         if (this.hasVisited(pos)) {
            return this.controllerMap.get(pos);
         } else {
            T partAt = CAConnectivityHandler.partAt(type, level, pos);
            if (partAt == null) {
               this.putEmpty(pos);
               return Optional.empty();
            } else {
               T controller = CAConnectivityHandler.checked(level.getBlockEntity(partAt.getController()));
               if (controller == null) {
                  this.putEmpty(pos);
                  return Optional.empty();
               } else {
                  this.put(pos, controller);
                  return Optional.of(controller);
               }
            }
         }
      }
   }
}

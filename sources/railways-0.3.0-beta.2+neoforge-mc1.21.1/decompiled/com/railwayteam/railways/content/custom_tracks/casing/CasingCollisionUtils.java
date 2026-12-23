package com.railwayteam.railways.content.custom_tracks.casing;

import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public class CasingCollisionUtils {
   private static final Map<TrackType, Map<TrackShape, Set<BlockPos>>> OFFSETS = new HashMap<>();

   @Contract("_ -> new")
   private static CasingCollisionUtils.SuperBuilder b(@NotNull TrackType trackType) {
      return new CasingCollisionUtils.SuperBuilder(trackType);
   }

   private static void registerStandard(TrackType trackType) {
      b(trackType)
         .s(TrackShape.XO)
         .o(0, 1)
         .o(0, -1)
         .build()
         .s(TrackShape.ZO)
         .o(1, 0)
         .o(-1, 0)
         .build()
         .s(TrackShape.PD)
         .o(1, 0)
         .o(1, -1)
         .o(0, 1)
         .o(-1, 1)
         .build()
         .s(TrackShape.ND)
         .o(-1, 0)
         .o(-1, -1)
         .o(0, 1)
         .o(1, 1)
         .build()
         .s(TrackShape.TE)
         .o(0, 1)
         .o(0, -1)
         .build()
         .s(TrackShape.TW)
         .o(0, 1)
         .o(0, -1)
         .build()
         .s(TrackShape.TN)
         .o(1, 0)
         .o(-1, 0)
         .build()
         .s(TrackShape.TS)
         .o(1, 0)
         .o(-1, 0)
         .build()
         .s(TrackShape.CR_O)
         .o(-1, 1)
         .o(0, 1)
         .o(1, 1)
         .o(-1, 0)
         .o(1, 0)
         .o(-1, -1)
         .o(0, -1)
         .o(1, -1)
         .build()
         .s(TrackShape.AE)
         .o(0, 1)
         .o(0, -1)
         .build()
         .s(TrackShape.AW)
         .o(0, 1)
         .o(0, -1)
         .build()
         .s(TrackShape.AN)
         .o(1, 0)
         .o(-1, 0)
         .build()
         .s(TrackShape.AS)
         .o(1, 0)
         .o(-1, 0)
         .build();
   }

   private static void registerWide(TrackType trackType) {
      CasingCollisionUtils.Builder cr_o = b(trackType)
         .s(TrackShape.XO)
         .o(0, 2)
         .o(0, 1)
         .o(0, -1)
         .o(0, -2)
         .build()
         .s(TrackShape.ZO)
         .o(2, 0)
         .o(1, 0)
         .o(-1, 0)
         .o(-2, 0)
         .build()
         .s(TrackShape.PD)
         .o(1, 0)
         .o(1, -1)
         .o(2, -1)
         .o(0, 1)
         .o(-1, 1)
         .o(-1, 2)
         .build()
         .s(TrackShape.ND)
         .o(-1, 0)
         .o(-1, -1)
         .o(-2, -1)
         .o(0, 1)
         .o(1, 1)
         .o(1, 2)
         .build()
         .s(TrackShape.TE)
         .o(0, 2)
         .o(0, 1)
         .o(0, -1)
         .o(0, -2)
         .build()
         .s(TrackShape.TW)
         .o(0, 2)
         .o(0, 1)
         .o(0, -1)
         .o(0, -2)
         .build()
         .s(TrackShape.TN)
         .o(2, 0)
         .o(1, 0)
         .o(-1, 0)
         .o(-2, 0)
         .build()
         .s(TrackShape.TS)
         .o(2, 0)
         .o(1, 0)
         .o(-1, 0)
         .o(-2, 0)
         .build()
         .s(TrackShape.AE)
         .o(0, 2)
         .o(0, 1)
         .o(0, -1)
         .o(0, -2)
         .build()
         .s(TrackShape.AW)
         .o(0, 2)
         .o(0, 1)
         .o(0, -1)
         .o(0, -2)
         .build()
         .s(TrackShape.AN)
         .o(2, 0)
         .o(1, 0)
         .o(-1, 0)
         .o(-2, 0)
         .build()
         .s(TrackShape.AS)
         .o(2, 0)
         .o(1, 0)
         .o(-1, 0)
         .o(-2, 0)
         .build()
         .s(TrackShape.CR_O);

      for (int xOff = -2; xOff <= 2; xOff++) {
         for (int zOff = -2; zOff <= 2; zOff++) {
            if (xOff != 0 || zOff != 0) {
               cr_o.o(xOff, zOff);
            }
         }
      }

      cr_o.build();
   }

   public static void register() {
      OFFSETS.clear();
      registerStandard(TrackType.STANDARD);
      registerStandard(CRTrackMaterials.CRTrackType.UNIVERSAL);
      registerStandard(CRTrackMaterials.CRTrackType.NARROW_GAUGE);
      registerWide(CRTrackMaterials.CRTrackType.WIDE_GAUGE);
   }

   public static boolean shouldMakeCollision(TrackBlockEntity be, BlockState state) {
      TrackShape shape = (TrackShape)state.getValue(TrackBlock.SHAPE);
      if (be instanceof IHasTrackCasing casing) {
         if (!casing.isAlternate() && casing.getTrackCasing() != null) {
            TrackType trackType = ((TrackBlock)state.getBlock()).getMaterial().trackType;
            if (!OFFSETS.containsKey(trackType)) {
               return false;
            }

            Map<TrackShape, Set<BlockPos>> shapeMap = OFFSETS.get(trackType);
            return shapeMap.containsKey(shape);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void manageTracks(TrackBlockEntity be, boolean remove) {
      TrackShape shape = (TrackShape)be.getBlockState().getValue(TrackBlock.SHAPE);
      TrackType trackType = ((TrackBlock)be.getBlockState().getBlock()).getMaterial().trackType;
      if (OFFSETS.containsKey(trackType)) {
         Map<TrackShape, Set<BlockPos>> shapeMap = OFFSETS.get(trackType);
         if (shapeMap.containsKey(shape)) {
            Level level = be.getLevel();
            if (level != null) {
               for (BlockPos offset : shapeMap.get(shape)) {
                  BlockPos pos = be.getBlockPos().offset(offset);
                  BlockState stateAtPos = level.getBlockState(pos);
                  boolean present = CRBlocks.CASING_COLLISION.has(stateAtPos);
                  if (remove) {
                     if (present) {
                        level.removeBlock(pos, false);
                     }
                  } else {
                     FluidState fluidState = stateAtPos.getFluidState();
                     if (fluidState.isEmpty() || fluidState.isSourceOfType(Fluids.WATER)) {
                        if (!present && stateAtPos.canBeReplaced()) {
                           level.setBlock(pos, ProperWaterloggedBlock.withWater(level, CRBlocks.CASING_COLLISION.getDefaultState(), pos), 3);
                        }

                        CasingCollisionBlock.keepAlive(level, pos);
                     }
                  }
               }
            }
         }
      }
   }

   private static class Builder {
      private final Set<BlockPos> offsets = new HashSet<>();
      private final TrackType trackType;
      private final TrackShape shape;
      private CasingCollisionUtils.SuperBuilder superBuilder;

      private Builder(TrackType trackType, TrackShape shape) {
         this.trackType = trackType;
         this.shape = shape;
      }

      public CasingCollisionUtils.SuperBuilder build() {
         if (!CasingCollisionUtils.OFFSETS.containsKey(this.trackType)) {
            CasingCollisionUtils.OFFSETS.put(this.trackType, new HashMap<>());
         }

         CasingCollisionUtils.OFFSETS.get(this.trackType).put(this.shape, this.offsets);
         return this.superBuilder == null ? new CasingCollisionUtils.SuperBuilder(this.trackType) : this.superBuilder;
      }

      public CasingCollisionUtils.Builder o(int x, int y, int z) {
         this.offsets.add(new BlockPos(x, y, z));
         return this;
      }

      public CasingCollisionUtils.Builder o(int x, int z) {
         return this.o(x, 0, z);
      }

      public CasingCollisionUtils.Builder withSuperBuilder(CasingCollisionUtils.SuperBuilder superBuilder) {
         this.superBuilder = superBuilder;
         return this;
      }
   }

   private static class SuperBuilder {
      private final TrackType trackType;

      private SuperBuilder(TrackType trackType) {
         this.trackType = trackType;
      }

      public CasingCollisionUtils.Builder s(TrackShape shape) {
         return new CasingCollisionUtils.Builder(this.trackType, shape).withSuperBuilder(this);
      }
   }
}

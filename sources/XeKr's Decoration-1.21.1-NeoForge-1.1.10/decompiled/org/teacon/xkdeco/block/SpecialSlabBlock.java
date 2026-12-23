package org.teacon.xkdeco.block;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.NyliumBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import org.teacon.xkdeco.XKDeco;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public class SpecialSlabBlock extends SlabBlock {
   public static final MapCodec<SpecialSlabBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(propertiesCodec(), StringRepresentable.fromEnum(SpecialSlabBlock.Type::values).fieldOf("type").forGetter(block -> block.type))
         .apply(instance, SpecialSlabBlock::new)
   );
   private static final Supplier<Block> DIRT_SLAB = Suppliers.memoize(() -> (Block)BuiltInRegistries.BLOCK.get(XKDeco.id("dirt_slab")));
   private static final Supplier<Block> NETHERRACK_SLAB = Suppliers.memoize(() -> (Block)BuiltInRegistries.BLOCK.get(XKDeco.id("netherrack_slab")));
   protected final SpecialSlabBlock.Type type;

   public SpecialSlabBlock(Properties properties, SpecialSlabBlock.Type type) {
      super(properties);
      this.type = type;
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return this.type == SpecialSlabBlock.Type.PATH || super.useShapeForLightOcclusion(state);
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor world, BlockPos pos, BlockPos facingPos) {
      if (this.type == SpecialSlabBlock.Type.PATH && facing == Direction.UP && !state.canSurvive(world, pos)) {
         world.scheduleTick(pos, this, 1);
      }

      return super.updateShape(state, facing, facingState, world, pos, facingPos);
   }

   public void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
      if (this.type == SpecialSlabBlock.Type.PATH) {
         BlockState newState = this.turnToAnotherSlab(DIRT_SLAB, pState, pLevel, pPos);
         pushEntitiesUp(pState, Blocks.DIRT.defaultBlockState(), pLevel, pPos);
         pLevel.gameEvent(GameEvent.BLOCK_CHANGE, pPos, Context.of(null, newState));
      } else if (this.type == SpecialSlabBlock.Type.DIRT) {
         if (pState.getValue(TYPE) == SlabType.BOTTOM) {
            if ((Boolean)pState.getValue(WATERLOGGED)) {
               this.turnToAnotherSlab(DIRT_SLAB, pState, pLevel, pPos);
            }
         } else if (!SpreadingSnowyDirtBlock.canBeGrass((BlockState)pState.setValue(TYPE, SlabType.DOUBLE), pLevel, pPos)) {
            this.turnToAnotherSlab(DIRT_SLAB, pState, pLevel, pPos);
         }
      } else if (this.type == SpecialSlabBlock.Type.NYLIUM
         && pState.getValue(TYPE) != SlabType.BOTTOM
         && !NyliumBlock.canBeNylium((BlockState)pState.setValue(TYPE, SlabType.DOUBLE), pLevel, pPos)) {
         this.turnToAnotherSlab(NETHERRACK_SLAB, pState, pLevel, pPos);
      }
   }

   private BlockState turnToAnotherSlab(Supplier<Block> blockSupplier, BlockState original, ServerLevel world, BlockPos pos) {
      if (!(original.getBlock() instanceof SlabBlock)) {
         return original;
      }

      BlockState state = (BlockState)((BlockState)blockSupplier.get().defaultBlockState().setValue(TYPE, (SlabType)original.getValue(TYPE)))
         .setValue(WATERLOGGED, (Boolean)original.getValue(WATERLOGGED));
      world.setBlockAndUpdate(pos, state);
      return state;
   }

   public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      if (this.type == SpecialSlabBlock.Type.PATH && state.getValue(TYPE) != SlabType.BOTTOM) {
         BlockState aboveState = world.getBlockState(pos.above());
         return !aboveState.isSolid() || aboveState.getBlock() instanceof FenceGateBlock;
      } else {
         return true;
      }
   }

   public enum Type implements StringRepresentable {
      DIRT,
      PATH,
      NYLIUM;

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }
   }
}

package com.mrh0.createaddition.blocks.modular_accumulator;

import com.mrh0.createaddition.index.CABlockEntities;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.ComparatorUtil;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile.ExistingModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder.PartBuilder;
import net.neoforged.neoforge.common.util.DeferredSoundType;

public class ModularAccumulatorBlock extends Block implements IWrenchable, IBE<ModularAccumulatorBlockEntity> {
   public static final BooleanProperty TOP = BooleanProperty.create("top");
   public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");
   public static final SoundType SILENCED_METAL = new DeferredSoundType(
      0.1F,
      1.5F,
      () -> SoundEvents.METAL_BREAK,
      () -> SoundEvents.METAL_STEP,
      () -> SoundEvents.METAL_PLACE,
      () -> SoundEvents.METAL_HIT,
      () -> SoundEvents.METAL_FALL
   );

   public static ModularAccumulatorBlock regular(Properties props) {
      return new ModularAccumulatorBlock(props);
   }

   public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, LivingEntity pPlacer, ItemStack pStack) {
      super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
   }

   public static boolean isAccumulator(BlockState state) {
      return state.getBlock() instanceof ModularAccumulatorBlock;
   }

   protected ModularAccumulatorBlock(Properties props) {
      super(props);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(TOP, true)).setValue(BOTTOM, true));
   }

   public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean moved) {
      if (oldState.getBlock() != state.getBlock()) {
         if (!moved) {
            this.withBlockEntityDo(world, pos, ModularAccumulatorBlockEntity::updateConnectivity);
         }
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{TOP, BOTTOM});
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      return InteractionResult.SUCCESS;
   }

   public VoxelShape getBlockSupportShape(BlockState pState, BlockGetter pReader, BlockPos pPos) {
      return Shapes.block();
   }

   public BlockState updateShape(
      BlockState pState, Direction pDirection, BlockState pNeighborState, LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pNeighborPos
   ) {
      return pState;
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
         if (!(level.getBlockEntity(pos) instanceof var acc)) {
            return;
         }

         level.removeBlockEntity(pos);
         CAConnectivityHandler.splitMulti(acc);
      }
   }

   public SoundType getSoundType(BlockState state, LevelReader world, BlockPos pos, Entity entity) {
      SoundType soundType = super.getSoundType(state, world, pos, entity);
      return entity != null && entity.getPersistentData().contains("SilenceTankSound") ? SILENCED_METAL : soundType;
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos pos) {
      return this.getBlockEntityOptional(level, pos)
         .map(ModularAccumulatorBlockEntity::getControllerBE)
         .map(te -> ComparatorUtil.fractionToRedstoneLevel(te.getFillState()))
         .orElse(0);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
      BlockEntity be = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
      if (be != null && be instanceof ModularAccumulatorBlockEntity) {
         ((ModularAccumulatorBlockEntity)be).updateCache();
      }
   }

   public Class<ModularAccumulatorBlockEntity> getBlockEntityClass() {
      return ModularAccumulatorBlockEntity.class;
   }

   public BlockEntityType<? extends ModularAccumulatorBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends ModularAccumulatorBlockEntity>)CABlockEntities.MODULAR_ACCUMULATOR.get();
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return CABlockEntities.MODULAR_ACCUMULATOR.create(pos, state);
   }

   public static void makeBlockState(DataGenContext<Block, ModularAccumulatorBlock> ctx, RegistrateBlockstateProvider provider) {
      BlockModelProvider models = provider.models();
      String basePath = "block/modular_accumulator/block_";
      MultiPartBlockStateBuilder builder = provider.getMultipartBuilder((Block)ctx.get());
      ExistingModelFile middle = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePath + "middle"));
      ExistingModelFile bottom = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePath + "bottom"));
      ExistingModelFile top = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePath + "top"));
      ExistingModelFile single = models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePath + "single"));
      ((PartBuilder)((PartBuilder)((PartBuilder)((PartBuilder)builder.part().modelFile(middle).addModel())
                  .condition(BOTTOM, new Boolean[]{false})
                  .condition(TOP, new Boolean[]{false})
                  .end()
                  .part()
                  .modelFile(bottom)
                  .addModel())
               .condition(BOTTOM, new Boolean[]{true})
               .condition(TOP, new Boolean[]{false})
               .end()
               .part()
               .modelFile(top)
               .addModel())
            .condition(BOTTOM, new Boolean[]{false})
            .condition(TOP, new Boolean[]{true})
            .end()
            .part()
            .modelFile(single)
            .addModel())
         .condition(BOTTOM, new Boolean[]{true})
         .condition(TOP, new Boolean[]{true})
         .end();
   }
}

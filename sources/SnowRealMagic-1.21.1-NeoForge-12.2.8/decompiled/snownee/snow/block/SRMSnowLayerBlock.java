package snownee.snow.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.RenderLayerEnum;
import snownee.kiwi.KiwiModule.RenderLayer;
import snownee.kiwi.util.NotNullByDefault;
import snownee.snow.CoreModule;
import snownee.snow.Hooks;
import snownee.snow.block.entity.SnowBlockEntity;
import snownee.snow.mixin.BlockBehaviourAccess;

@RenderLayer(RenderLayerEnum.CUTOUT)
@NotNullByDefault
public class SRMSnowLayerBlock extends SnowLayerBlock implements EntityBlock, BonemealableBlock, SnowVariant {
   public SRMSnowLayerBlock(Properties properties) {
      super(properties);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SnowBlockEntity(pos, state);
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return ShapeCaches.get(ShapeCaches.VISUAL, state, worldIn, pos, () -> {
         VoxelShape shape = super.getVisualShape(state, worldIn, pos, context);
         return Shapes.or(shape, this.srm$getRaw(state, worldIn, pos).getVisualShape(worldIn, pos, context));
      });
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return ShapeCaches.get(ShapeCaches.OUTLINE, state, worldIn, pos, () -> {
         VoxelShape shape = super.getShape(state, worldIn, pos, context);
         return Shapes.or(shape, this.srm$getRaw(state, worldIn, pos).getShape(worldIn, pos, context));
      });
   }

   public VoxelShape getOcclusionShape(BlockState p_60578_, BlockGetter p_60579_, BlockPos p_60580_) {
      return super.getShape(p_60578_, p_60579_, p_60580_, CollisionContext.empty());
   }

   public boolean canBeReplaced(BlockState blockState, BlockPlaceContext useContext) {
      if ((Integer)blockState.getValue(LAYERS) == 8) {
         return false;
      }

      if (useContext.getItemInHand().is(Items.SNOW)) {
         return super.canBeReplaced(blockState, useContext);
      }

      if (super.canBeReplaced(blockState, useContext)) {
         return true;
      }

      Level level = useContext.getLevel();
      BlockPos pos = useContext.getClickedPos();
      return this.srm$getRaw(blockState, level, pos).canBeReplaced(useContext);
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      BlockState state = super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
      if (!(worldIn instanceof WorldGenRegion) && state.getBlock() instanceof SRMSnowLayerBlock) {
         BlockState contained = this.srm$getRaw(state, worldIn, currentPos);
         BlockState containedNew = contained.updateShape(facing, facingState, worldIn, currentPos, facingPos);
         if (contained != containedNew) {
            if (containedNew.isAir()) {
               return this.srm$getSnowState(stateIn, worldIn, currentPos);
            }

            setContainedState(worldIn, currentPos, containedNew);
         }
      }

      return state;
   }

   public static void setContainedState(LevelAccessor world, BlockPos pos, BlockState state) {
      if (world.getBlockEntity(pos) instanceof SnowBlockEntity be) {
         be.setContainedState(state);
      }
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack itemStack) {
      Hooks.processFancyOverlay(level, pos, itemStack);
   }

   public String getDescriptionId() {
      return Blocks.SNOW.getDescriptionId();
   }

   public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn) {
      BlockState blockState = this.srm$getRaw(state, worldIn, pos);
      Block block = blockState.getBlock();
      if (blockState.is(CoreModule.ENTITY_INSIDE)) {
         try {
            ((BlockBehaviourAccess)block).callEntityInside(blockState, worldIn, pos, entityIn);
         } catch (Throwable var8) {
         }
      }
   }

   public void randomTick(BlockState state, ServerLevel worldIn, BlockPos pos, RandomSource random) {
      BlockState stateIn = this.srm$getRaw(state, worldIn, pos);

      try {
         super.randomTick(state, worldIn, pos, random);
      } catch (Throwable e) {
         return;
      }

      if (!(stateIn.getBlock() instanceof TallGrassBlock) && !(stateIn.getBlock() instanceof DoublePlantBlock)) {
         BlockState stateNow = worldIn.getBlockState(pos);
         if (stateNow.is(this)) {
            try {
               stateIn.randomTick(worldIn, pos, random);
               BlockState stateNow2 = worldIn.getBlockState(pos);
               if (!stateNow2.is(this)) {
                  Hooks.convert(worldIn, pos, stateNow2, (Integer)stateNow.getValue(LAYERS), 3, true);
               }
            } catch (Throwable var8) {
            }
         }
      }
   }

   protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
      try {
         InteractionResult result = this.srm$getRaw(blockState, level, blockPos).useWithoutItem(level, player, blockHitResult);
         if (result.consumesAction()) {
            BlockState stateNow = level.getBlockState(blockPos);
            if (!stateNow.is(this)) {
               Hooks.convert(level, blockPos, stateNow, (Integer)blockState.getValue(LAYERS), 3, true);
            }

            return result;
         }
      } catch (Throwable var8) {
      }

      return super.useWithoutItem(blockState, level, blockPos, player, blockHitResult);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult
   ) {
      try {
         ItemInteractionResult result = this.srm$getRaw(blockState, level, blockPos).useItemOn(itemStack, level, player, interactionHand, blockHitResult);
         if (result.consumesAction()) {
            BlockState stateNow = level.getBlockState(blockPos);
            if (!stateNow.is(this)) {
               Hooks.convert(level, blockPos, stateNow, (Integer)blockState.getValue(LAYERS), 3, true);
            }

            return result;
         }
      } catch (Throwable var10) {
      }

      return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
   }

   public void attack(BlockState state, Level worldIn, BlockPos pos, Player player) {
      if (!worldIn.isClientSide) {
         try {
            BlockState contained = this.srm$getRaw(state, worldIn, pos);
            if (!contained.isAir() && contained.getDestroySpeed(worldIn, pos) == 0.0F) {
               worldIn.levelEvent(2001, pos, Block.getId(contained));
               Block.dropResources(contained, worldIn, pos, null, player, ItemStack.EMPTY);
               int layers = (Integer)state.getValue(LAYERS);
               worldIn.setBlockAndUpdate(pos, (BlockState)Blocks.SNOW.defaultBlockState().setValue(LAYERS, layers));
            }
         } catch (Throwable var7) {
         }
      }
   }

   public boolean isValidBonemealTarget(LevelReader levelReader, BlockPos blockPos, BlockState blockState) {
      BlockState contained = this.srm$getRaw(blockState, levelReader, blockPos);
      Block block = contained.getBlock();
      return block instanceof BonemealableBlock && ((BonemealableBlock)block).isValidBonemealTarget(levelReader, blockPos, contained);
   }

   public boolean isBonemealSuccess(Level worldIn, RandomSource rand, BlockPos pos, BlockState state) {
      BlockState contained = this.srm$getRaw(state, worldIn, pos);
      Block block = contained.getBlock();
      return block instanceof BonemealableBlock && ((BonemealableBlock)block).isBonemealSuccess(worldIn, rand, pos, contained);
   }

   public void performBonemeal(ServerLevel worldIn, RandomSource rand, BlockPos pos, BlockState state) {
      BlockState contained = this.srm$getRaw(state, worldIn, pos);
      Block block = contained.getBlock();
      if (block instanceof BonemealableBlock) {
         ((BonemealableBlock)block).performBonemeal(worldIn, rand, pos, contained);
         BlockState stateNow = worldIn.getBlockState(pos);
         Hooks.convert(worldIn, pos, stateNow, (Integer)state.getValue(LAYERS), 3, true);
      }
   }

   public Item asItem() {
      return Items.SNOW;
   }

   protected boolean propagatesSkylightDown(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
      return false;
   }

   protected int getLightBlock(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
      return 0;
   }
}

package net.luckystudio.cozyhome.block.custom.fountains;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks.AbstractHorizontalConnectingBlock;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.interfaces.AllSidesConnectingBlock;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.LavaFluid;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.ModList;

public class FountainBlock extends AbstractHorizontalConnectingBlock implements AllSidesConnectingBlock {
   public static final MapCodec<FountainBlock> CODEC = simpleCodec(FountainBlock::new);
   public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;
   public static final VoxelShape TOP_PIECE = Block.box(0.0, 10.0, 0.0, 16.0, 16.0, 16.0);
   public static final VoxelShape TOP_PIECE_VOID = Block.box(2.0, 14.0, 2.0, 14.0, 16.0, 14.0);
   public static final VoxelShape TOP = Shapes.joinUnoptimized(TOP_PIECE, TOP_PIECE_VOID, BooleanOp.ONLY_FIRST);
   public static final VoxelShape MIDDLE = Block.box(4.0, 2.0, 4.0, 12.0, 10.0, 12.0);
   public static final VoxelShape BASE = Block.box(2.0, 0.0, 2.0, 14.0, 2.0, 14.0);
   public static final VoxelShape SHAPE = Shapes.or(TOP, new VoxelShape[]{MIDDLE, BASE});

   public FountainBlock(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(CONTAINS, ContainsBlock.NONE));
   }

   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{CONTAINS}));
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      ContainsBlock contents = (ContainsBlock)state.getValue(CONTAINS);
      ContainsBlock bucketContents = ModLiquidCompat.getLiquidFromBucket(stack.getItem());
      if (bucketContents != ContainsBlock.NONE) {
         player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
         return changeState(state, bucketContents, ModLiquidCompat.getBucketEmptySound(bucketContents), world, pos, player);
      }

      if (contents != ContainsBlock.NONE) {
         if (stack.getItem() != Items.BUCKET) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         }

         ItemStack filledBucket = ModLiquidCompat.getFilledBucket(contents);
         if (!filledBucket.isEmpty()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filledBucket));
            return changeState(state, ContainsBlock.NONE, ModLiquidCompat.getBucketFillSound(contents), world, pos, player);
         }
      }

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   private static ItemInteractionResult changeState(
      BlockState state, ContainsBlock newContains, SoundEvent soundEvent, Level world, BlockPos pos, Player player
   ) {
      if (state.getValue(CONTAINS) != newContains) {
         state = (BlockState)state.setValue(ModProperties.CONTAINS, newContains);
         world.setBlock(pos, state, 3);
         world.playSound(player, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
         world.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
         return ItemInteractionResult.SUCCESS;
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   @Override
   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
         LavaFluid lavaFluid = (LavaFluid)Fluids.LAVA;
         lavaFluid.animateTick(world, pos, state.getFluidState(), random);
      }
   }

   public void stepOn(Level world, BlockPos pos, BlockState state, Entity entity) {
      ContainsBlock fillState = (ContainsBlock)state.getValue(CONTAINS);
      if (fillState == ContainsBlock.LAVA && entity instanceof LivingEntity) {
         entity.hurt(world.damageSources().hotFloor(), 4.0F);
         entity.igniteForSeconds(3.0F);
      }

      super.stepOn(world, pos, state, entity);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag options) {
      super.appendHoverText(stack, context, tooltip, options);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.block.can_hold").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("block.minecraft.water")));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("block.minecraft.lava")));
      if (ModList.get().isLoaded("create")) {
         tooltip.add(ModScreenTexts.entry().append(Component.translatable("fluid.create.honey")));
         tooltip.add(ModScreenTexts.entry().append(Component.translatable("fluid.create.chocolate")));
      }
   }

   public void destroy(LevelAccessor worldAccess, BlockPos pos, BlockState state) {
      onBlockDestroyed((Level)worldAccess, state, pos);
      super.destroy(worldAccess, pos, state);
   }

   public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
      onBlockDestroyed(world, state, pos);
      return super.playerWillDestroy(world, pos, state, player);
   }

   private static void onBlockDestroyed(Level world, BlockState state, BlockPos pos) {
      ContainsBlock contents = (ContainsBlock)state.getValue(CONTAINS);
      if (contents != ContainsBlock.NONE) {
         world.setBlockAndUpdate(pos, ModLiquidCompat.getSpilledFluidState(contents));
      }
   }

   @Override
   public boolean isMatchingBlock(BlockState state, BlockState targetState) {
      return targetState.getBlock() instanceof FountainBlock
         && targetState.hasProperty(CONTAINS)
         && state.hasProperty(CONTAINS)
         && ((ContainsBlock)targetState.getValue(CONTAINS)).equals(state.getValue(CONTAINS));
   }
}

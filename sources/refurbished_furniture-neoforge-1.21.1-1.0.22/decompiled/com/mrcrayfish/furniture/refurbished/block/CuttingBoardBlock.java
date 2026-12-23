package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.CuttingBoardBlockEntity;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.platform.Services;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CuttingBoardBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier {
   private static final MapCodec<CuttingBoardBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(WoodType.CODEC.fieldOf("wood_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, CuttingBoardBlock::new)
   );
   private final WoodType type;

   public CuttingBoardBlock(WoodType type, Properties properties) {
      super(properties);
      this.type = type;
   }

   public WoodType getWoodType() {
      return this.type;
   }

   protected MapCodec<CuttingBoardBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(3.0, 0.0, 1.0, 13.0, 1.0, 15.0);
      return ImmutableMap.copyOf(
         states.stream()
            .collect(
               Collectors.toMap(state -> (BlockState)state, state -> VoxelShapeHelper.rotateHorizontally(baseShape, (Direction)state.getValue(DIRECTION)))
            )
      );
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result
   ) {
      if (level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity cuttingBoard) {
         ItemStack heldItem = player.getItemInHand(hand);
         if (heldItem.is(Services.TAG.getToolKnivesTag())) {
            boolean dropAsEntity = !Services.ENTITY.isFakePlayer(player);
            if (cuttingBoard.sliceItem(level, dropAsEntity)) {
               if (!level.isClientSide()) {
                  heldItem.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
               }

               return ItemInteractionResult.sidedSuccess(level.isClientSide());
            }
         } else if (cuttingBoard.placeItem(heldItem)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
         }
      }

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new CuttingBoardBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return !level.isClientSide() ? createTicker(type, (BlockEntityType)ModBlockEntities.CUTTING_BOARD.get(), CuttingBoardBlockEntity::serverTick) : null;
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_AXE);
   }
}

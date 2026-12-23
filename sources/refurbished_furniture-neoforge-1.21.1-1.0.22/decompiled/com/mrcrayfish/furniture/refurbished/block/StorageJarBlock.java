package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.StorageJarBlockEntity;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class StorageJarBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier {
   private static final MapCodec<StorageJarBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(WoodType.CODEC.fieldOf("wood_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, StorageJarBlock::new)
   );
   private final WoodType type;

   public StorageJarBlock(WoodType type, Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH));
      this.type = type;
   }

   public WoodType getWoodType() {
      return this.type;
   }

   protected MapCodec<StorageJarBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0);
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, o -> baseShape)));
   }

   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result
   ) {
      if (level.getBlockEntity(pos) instanceof StorageJarBlockEntity storageJar) {
         if (!level.isClientSide() && !stack.isEmpty()) {
            storageJar.addItem(stack);
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide());
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new StorageJarBlockEntity(pos, state);
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE);
   }
}

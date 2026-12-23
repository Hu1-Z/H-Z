package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mrcrayfish.framework.api.FrameworkAPI;
import com.mrcrayfish.furniture.refurbished.blockentity.PostBoxBlockEntity;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.inventory.PostBoxMenu;
import com.mrcrayfish.furniture.refurbished.mail.DeliveryService;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class PostBoxBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier {
   private static final MapCodec<PostBoxBlock> CODEC = simpleCodec(PostBoxBlock::new);

   public PostBoxBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH));
   }

   protected MapCodec<PostBoxBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(4.0, 0.0, 4.0, 12.0, 2.0, 12.0);
      VoxelShape standShape = Block.box(6.0, 2.0, 6.0, 10.0, 9.0, 10.0);
      VoxelShape topShape = Block.box(2.0, 9.0, 1.0, 14.0, 22.0, 15.0);
      return ImmutableMap.copyOf(
         states.stream()
            .collect(
               Collectors.toMap(
                  state -> (BlockState)state,
                  state -> VoxelShapeHelper.combine(
                     List.of(baseShape, standShape, VoxelShapeHelper.rotateHorizontally(topShape, (Direction)state.getValue(DIRECTION)))
                  )
               )
            )
      );
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PostBoxBlockEntity postBox) {
         DeliveryService.get(((ServerLevel)level).getServer())
            .ifPresent(service -> FrameworkAPI.openMenuWithData((ServerPlayer)player, postBox, new PostBoxMenu.CustomData(service.getMailboxes())));
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.SUCCESS;
      }
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new PostBoxBlockEntity(pos, state);
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL);
   }
}

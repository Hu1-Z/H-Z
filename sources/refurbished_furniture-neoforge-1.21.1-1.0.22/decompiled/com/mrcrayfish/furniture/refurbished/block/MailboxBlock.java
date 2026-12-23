package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.MailboxBlockEntity;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.mail.DeliveryService;
import com.mrcrayfish.furniture.refurbished.mail.Mailbox;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageNameMailbox;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class MailboxBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier {
   private static final MapCodec<MailboxBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(WoodType.CODEC.fieldOf("wood_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, MailboxBlock::new)
   );
   private final WoodType type;

   public MailboxBlock(WoodType type, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH)).setValue(ENABLED, false)
      );
      this.type = type;
   }

   public WoodType getWoodType() {
      return this.type;
   }

   protected MapCodec<MailboxBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape standShape = Block.box(6.5, 0.0, 6.5, 9.5, 11.0, 9.5);
      VoxelShape boxShape = Block.box(3.0, 11.0, 3.0, 13.0, 20.0, 13.0);
      VoxelShape joinedShape = Shapes.joinUnoptimized(standShape, boxShape, BooleanOp.OR).optimize();
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, o -> joinedShape)));
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack stack) {
      if (entity instanceof ServerPlayer player) {
         if (level.getBlockEntity(pos) instanceof MailboxBlockEntity mailbox) {
            mailbox.getMailbox().owner().setValue(player.getUUID());
            DeliveryService.get(((ServerLevel)level).getServer()).ifPresent(service -> service.markMailboxAsPendingName(player, level, pos));
         }

         Network.getPlay().sendToPlayer(() -> player, new MessageNameMailbox(pos));
      }
   }

   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!level.isClientSide() && !state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MailboxBlockEntity mailbox) {
         Optional.ofNullable(mailbox.getMailbox()).ifPresent(Mailbox::remove);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      if (!(!level.isClientSide() && level.getBlockEntity(pos) instanceof MailboxBlockEntity blockEntity)) {
         return InteractionResult.SUCCESS;
      }

      if (!DeliveryService.isDeliverableDimension(level)) {
         ((ServerPlayer)player).sendSystemMessage(Utils.translation("gui", "invalid_mailbox"), true);
         return InteractionResult.SUCCESS;
      }

      if ((Boolean)state.getValue(ENABLED)) {
         level.setBlock(pos, (BlockState)state.setValue(ENABLED, false), 3);
      }

      Mailbox mailbox = blockEntity.getMailbox();
      if (mailbox != null && !mailbox.hasOwner()) {
         mailbox.setOwner(player.getUUID());
      }

      player.openMenu(blockEntity);
      return InteractionResult.CONSUME;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{ENABLED});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new MailboxBlockEntity(pos, state);
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_AXE);
   }
}

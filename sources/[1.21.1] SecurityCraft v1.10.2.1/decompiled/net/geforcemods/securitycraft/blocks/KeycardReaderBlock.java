package net.geforcemods.securitycraft.blocks;

import java.util.function.Consumer;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.KeycardReaderBlockEntity;
import net.geforcemods.securitycraft.items.KeycardItem;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.joml.Vector3f;

public class KeycardReaderBlock extends DisguisableBlock {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final DirectionProperty ROTATION = DirectionProperty.create("rotation", Plane.HORIZONTAL);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   public KeycardReaderBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(ROTATION, Direction.NORTH))
               .setValue(POWERED, false))
            .setValue(WATERLOGGED, false)
      );
   }

   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      return useItemOn(stack, state, level, pos, player, hand, be -> {
         if (be.isOwnedBy(player) || be.isAllowed(player)) {
            player.openMenu(be);
         }
      });
   }

   public static <BE extends KeycardReaderBlockEntity> ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, Consumer<BE> noKeycardRightclick
   ) {
      if (!level.isClientSide) {
         BE be = (BE)level.getBlockEntity(pos);
         if (be.isDisabled()) {
            player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
         } else if (be.isDenied(player)) {
            if (be.sendsDenylistMessage()) {
               PlayerUtils.sendMessageToPlayer(
                  player,
                  Component.translatable(state.getBlock().getDescriptionId()),
                  Utils.localize("messages.securitycraft:module.onDenylist"),
                  ChatFormatting.RED
               );
            }
         } else {
            Item item = stack.getItem();
            boolean isCodebreaker = item == SCContent.CODEBREAKER.get();
            boolean isKeycardHolder = item == SCContent.KEYCARD_HOLDER.get();
            if (!isKeycardHolder && (!(item instanceof KeycardItem) || !stack.has(SCContent.KEYCARD_DATA)) && !isCodebreaker) {
               noKeycardRightclick.accept(be);
            } else if (item != SCContent.LIMITED_USE_KEYCARD.get()) {
               return be.onRightClickWithActionItem(stack, hand, player, isCodebreaker, isKeycardHolder);
            }
         }
      }

      return ItemInteractionResult.SUCCESS;
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(POWERED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, false));
         BlockUtils.updateIndirectNeighbors(level, pos, (Block)SCContent.KEYCARD_READER.get());
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && (Boolean)state.getValue(POWERED)) {
         BlockUtils.updateIndirectNeighbors(level, pos, this);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
      if ((Boolean)state.getValue(POWERED)) {
         double x = pos.getX() + 0.5F + (rand.nextFloat() - 0.5F) * 0.2;
         double y = pos.getY() + 0.7F + (rand.nextFloat() - 0.5F) * 0.2;
         double z = pos.getZ() + 0.5F + (rand.nextFloat() - 0.5F) * 0.2;
         double magicNumber1 = 0.22F;
         double magicNumber2 = 0.27F;
         float r = 1.0F;
         float g = Math.max(0.0F, 0.19999999F);
         float b = Math.max(0.0F, -0.099999964F);
         Vector3f vec = new Vector3f(r, g, b);
         level.addParticle(new DustParticleOptions(vec, 1.0F), false, x - magicNumber2, y + magicNumber1, z, 0.0, 0.0, 0.0);
         level.addParticle(new DustParticleOptions(vec, 1.0F), false, x + magicNumber2, y + magicNumber1, z, 0.0, 0.0, 0.0);
         level.addParticle(new DustParticleOptions(vec, 1.0F), false, x, y + magicNumber1, z - magicNumber2, 0.0, 0.0, 0.0);
         level.addParticle(new DustParticleOptions(vec, 1.0F), false, x, y + magicNumber1, z + magicNumber2, 0.0, 0.0, 0.0);
         level.addParticle(new DustParticleOptions(vec, 1.0F), false, x, y, z, 0.0, 0.0, 0.0);
      }
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction facing = ctx.getNearestLookingDirection().getOpposite();
      BlockState state = (BlockState)super.getStateForPlacement(ctx).setValue(FACING, facing);
      return facing != Direction.UP && facing != Direction.DOWN
         ? (BlockState)state.setValue(ROTATION, facing)
         : (BlockState)state.setValue(ROTATION, ctx.getHorizontalDirection().getOpposite());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, ROTATION, POWERED, WATERLOGGED});
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new KeycardReaderBlockEntity(pos, state);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)((BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING))))
         .setValue(ROTATION, rot.rotate((Direction)state.getValue(ROTATION)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}

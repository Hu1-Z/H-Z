package com.concorddeco.block;

import com.concorddeco.block.entity.WeaponBoxBlockEntity;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.shape.DecoShape;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import org.joml.Vector3f;

public class WeaponBoxBlock extends DecoStructureBlock {
   public static final BooleanProperty OPEN = BooleanProperty.create("open");
   public static final String LID = "group3";
   private static final Vector3f LID_OPEN = new Vector3f(-90.0F, 0.0F, 0.0F);
   public static final int MOVE_TICKS = 10;
   public static final double SLOT_X = 16.0;
   public static final double SLOT_HEIGHT = 7.6;
   public static final double[] SLOT_Z = new double[]{4.0, 8.0, 12.0};
   private final DecoShape openShape;

   public WeaponBoxBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
      this.openShape = DecoShape.ofGeoModel("block/" + definition.path(), Set.of(), Set.of(), Map.of("group3", LID_OPEN)).withCellsOf(this.shape);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{OPEN});
   }

   @Override
   public BlockState stateFor(Direction facing, int cell) {
      return (BlockState)super.stateFor(facing, cell).setValue(OPEN, false);
   }

   public static Vec3 slotCentre(BlockPos anchor, Direction facing, int slot) {
      return DecoShape.point(16.0, 7.6, SLOT_Z[slot], facing).add(Vec3.atLowerCornerOf(anchor));
   }

   public static int slotAt(BlockPos anchor, Direction facing, Vec3 point) {
      Vec3 across = DecoShape.point(0.0, 0.0, 1.0, facing).subtract(DecoShape.point(0.0, 0.0, 0.0, facing)).normalize();
      int best = 0;
      double nearest = Double.MAX_VALUE;

      for (int slot = 0; slot < 3; slot++) {
         double distance = Math.abs(point.subtract(slotCentre(anchor, facing, slot)).dot(across));
         if (distance < nearest) {
            nearest = distance;
            best = slot;
         }
      }

      return best;
   }

   private static int nearest(WeaponBoxBlockEntity box, int from, boolean empty) {
      for (int step = 0; step < 3; step++) {
         for (int slot : new int[]{from - step, from + step}) {
            if (slot >= 0 && slot < 3 && box.item(slot).isEmpty() == empty) {
               return slot;
            }
         }
      }

      return -1;
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (level.getBlockEntity(anchor) instanceof WeaponBoxBlockEntity box) {
         if (player.isSecondaryUseActive()) {
            if (hand == InteractionHand.MAIN_HAND) {
               this.toggle(state, level, anchor, player, box);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         } else if (!(Boolean)state.getValue(OPEN)) {
            if (hand == InteractionHand.MAIN_HAND && !level.isClientSide) {
               player.displayClientMessage(Component.translatable("message.concord_deco.weapon_box.closed"), true);
            }

            return hand == InteractionHand.MAIN_HAND ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
         } else {
            ItemStack held = player.getItemInHand(hand);
            int clicked = slotAt(anchor, (Direction)state.getValue(FACING), hit.getLocation());
            if (held.isEmpty()) {
               int slot = nearest(box, clicked, false);
               if (slot < 0) {
                  return InteractionResult.PASS;
               }

               if (!level.isClientSide) {
                  ItemStack taken = box.takeItem(slot);
                  if (!player.getInventory().add(taken)) {
                     player.drop(taken, false);
                  }

                  Vec3 at = slotCentre(anchor, (Direction)state.getValue(FACING), slot);
                  level.playSound(null, at.x, at.y, at.z, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
               }

               return InteractionResult.sidedSuccess(level.isClientSide);
            } else {
               int slot = nearest(box, clicked, true);
               if (slot < 0) {
                  if (!level.isClientSide) {
                     player.displayClientMessage(Component.translatable("message.concord_deco.weapon_box.full"), true);
                  }

                  return InteractionResult.sidedSuccess(level.isClientSide);
               } else {
                  if (!level.isClientSide) {
                     box.setItem(slot, held);
                     if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                     }

                     Vec3 at = slotCentre(anchor, (Direction)state.getValue(FACING), slot);
                     level.playSound(null, at.x, at.y, at.z, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
                  }

                  return InteractionResult.sidedSuccess(level.isClientSide);
               }
            }
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   private void toggle(BlockState state, Level level, BlockPos anchor, Player player, WeaponBoxBlockEntity box) {
      if (!level.isClientSide && box.canMove(level.getGameTime())) {
         boolean open = !(Boolean)state.getValue(OPEN);
         if (open && !this.hasRoomForLid(level, anchor, (Direction)state.getValue(FACING))) {
            player.displayClientMessage(Component.translatable("message.concord_deco.weapon_box.no_room"), true);
         } else {
            box.moved(level.getGameTime());
            this.updateCells(level, anchor, state, cell -> (BlockState)cell.setValue(OPEN, open));
            level.playSound(null, anchor, open ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 1.0F, open ? 0.9F : 0.8F);
         }
      }
   }

   public boolean hasRoomForLid(BlockGetter level, BlockPos anchor, Direction facing) {
      for (int i = 0; i < this.shape.cellCount(); i++) {
         BlockPos above = this.cellPos(anchor, facing, i).above();
         if (!level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private void updateCells(Level level, BlockPos anchor, BlockState state, UnaryOperator<BlockState> change) {
      Direction facing = (Direction)state.getValue(FACING);

      for (int i = 0; i < this.shape.cellCount(); i++) {
         BlockPos pos = this.cellPos(anchor, facing, i);
         BlockState cell = level.getBlockState(pos);
         if (cell.is(this) && this.cellOf(cell) == i) {
            level.setBlock(pos, change.apply(cell), 3);
         }
      }
   }

   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && this.cellOf(state) == 0 && level.getBlockEntity(pos) instanceof WeaponBoxBlockEntity box) {
         Containers.dropContents(level, pos, box.items());
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return state.getValue(OPEN) ? this.openShape.shape((Direction)state.getValue(FACING), this.cellOf(state)) : super.getShape(state, level, pos, context);
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getShape(state, level, pos, context);
   }

   @EventBusSubscriber(modid = "concord_deco")
   public static final class SneakToOpen {
      private SneakToOpen() {
      }

      @SubscribeEvent
      public static void onRightClickBlock(RightClickBlock event) {
         if (event.getEntity().isSecondaryUseActive() && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof WeaponBoxBlock) {
            event.setUseBlock(TriState.TRUE);
         }
      }
   }
}

package net.conczin.immersive_furniture.item;

import java.util.List;
import java.util.Objects;
import net.conczin.immersive_furniture.block.BaseFurnitureBlock;
import net.conczin.immersive_furniture.block.Blocks;
import net.conczin.immersive_furniture.block.EntityFurnitureBlock;
import net.conczin.immersive_furniture.block.FurnitureBlock;
import net.conczin.immersive_furniture.block.FurnitureProxyBlock;
import net.conczin.immersive_furniture.block.LightFurnitureBlock;
import net.conczin.immersive_furniture.block.entity.FurnitureOffsetHolder;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.FurnitureDataManager;
import net.conczin.immersive_furniture.data.ServerFurnitureRegistry;
import net.conczin.immersive_furniture.utils.SubBlockGrid;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public class FurnitureItem extends BlockItem {
   public static final DataComponentType<FurnitureData> FURNITURE = (DataComponentType<FurnitureData>)Registry.register(
      BuiltInRegistries.DATA_COMPONENT_TYPE,
      "immersive_furniture:furniture",
      DataComponentType.builder().persistent(FurnitureData.CODEC).networkSynchronized(FurnitureData.STREAM_CODEC).build()
   );

   public FurnitureItem(Properties settings) {
      super(Blocks.FURNITURE, settings);
   }

   public Component getName(ItemStack stack) {
      return Component.literal(getData(stack).name);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag) {
      FurnitureData data = getData(stack);
      tooltip.addAll(data.getTooltip(Screen.hasShiftDown()));
      super.appendHoverText(stack, context, tooltip, tooltipFlag);
   }

   public static FurnitureData getData(ItemStack stack) {
      return (FurnitureData)stack.getOrDefault(FURNITURE, FurnitureData.EMPTY);
   }

   public static boolean isEqual(ItemStack first, ItemStack second) {
      if (first == second) {
         return true;
      }

      if (!getData(first).getHash().equals(getData(second).getHash())) {
         return false;
      }

      if (!first.getComponents().keySet().equals(second.getComponents().keySet())) {
         return false;
      }

      for (DataComponentType<?> type : first.getComponents().keySet()) {
         if (type != FURNITURE && !Objects.equals(first.getComponents().get(type), second.getComponents().get(type))) {
            return false;
         }
      }

      return true;
   }

   public static void setData(ItemStack stack, FurnitureData data) {
      stack.set(FURNITURE, data);
   }

   public InteractionResult useOn(UseOnContext context) {
      return context.getLevel().isClientSide ? InteractionResult.SUCCESS : super.useOn(context);
   }

   protected boolean canPlace(BlockPlaceContext context, BlockState state) {
      if (!super.canPlace(context, state)) {
         return false;
      }

      FurnitureData data = getData(context.getItemInHand());
      Level level = context.getLevel();
      BlockPos basePos = context.getClickedPos();
      Direction facing = (Direction)state.getValue(FurnitureBlock.FACING);

      for (int x = 0; x < data.size.x; x++) {
         for (int y = 0; y < data.size.y; y++) {
            for (int z = 0; z < data.size.z; z++) {
               if (x != 0 || y != 0 || z != 0) {
                  BlockPos proxyPos = BaseFurnitureBlock.getProxyPosition(basePos, facing, x, y, z);
                  if (!level.getBlockState(proxyPos).canBeReplaced(context)) {
                     return false;
                  }
               }
            }
         }
      }

      return true;
   }

   protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
      if (!super.placeBlock(context, state)) {
         return false;
      }

      FurnitureData data = getData(context.getItemInHand());
      Level level = context.getLevel();
      BlockPos basePos = context.getClickedPos();
      Direction facing = (Direction)state.getValue(FurnitureBlock.FACING);
      int subOffsetX = 8;
      int subOffsetY = 8;
      int subOffsetZ = 8;
      Player player = context.getPlayer();
      if (player != null && player.isShiftKeyDown()) {
         Vec3 click = context.getClickLocation();
         Axis fixedAxis = context.getClickedFace().getAxis();
         if (fixedAxis != Axis.X) {
            subOffsetX = getSubOffset(click.x - basePos.getX());
         }

         if (fixedAxis != Axis.Y) {
            subOffsetY = getSubOffset(click.y - basePos.getY());
         }

         if (fixedAxis != Axis.Z) {
            subOffsetZ = getSubOffset(click.z - basePos.getZ());
         }
      }

      if (level.getBlockEntity(basePos) instanceof FurnitureOffsetHolder holder) {
         holder.setSubOffset(subOffsetX, subOffsetY, subOffsetZ);
      }

      for (int x = 0; x < data.size.x; x++) {
         for (int y = 0; y < data.size.y; y++) {
            for (int z = 0; z < data.size.z; z++) {
               if (x != 0 || y != 0 || z != 0) {
                  BlockPos proxyPos = BaseFurnitureBlock.getProxyPosition(basePos, facing, x, y, z);
                  FluidState fluidstate = context.getLevel().getFluidState(proxyPos);
                  boolean waterlogged = fluidstate.getType() == Fluids.WATER;
                  BlockState proxyState = (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)Blocks.FURNITURE_PROXY
                                 .defaultBlockState()
                                 .setValue(FurnitureProxyBlock.OFFSET_X, x))
                              .setValue(FurnitureProxyBlock.OFFSET_Y, y))
                           .setValue(FurnitureProxyBlock.OFFSET_Z, z))
                        .setValue(FurnitureProxyBlock.FACING, facing))
                     .setValue(FurnitureProxyBlock.WATERLOGGED, waterlogged);
                  level.setBlock(proxyPos, proxyState, 3);
               }
            }
         }
      }

      if (level instanceof ServerLevel serverLevel) {
         ServerFurnitureRegistry.increase(serverLevel, getData(context.getItemInHand()));
      }

      FurnitureDataManager.saveHashData(data);
      return true;
   }

   private static int getSubOffset(double coordinate) {
      return SubBlockGrid.getGridIndex(SubBlockGrid.snapCoordinateToGrid(coordinate));
   }

   protected BlockState getPlacementState(BlockPlaceContext context) {
      int identifier = -1;
      ItemStack stack = context.getItemInHand();
      FurnitureData data = getData(stack);
      if (!data.requiresBlockEntity() && context.getLevel() instanceof ServerLevel level) {
         int from = data.lightLevel > 0 ? 65536 : 0;
         int size = data.lightLevel > 0 ? 32 : 128;
         identifier = ServerFurnitureRegistry.registerIdentifier(level, data, from, from + size - 1);
      }

      BlockState state;
      if (identifier < 0) {
         state = (BlockState)Objects.requireNonNull(Blocks.FURNITURE_ENTITY.getStateForPlacement(context))
            .setValue(EntityFurnitureBlock.LIGHT, data.lightLevel);
      } else if (data.lightLevel > 0) {
         state = (BlockState)((BlockState)Objects.requireNonNull(Blocks.FURNITURE_LIGHT.getStateForPlacement(context))
               .setValue(LightFurnitureBlock.IDENTIFIER, identifier - 65536))
            .setValue(LightFurnitureBlock.LIGHT, (int)Math.ceil(data.lightLevel / 3.0F));
      } else {
         state = (BlockState)Objects.requireNonNull(Blocks.FURNITURE.getStateForPlacement(context)).setValue(FurnitureBlock.IDENTIFIER, identifier);
      }

      return this.canPlace(context, state) ? state : null;
   }
}

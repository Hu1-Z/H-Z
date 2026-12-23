package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class KitchenStorageCabinetBlock extends StorageCabinetBlock implements BlockTagSupplier {
   public KitchenStorageCabinetBlock(Properties properties) {
      super(properties);
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(2.0, 0.0, 0.0, 16.0, 16.0, 16.0);
      VoxelShape openShape = Block.box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0);
      VoxelShape leftDoorShape = Block.box(-12.0, 0.0, 0.0, 4.0, 16.0, 2.0);
      VoxelShape rightDoorShape = Block.box(-12.0, 0.0, 14.0, 4.0, 16.0, 16.0);
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, state -> {
         boolean open = (Boolean)state.getValue(OPEN);
         List<VoxelShape> shapes = new ArrayList<>();
         shapes.add(VoxelShapeHelper.rotateHorizontally(open ? openShape : baseShape, (Direction)state.getValue(DIRECTION)));
         if (open) {
            VoxelShape door = state.getValue(HINGE) == DoorHingeSide.LEFT ? leftDoorShape : rightDoorShape;
            shapes.add(VoxelShapeHelper.rotateHorizontally(door, (Direction)state.getValue(DIRECTION)));
         }

         return VoxelShapeHelper.combine(shapes);
      })));
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_AXE);
   }
}

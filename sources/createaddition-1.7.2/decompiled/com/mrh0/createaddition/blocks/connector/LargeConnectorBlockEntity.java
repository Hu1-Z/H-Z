package com.mrh0.createaddition.blocks.connector;

import com.mrh0.createaddition.blocks.connector.base.AbstractConnectorBlock;
import com.mrh0.createaddition.blocks.connector.base.AbstractConnectorBlockEntity;
import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.index.CABlockEntities;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;

public class LargeConnectorBlockEntity extends AbstractConnectorBlockEntity {
   private static final float OFFSET_HEIGHT = 1.0F;
   public static final Vec3 OFFSET_DOWN = new Vec3(0.0, -0.0625, 0.0);
   public static final Vec3 OFFSET_UP = new Vec3(0.0, 0.0625, 0.0);
   public static final Vec3 OFFSET_NORTH = new Vec3(0.0, 0.0, -0.0625);
   public static final Vec3 OFFSET_WEST = new Vec3(-0.0625, 0.0, 0.0);
   public static final Vec3 OFFSET_SOUTH = new Vec3(0.0, 0.0, 0.0625);
   public static final Vec3 OFFSET_EAST = new Vec3(0.0625, 0.0, 0.0);

   public LargeConnectorBlockEntity(BlockEntityType<?> blockEntityTypeIn, BlockPos pos, BlockState state) {
      super(blockEntityTypeIn, pos, state);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(EnergyStorage.BLOCK, (BlockEntityType)CABlockEntities.LARGE_CONNECTOR.get(), (be, context) -> be.internal);
   }

   public void addBehaviours(List<BlockEntityBehaviour> list) {
   }

   @Override
   public int getMaxIn() {
      return (Integer)CommonConfig.LARGE_CONNECTOR_MAX_INPUT.get();
   }

   @Override
   public int getMaxOut() {
      return (Integer)CommonConfig.LARGE_CONNECTOR_MAX_OUTPUT.get();
   }

   @Override
   public int getNodeCount() {
      return 6;
   }

   @Override
   public Vec3 getNodeOffset(int node) {
      return switch ((Direction)this.getBlockState().getValue(AbstractConnectorBlock.FACING)) {
         case DOWN -> OFFSET_DOWN;
         case UP -> OFFSET_UP;
         case NORTH -> OFFSET_NORTH;
         case WEST -> OFFSET_WEST;
         case SOUTH -> OFFSET_SOUTH;
         case EAST -> OFFSET_EAST;
         default -> throw new MatchException(null, null);
      };
   }

   @Override
   public ConnectorType getConnectorType() {
      return ConnectorType.Large;
   }

   @Override
   public int getMaxWireLength() {
      return (Integer)CommonConfig.LARGE_CONNECTOR_MAX_LENGTH.get();
   }
}

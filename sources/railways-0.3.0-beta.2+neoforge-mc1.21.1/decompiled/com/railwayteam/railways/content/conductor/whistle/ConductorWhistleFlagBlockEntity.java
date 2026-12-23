package com.railwayteam.railways.content.conductor.whistle;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.schedule.Schedule;
import com.simibubi.create.content.trains.schedule.ScheduleEntry;
import com.simibubi.create.content.trains.schedule.destination.DestinationInstruction;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ConductorWhistleFlagBlockEntity extends SmartBlockEntity implements TransformableBlockEntity {
   public TrackTargetingBehaviour<GlobalStation> station;
   private boolean tickedOnce = false;
   private DyeColor color = DyeColor.RED;

   public ConductorWhistleFlagBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.setLazyTickRate(100);
   }

   protected String targetStationName() {
      return "<ConductorFlag>" + this.getBlockPos().toShortString();
   }

   public DyeColor getColor() {
      return this.color;
   }

   public void setColor(DyeColor color) {
      this.color = color;
   }

   public void lazyTick() {
      super.lazyTick();
      if (!this.level.isClientSide) {
         if (this.station.getEdgePoint() == null) {
            this.station.tick();
         }

         if (this.station.getEdgePoint() != null) {
            ((GlobalStation)this.station.getEdgePoint()).name = this.targetStationName();
         }

         if (this.tickedOnce) {
            boolean found = false;

            for (Train train : Create.RAILWAYS.trains.values()) {
               Schedule schedule = train.runtime == null ? null : train.runtime.getSchedule();
               if (schedule != null
                  && schedule.entries.size() == 1
                  && ((ScheduleEntry)schedule.entries.get(0)).instruction instanceof DestinationInstruction destInst
                  && destInst.getData() != null
                  && destInst.getData().getString("Text").equals(this.targetStationName())) {
                  if (!train.runtime.completed) {
                     found = true;
                     break;
                  }

                  train.runtime.discardSchedule();
               }
            }

            if (!found) {
               this.level.setBlock(this.getBlockPos(), Blocks.AIR.defaultBlockState(), 3);
               return;
            }
         } else {
            this.tickedOnce = true;
         }
      }
   }

   public void transform(BlockEntity blockEntity, StructureTransform transform) {
      this.station.transform(blockEntity, transform);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      this.station = new TrackTargetingBehaviour(this, EdgePointType.STATION);
      behaviours.add(this.station);
   }

   protected void write(CompoundTag tag, Provider lookupProvider, boolean clientPacket) {
      super.write(tag, lookupProvider, clientPacket);
      tag.putByte("SelectedColor", ConductorEntity.idFrom(this.color));
   }

   protected void read(CompoundTag tag, Provider lookupProvider, boolean clientPacket) {
      super.read(tag, lookupProvider, clientPacket);
      this.color = ConductorEntity.colorFrom(tag.getByte("SelectedColor"));
   }
}

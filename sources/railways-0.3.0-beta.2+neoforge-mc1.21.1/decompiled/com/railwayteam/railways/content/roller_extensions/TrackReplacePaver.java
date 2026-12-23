package com.railwayteam.railways.content.roller_extensions;

import com.railwayteam.railways.content.roller_extensions.neoforge.TrackReplacePaverImpl;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.simibubi.create.content.contraptions.actors.roller.PaveTask;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public class TrackReplacePaver {
   @Internal
   public static boolean tickInstantly;

   public static void pave(MovementContext context, BlockPos pos, BlockState stateToPaveWith, @Nullable PaveTask trackProfile) {
      BlockPos trackPos = pos.above();
      if (trackProfile != null) {
         Couple<Integer> key = Couple.create(trackPos.getX(), trackPos.getZ());
         if (trackProfile.keys().contains(key)) {
            int height = (int)trackProfile.get(key);
            trackPos = new BlockPos(trackPos.getX(), height + 1, trackPos.getZ());
         }
      }

      BlockState replacedState;
      if ((replacedState = context.world.getBlockState(trackPos)).getBlock() instanceof ITrackBlock
         && stateToPaveWith.getBlock() instanceof ITrackBlock newTrackBlock) {
         FilterItemStack filter = context.getFilterFromBE();
         if (replacedState.getBlock() != stateToPaveWith.getBlock()) {
            boolean restoreBE = false;
            Pair<Block, Boolean> casingData = null;
            Map<BlockPos, BezierConnection> connections = new HashMap<>();
            if (replacedState.getOptionalValue(TrackBlock.HAS_BE).orElse(false) && context.world.getBlockEntity(trackPos) instanceof TrackBlockEntity trackBE) {
               restoreBE = true;
               casingData = Pair.of(((IHasTrackCasing)trackBE).getTrackCasing(), ((IHasTrackCasing)trackBE).isAlternate());
               connections.putAll(trackBE.getConnections());
               trackBE.getConnections().clear();

               for (BlockPos key : connections.keySet()) {
                  if (context.world.getBlockEntity(key) instanceof TrackBlockEntity otherBE) {
                     otherBE.getConnections().remove(trackPos);
                  }
               }

               trackBE.invalidate();
            }

            for (Property property : replacedState.getProperties()) {
               if (stateToPaveWith.hasProperty(property)) {
                  stateToPaveWith = (BlockState)stateToPaveWith.setValue(property, replacedState.getValue(property));
               }
            }

            ItemStack held = extract(filter, context);
            if (!held.isEmpty()) {
               tickInstantly = true;
               context.world.setBlock(trackPos, stateToPaveWith, 3);
               tickInstantly = false;
            }

            if (restoreBE && context.world.getBlockEntity(trackPos) instanceof TrackBlockEntity trackBE) {
               for (Entry<BlockPos, BezierConnection> entry : connections.entrySet()) {
                  if (context.world.getBlockEntity(entry.getKey()) instanceof TrackBlockEntity otherBE) {
                     trackBE.getConnections().put(entry.getKey(), entry.getValue());
                     otherBE.getConnections().put(trackPos, entry.getValue().secondary());
                  }
               }

               if (casingData != null) {
                  ((IHasTrackCasing)trackBE).setTrackCasing((Block)casingData.getFirst());
                  ((IHasTrackCasing)trackBE).setAlternate((Boolean)casingData.getSecond());
               }
            }
         }

         if (context.world.getBlockEntity(trackPos) instanceof TrackBlockEntity trackBE) {
            boolean changed = false;

            for (Entry<BlockPos, BezierConnection> entry : trackBE.getConnections().entrySet()) {
               BezierConnection connection = entry.getValue();
               int requiredTracksForTurn = (connection.getSegmentCount() + 1) / 2;
               if (connection.getMaterial() != newTrackBlock.getMaterial() && !extract(filter, context, requiredTracksForTurn).isEmpty()) {
                  connection.setMaterial(newTrackBlock.getMaterial());
                  if (context.world.getBlockEntity(entry.getKey()) instanceof TrackBlockEntity other && other.getConnections().containsKey(trackPos)) {
                     ((BezierConnection)other.getConnections().get(trackPos)).setMaterial(newTrackBlock.getMaterial());
                     other.notifyUpdate();
                  }

                  changed = true;
               }
            }

            if (changed) {
               trackBE.notifyUpdate();
            }
         }
      }
   }

   public static ItemStack extract(FilterItemStack filter, MovementContext context) {
      return extract(filter, context, 1);
   }

   public static ItemStack extract(FilterItemStack filter, MovementContext context, int amt) {
      return TrackReplacePaverImpl.extract(filter, context, amt);
   }
}

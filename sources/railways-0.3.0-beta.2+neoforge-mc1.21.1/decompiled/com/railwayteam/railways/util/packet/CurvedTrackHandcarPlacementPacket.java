package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.handcar.HandcarItem;
import com.railwayteam.railways.multiloader.C2SPacket;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.trains.graph.TrackGraphLocation;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.simibubi.create.content.trains.track.TrackTargetingBlockItem.OverlapResult;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.mutable.MutableObject;

public class CurvedTrackHandcarPlacementPacket implements C2SPacket {
   private final BlockPos pos;
   private final BlockPos targetPos;
   private final boolean front;
   private final int segment;
   private final int slot;

   public CurvedTrackHandcarPlacementPacket(BlockPos pos, BlockPos targetPos, int segment, boolean front, int slot) {
      this.pos = pos;
      this.targetPos = targetPos;
      this.segment = segment;
      this.front = front;
      this.slot = slot;
   }

   public CurvedTrackHandcarPlacementPacket(FriendlyByteBuf buf) {
      this.pos = buf.readBlockPos();
      this.targetPos = buf.readBlockPos();
      this.segment = buf.readVarInt();
      this.front = buf.readBoolean();
      this.slot = buf.readVarInt();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeBlockPos(this.pos);
      buffer.writeBlockPos(this.targetPos);
      buffer.writeVarInt(this.segment);
      buffer.writeBoolean(this.front);
      buffer.writeVarInt(this.slot);
   }

   protected void actuallyHandle(ServerPlayer player, TrackBlockEntity be) {
      BezierTrackPointLocation targetLocation = new BezierTrackPointLocation(this.targetPos, this.segment);
      BezierConnection bc = (BezierConnection)be.getConnections().get(this.targetPos);
      if (bc != null) {
         TrackType trackType = bc.getMaterial().trackType;
         if (trackType == TrackType.STANDARD || trackType == CRTrackMaterials.CRTrackType.UNIVERSAL) {
            ItemStack stack = player.getInventory().getItem(this.slot);
            if (stack.getItem() instanceof HandcarItem handcarItem) {
               MutableObject var13 = new MutableObject(null);
               MutableObject resultLoc = new MutableObject(null);
               HandcarItem.withGraphLocation(player.level(), this.pos, this.front, targetLocation, (overlap, location) -> {
                  var13.setValue(overlap);
                  resultLoc.setValue(location);
               });
               if (var13.getValue() == OverlapResult.VALID && resultLoc.getValue() != null) {
                  TrackGraphLocation loc = (TrackGraphLocation)resultLoc.getValue();
                  Direction assemblyDirection = Direction.fromYRot(player.getYRot());
                  if (!this.front) {
                     assemblyDirection = assemblyDirection.getOpposite();
                  }

                  boolean success = handcarItem.placeHandcar(loc, player.level(), player, this.pos, assemblyDirection);
                  if (success) {
                     stack.shrink(1);
                  }
               } else {
                  if (var13.getValue() != null && ((OverlapResult)var13.getValue()).feedback != null) {
                     player.displayClientMessage(
                        CreateLang.translateDirect(((OverlapResult)var13.getValue()).feedback, new Object[0]).withStyle(ChatFormatting.RED), true
                     );
                     AllSoundEvents.DENY.play(player.level(), null, this.pos, 0.5F, 1.0F);
                  }
               }
            }
         }
      }
   }

   @Override
   public void handle(ServerPlayer sender) {
      Level world = sender.level();
      if (world != null && world.isLoaded(this.pos)) {
         if (this.pos.closerThan(sender.blockPosition(), 64.0)) {
            if (world.getBlockEntity(this.pos) instanceof TrackBlockEntity tbe) {
               this.actuallyHandle(sender, tbe);
            }
         }
      }
   }
}

package com.railwayteam.railways.content.handcar;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.mixin_interfaces.IDeployAnywayBlockItem;
import com.railwayteam.railways.mixin_interfaces.IHandcarTrain;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.util.packet.CurvedTrackHandcarPlacementPacket;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;
import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.entity.AddTrainPacket;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TravellingPoint;
import com.simibubi.create.content.trains.entity.TravellingPoint.SteerDirection;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackGraphHelper;
import com.simibubi.create.content.trains.graph.TrackGraphLocation;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.graph.TrackNodeLocation;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackBlockOutline.BezierPointSelection;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.simibubi.create.content.trains.track.TrackTargetingBlockItem.OverlapResult;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public class HandcarItem extends BlockItem implements IDeployAnywayBlockItem {
   public HandcarItem(Block block, Properties properties) {
      super(block, properties);
   }

   private HandcarBlock getBogeyBlock() {
      return (HandcarBlock)this.getBlock();
   }

   @NotNull
   public InteractionResult useOn(@NotNull UseOnContext context) {
      ItemStack stack = context.getItemInHand();
      BlockPos pos = context.getClickedPos();
      Level level = context.getLevel();
      BlockState state = level.getBlockState(pos);
      Player player = context.getPlayer();
      if (player == null) {
         return InteractionResult.FAIL;
      }

      if (state.getBlock() instanceof ITrackBlock track) {
         TrackType trackType = track.getMaterial().trackType;
         if (trackType != TrackType.STANDARD && trackType != CRTrackMaterials.CRTrackType.UNIVERSAL) {
            return InteractionResult.FAIL;
         }

         if (level.isClientSide) {
            return InteractionResult.SUCCESS;
         }

         Vec3 lookAngle = player.getLookAngle();
         Pair<Vec3, AxisDirection> nearestAxis = track.getNearestTrackAxis(level, pos, state, lookAngle);
         Vec3 axisVec = (Vec3)nearestAxis.getFirst();
         boolean front = nearestAxis.getSecond() == AxisDirection.POSITIVE;
         Axis axis = Math.abs(axisVec.x) > Math.abs(axisVec.z) ? Axis.X : Axis.Z;
         Direction assemblyDirection = axis == Axis.X ? (front ? Direction.EAST : Direction.WEST) : (front ? Direction.SOUTH : Direction.NORTH);
         MutableObject<OverlapResult> result = new MutableObject(null);
         MutableObject<TrackGraphLocation> resultLoc = new MutableObject(null);
         withGraphLocation(level, pos, front, null, (overlap, location) -> {
            result.setValue(overlap);
            resultLoc.setValue(location);
         });
         if (((OverlapResult)result.getValue()).feedback != null) {
            player.displayClientMessage(
               CreateLang.translateDirect(((OverlapResult)result.getValue()).feedback, new Object[0]).withStyle(ChatFormatting.RED), true
            );
            AllSoundEvents.DENY.play(level, null, pos, 0.5F, 1.0F);
            return InteractionResult.FAIL;
         }

         TrackGraphLocation loc = (TrackGraphLocation)resultLoc.getValue();
         if (loc == null) {
            return InteractionResult.FAIL;
         }

         boolean success = this.placeHandcar(loc, level, player, pos, assemblyDirection);
         if (success) {
            stack.shrink(1);
         }

         return success ? InteractionResult.SUCCESS : InteractionResult.FAIL;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Internal
   @NotNull
   public boolean placeHandcar(TrackGraphLocation trackGraphLocation, Level level, Player player, BlockPos soundPos, Direction assemblyDirection) {
      TrackGraph graph = trackGraphLocation.graph;
      TrackNode node1 = graph.locateNode((TrackNodeLocation)trackGraphLocation.edge.getFirst());
      TrackNode node2 = graph.locateNode((TrackNodeLocation)trackGraphLocation.edge.getSecond());
      if (node1 != null && node2 != null) {
         TrackEdge edge = (TrackEdge)graph.getConnectionsFrom(node1).get(node2);
         if (edge == null) {
            return false;
         }

         double offset = this.getBogeyBlock().getWheelPointSpacing() / 2.0;
         TravellingPoint tp1 = new TravellingPoint(node1, node2, edge, trackGraphLocation.position, false);
         TravellingPoint tp2 = new TravellingPoint(node1, node2, edge, trackGraphLocation.position, false);
         tp1.travel(graph, offset, tp1.steer(SteerDirection.NONE, new Vec3(0.0, 1.0, 0.0)));
         tp2.travel(graph, -offset, tp2.steer(SteerDirection.NONE, new Vec3(0.0, 1.0, 0.0)));
         if (level instanceof ServerLevel serverLevel) {
            Train train = this.makeTrain(player.getUUID(), graph, tp1, tp2, serverLevel, soundPos, assemblyDirection);
            if (train == null) {
               return false;
            }

            AllSoundEvents.CONTROLLER_CLICK.play(level, null, soundPos, 1.0F, 1.0F);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public boolean useOnCurve(BezierPointSelection selection, ItemStack stack) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      TrackBlockEntity be = selection.blockEntity();
      BezierTrackPointLocation loc = selection.loc();
      boolean front = player.getLookAngle().dot(selection.direction()) < 0.0;
      BezierConnection bc = (BezierConnection)be.getConnections().get(loc.curveTarget());
      TrackType trackType = bc.getMaterial().trackType;
      if (trackType != TrackType.STANDARD && trackType != CRTrackMaterials.CRTrackType.UNIVERSAL) {
         return false;
      }

      CRPackets.PACKETS.send(new CurvedTrackHandcarPlacementPacket(be.getBlockPos(), loc.curveTarget(), loc.segment(), front, player.getInventory().selected));
      return true;
   }

   @Nullable
   private Train makeTrain(
      UUID owner, TrackGraph graph, TravellingPoint tp1, TravellingPoint tp2, ServerLevel level, BlockPos referencePos, Direction assemblyDirection
   ) {
      HandcarBlock handcarBlock = this.getBogeyBlock();
      CarriageContraption contraption = new CarriageContraption(assemblyDirection);
      BlockPos tempOrigin = new BlockPos(referencePos.getX(), level.getMaxBuildHeight() - 5, referencePos.getZ());
      BlockPos handcarWorldPos = tempOrigin;
      Direction safeAssemblyDirection = assemblyDirection.getAxis().isVertical() ? Direction.EAST : assemblyDirection;
      BlockPos seatWorldPos = tempOrigin.relative(safeAssemblyDirection);
      BlockState handcarState = (BlockState)handcarBlock.defaultBlockState().setValue(AbstractBogeyBlock.AXIS, safeAssemblyDirection.getAxis());
      BlockState seatState = ((SeatBlock)AllBlocks.SEATS.get(DyeColor.RED).get()).defaultBlockState();
      level.setBlock(handcarWorldPos, handcarState, 18);
      level.setBlock(seatWorldPos, seatState, 18);
      boolean assembled = false;

      try {
         assembled = contraption.assemble(level, handcarWorldPos);
      } catch (Throwable t) {
         Railways.LOGGER.error("Failed to assemble handcar contraption", t);
      } finally {
         level.setBlock(handcarWorldPos, Blocks.AIR.defaultBlockState(), 18);
         level.setBlock(seatWorldPos, Blocks.AIR.defaultBlockState(), 18);
      }

      if (!assembled) {
         return null;
      }

      CompoundTag handcarNbt = new CompoundTag();
      CompoundTag bogeyData = new CompoundTag();
      bogeyData.putBoolean("UpsideDown", false);
      bogeyData.putString("BogeyStyle", "railways:handcar");
      handcarNbt.put("BogeyData", bogeyData);
      handcarNbt.putString("id", "railways:bogey");
      BlockPos localHandcarPos = BlockPos.ZERO;
      BlockPos localSeatPos = seatWorldPos.subtract(handcarWorldPos);
      StructureBlockInfo info = (StructureBlockInfo)contraption.getBlocks().get(localHandcarPos);
      if (info != null) {
         contraption.getBlocks().put(localHandcarPos, new StructureBlockInfo(localHandcarPos, info.state(), handcarNbt));
      }

      if (!contraption.getSeats().contains(localSeatPos)) {
         contraption.getSeats().add(localSeatPos);
      }

      CarriageBogey bogey = new CarriageBogey(handcarBlock, false, new CompoundTag(), tp1, tp2);
      Carriage carriage = new Carriage(bogey, null, 0);
      Train train = new Train(UUID.randomUUID(), owner, graph, List.of(carriage), new ArrayList(), true, 0);
      ((IHandcarTrain)train).railways$setHandcar(true);
      carriage.setContraption(level, contraption);
      train.name = Component.translatable("block.railways.handcar");
      train.collectInitiallyOccupiedSignalBlocks();
      Create.RAILWAYS.addTrain(train);
      CatnipServices.NETWORK.sendToAllClients(new AddTrainPacket(train));
      return train;
   }

   public static void withGraphLocation(
      Level level, BlockPos pos, boolean front, BezierTrackPointLocation targetBezier, BiConsumer<OverlapResult, TrackGraphLocation> callback
   ) {
      BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof ITrackBlock track) {
         List var12 = track.getTrackAxes(level, pos, state);
         if (targetBezier == null && var12.size() > 1) {
            callback.accept(OverlapResult.JUNCTION, null);
         } else {
            AxisDirection targetDirection = front ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE;
            TrackGraphLocation location = targetBezier != null
               ? TrackGraphHelper.getBezierGraphLocationAt(level, pos, targetDirection, targetBezier)
               : TrackGraphHelper.getGraphLocationAt(level, pos, targetDirection, (Vec3)var12.get(0));
            if (location == null) {
               callback.accept(OverlapResult.NO_TRACK, null);
            } else {
               Couple<TrackNode> nodes = location.edge.map(location.graph::locateNode);
               TrackEdge edge = location.graph.getConnection(nodes);
               if (edge != null) {
                  callback.accept(OverlapResult.VALID, location);
               }
            }
         }
      } else {
         callback.accept(OverlapResult.NO_TRACK, null);
      }
   }
}

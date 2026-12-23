package com.mrh0.createaddition.event;

import com.mrh0.createaddition.blocks.liquid_blaze_burner.LiquidBlazeBurnerBlock;
import com.mrh0.createaddition.blocks.portable_energy_interface.PortableEnergyManager;
import com.mrh0.createaddition.debug.CADebugger;
import com.mrh0.createaddition.energy.network.WireGraph;
import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CAItems;
import com.mrh0.createaddition.network.ObservePacketPayload;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.level.ChunkEvent.Load;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Pre;

@EventBusSubscriber
public class GameEvents {
   private static final Direction[] horizontalDirections = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

   @SubscribeEvent
   public static void levelTickEvent(Pre evt) {
      if (!evt.getLevel().isClientSide()) {
         WireGraph.tick(evt.getLevel());
      }
   }

   @SubscribeEvent
   public static void serverTickEvent(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre evt) {
      PortableEnergyManager.tick();
   }

   @SubscribeEvent
   public static void clientTickEvent(Post evt) {
      ObservePacketPayload.tick();
      CADebugger.tick();
   }

   @SubscribeEvent
   public static void chunkLoadEvent(Load evt) {
      if (evt.getLevel() instanceof ServerLevel level && evt.getChunk() instanceof LevelChunk chunk) {
         WireGraph.chunkLoaded(level, chunk);
      }
   }

   @SubscribeEvent
   public static void LevelUnload(Unload event) {
      if (event.getLevel() instanceof ServerLevel level) {
         WireGraph.levelUnloaded(level);
      }
   }

   @SubscribeEvent
   public static void interact(RightClickBlock evt) {
      try {
         if (evt.getLevel().isClientSide()) {
            return;
         }

         BlockState state = evt.getLevel().getBlockState(evt.getPos());
         if (evt.getItemStack().getItem() == CAItems.STRAW.get()
            && evt.getLevel().getBlockEntity(evt.getPos()) instanceof BlazeBurnerBlockEntity
            && state.is((Block)AllBlocks.BLAZE_BURNER.get())) {
            BlockState newState = (BlockState)((BlockState)CABlocks.LIQUID_BLAZE_BURNER
                  .getDefaultState()
                  .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SMOULDERING))
               .setValue(LiquidBlazeBurnerBlock.FACING, (Direction)state.getValue(BlazeBurnerBlock.FACING));
            evt.getLevel().setBlockAndUpdate(evt.getPos(), newState);
            if (!evt.getEntity().isCreative()) {
               evt.getItemStack().shrink(1);
            }

            evt.setCancellationResult(InteractionResult.SUCCESS);
            evt.setCanceled(true);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }
   }
}

package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.simibubi.create.content.trains.track.TrackMaterial;
import java.util.Arrays;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

public class TrackDemoCommand {
   public static ArgumentBuilder<CommandSourceStack, ?> register() {
      return ((LiteralArgumentBuilder)Commands.literal("track_demo").requires(cs -> cs.hasPermission(2)))
         .then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
            BlockPos origin = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
            MutableBlockPos pos = origin.mutable();

            for (TrackMaterial material : TrackMaterial.ALL.values()) {
               ServerLevel level = ((CommandSourceStack)ctx.getSource()).getLevel();
               BlockState trackState = material.getBlock().defaultBlockState();
               level.setBlockAndUpdate(pos, trackState);
               if (material.sleeperIngredient != null && !material.sleeperIngredient.isEmpty()) {
                  ItemStack first = Arrays.stream(material.sleeperIngredient.getItems()).findFirst().orElse(ItemStack.EMPTY);
                  if (first.getItem() instanceof BlockItem blockItem) {
                     BlockState baseState = blockItem.getBlock().defaultBlockState();
                     if (baseState.hasProperty(SlabBlock.TYPE)) {
                        baseState = (BlockState)baseState.setValue(SlabBlock.TYPE, SlabType.DOUBLE);
                     }

                     level.setBlockAndUpdate(pos.east(3), baseState);
                     level.setBlockAndUpdate(pos.east(3).above(), baseState);
                  }
               }

               pos.move(0, 0, 1);
            }

            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Placed tracks"), true);
            return 1;
         }));
   }
}

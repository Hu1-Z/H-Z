package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRItems;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class ConductorDemoCommand {
   public static ArgumentBuilder<CommandSourceStack, ?> register() {
      return ((LiteralArgumentBuilder)Commands.literal("conductor_demo").requires(cs -> cs.hasPermission(2)))
         .then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
            BlockPos origin = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
            MutableBlockPos pos = origin.mutable();
            Set<String> customCapNames = new HashSet<>();
            customCapNames.addAll(CRBlockPartials.CUSTOM_CONDUCTOR_CAPS.keySet());
            customCapNames.addAll(CRBlockPartials.CUSTOM_CONDUCTOR_SKINS.keySet());
            Set<String> customConductorNames = CRBlockPartials.CUSTOM_CONDUCTOR_SKINS_FOR_NAME.keySet();
            int i = 0;

            for (String name : customCapNames) {
               ItemStack capStack = CRItems.ITEM_CONDUCTOR_CAP.get(DyeColor.values()[i++ % DyeColor.values().length]).asStack();
               capStack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
               spawnConductor(((CommandSourceStack)ctx.getSource()).getLevel(), pos, capStack, null);
               pos.move(Direction.NORTH);
            }

            for (String name : customConductorNames) {
               ItemStack capStack = CRItems.ITEM_CONDUCTOR_CAP.get(DyeColor.values()[i++ % DyeColor.values().length]).asStack();
               spawnConductor(((CommandSourceStack)ctx.getSource()).getLevel(), pos, capStack, name);
               pos.move(Direction.NORTH);
            }

            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Spawned custom conductors"), true);
            return 1;
         }));
   }

   private static void spawnConductor(Level level, BlockPos pos, ItemStack headStack, @Nullable String name) {
      ConductorEntity conductor = ConductorEntity.spawn(level, pos, headStack);
      if (conductor != null && name != null) {
         conductor.setCustomName(Component.literal(name));
         conductor.setCustomNameVisible(true);
      }
   }
}

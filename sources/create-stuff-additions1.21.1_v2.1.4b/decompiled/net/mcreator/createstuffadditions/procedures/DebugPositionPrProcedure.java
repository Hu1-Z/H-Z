package net.mcreator.createstuffadditions.procedures;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class DebugPositionPrProcedure {
   public static void execute(CommandContext<CommandSourceStack> arguments, Entity entity) {
      if (entity != null) {
         CreateSaModVariables.db_x = DoubleArgumentType.getDouble(arguments, "x");
         CreateSaModVariables.db_y = DoubleArgumentType.getDouble(arguments, "y");
         CreateSaModVariables.db_z = DoubleArgumentType.getDouble(arguments, "z");
         if (entity instanceof Player _player && !_player.level().isClientSide()) {
            _player.displayClientMessage(
               Component.literal(
                  DoubleArgumentType.getDouble(arguments, "x")
                     + " "
                     + DoubleArgumentType.getDouble(arguments, "y")
                     + " "
                     + DoubleArgumentType.getDouble(arguments, "z")
               ),
               false
            );
         }
      }
   }
}

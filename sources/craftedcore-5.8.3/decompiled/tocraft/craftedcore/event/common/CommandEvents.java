package tocraft.craftedcore.event.common;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands.CommandSelection;
import tocraft.craftedcore.event.Event;
import tocraft.craftedcore.event.EventFactory;

public final class CommandEvents {
   public static final Event<CommandEvents.CommandRegistration> REGISTRATION = EventFactory.createWithVoid();

   @FunctionalInterface
   public interface CommandRegistration {
      void register(CommandDispatcher<CommandSourceStack> var1, CommandBuildContext var2, CommandSelection var3);
   }
}

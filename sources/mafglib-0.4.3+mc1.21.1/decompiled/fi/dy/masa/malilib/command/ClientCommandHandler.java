package fi.dy.masa.malilib.command;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.interfaces.IClientCommandListener;
import fi.dy.masa.malilib.interfaces.ICommandDispatcher;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.ApiStatus.Internal;

public class ClientCommandHandler implements ICommandDispatcher {
   public static final ClientCommandHandler INSTANCE = new ClientCommandHandler();
   private final List<IClientCommandListener> commands = new ArrayList<>();

   @Override
   public void registerCommand(IClientCommandListener command) {
      if (!this.commands.contains(command)) {
         if (this.checkIfAvailable(command.getCommand())) {
            this.commands.add(command);
         } else {
            MaLiLib.LOGGER.error("ClientCommandHandler: Tried to register a duplicate command '{}'.", command.getCommand());
         }
      }
   }

   private boolean checkIfAvailable(String command) {
      AtomicBoolean valid = new AtomicBoolean(true);
      this.commands.forEach(handler -> {
         if (handler.getCommand().equalsIgnoreCase(command)) {
            valid.set(false);
         }
      });
      return valid.get();
   }

   @Internal
   public boolean onSendClientMessage(String message, Minecraft mc) {
      if (!this.commands.isEmpty()) {
         for (IClientCommandListener command : this.commands) {
            if (message.startsWith(command.getCommand())) {
               List<String> args = Arrays.stream(message.split("\\s+")).toList();
               if (args.getFirst().equalsIgnoreCase(command.getCommand())) {
                  return command.execute(args, mc);
               }
            }
         }
      }

      return false;
   }
}

package bin.cnpcplus;

import com.mojang.brigadier.tree.CommandNode;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class NoppesCommandBlockAccess {
   private static Field requirementField;

   private NoppesCommandBlockAccess() {
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      CommandNode<CommandSourceStack> root = event.getDispatcher().getRoot().getChild("noppes");
      if (root != null) {
         try {
            if (requirementField == null) {
               requirementField = CommandNode.class.getDeclaredField("requirement");
               requirementField.setAccessible(true);
            }

            widen(root, Collections.newSetFromMap(new IdentityHashMap<>()));
         } catch (ReflectiveOperationException | RuntimeException e) {
            CnpcPlus.LOGGER.error("Failed to widen /noppes for command blocks", e);
         }
      }
   }

   private static void widen(CommandNode<CommandSourceStack> node, Set<CommandNode<CommandSourceStack>> seen) throws ReflectiveOperationException {
      if (seen.add(node)) {
         Predicate<CommandSourceStack> original = node.getRequirement();
         requirementField.set(node, (Predicate<CommandSourceStack>)s -> original.test(s) || !(s.getEntity() instanceof ServerPlayer) && s.hasPermission(2));

         for (CommandNode<CommandSourceStack> child : node.getChildren()) {
            widen(child, seen);
         }
      }
   }
}

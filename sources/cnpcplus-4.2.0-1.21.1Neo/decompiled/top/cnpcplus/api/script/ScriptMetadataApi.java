package top.cnpcplus.api.script;

import bin.cnpcplus.script.ApiCompletion;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import noppes.npcs.ForgeEventHandler;
import noppes.npcs.api.wrapper.ItemScriptedWrapper;
import noppes.npcs.blocks.tiles.TileScripted;
import noppes.npcs.blocks.tiles.TileScriptedDoor;
import noppes.npcs.constants.EnumScriptType;
import noppes.npcs.controllers.IScriptHandler;
import noppes.npcs.controllers.ScriptContainer;
import noppes.npcs.controllers.data.ForgeScriptData;
import noppes.npcs.controllers.data.PlayerScriptData;
import noppes.npcs.entity.data.DataScript;
import top.cnpcplus.script.tools.ScriptApiRegistry;

public final class ScriptMetadataApi {
   private static volatile Map<String, ScriptMetadataApi.Globals> registrations = Map.of();

   private ScriptMetadataApi() {
   }

   public static String contextId(IScriptHandler handler) {
      if (handler instanceof DataScript) {
         return "cnpcplus:npc";
      } else if (handler instanceof PlayerScriptData) {
         return "cnpcplus:player";
      } else if (handler instanceof TileScriptedDoor) {
         return "cnpcplus:block_door";
      } else if (handler instanceof TileScripted) {
         return "cnpcplus:block";
      } else if (handler instanceof ItemScriptedWrapper) {
         return "cnpcplus:item";
      } else {
         return handler instanceof ForgeScriptData ? "cnpcplus:forge_event" : "cnpcplus:unknown";
      }
   }

   public static String legacyContext(String contextId) {
      return switch (contextId) {
         case "cnpcplus:npc" -> "NpcEvent";
         case "cnpcplus:player" -> "PlayerEvent";
         case "cnpcplus:block" -> "BlockEvent";
         case "cnpcplus:block_door" -> "BlockDoorEvent";
         case "cnpcplus:item" -> "ItemEvent";
         case "cnpcplus:forge_event" -> "ForgeEvent";
         default -> contextId;
      };
   }

   public static List<ScriptMetadataApi.HookDescriptor> hooks(String contextId) {
      EnumScriptType[] types = switch (contextId) {
         case "cnpcplus:npc" -> EnumScriptType.npcScripts;
         case "cnpcplus:player" -> EnumScriptType.playerScripts;
         case "cnpcplus:block" -> EnumScriptType.blockScripts;
         case "cnpcplus:block_door" -> EnumScriptType.doorScripts;
         case "cnpcplus:item" -> EnumScriptType.itemScripts;
         default -> new EnumScriptType[0];
      };
      return contextId.equals("cnpcplus:forge_event")
         ? hooks(contextId, ForgeEventHandler.eventNames)
         : hooks(contextId, Arrays.stream(types).map(type -> type.function).toList());
   }

   public static List<ScriptMetadataApi.HookDescriptor> hooks(String contextId, List<String> names) {
      return names.stream().map(name -> {
         Class<?> type = ApiCompletion.hookEventType(legacyContext(contextId), name);
         return new ScriptMetadataApi.HookDescriptor(name, type == null ? "" : type.getName());
      }).toList();
   }

   public static List<ScriptMetadataApi.GlobalDescriptor> globals(String contextId) {
      TreeMap<String, ScriptMetadataApi.GlobalDescriptor> globals = new TreeMap<>();
      ScriptContainer.Data
         .forEach(
            (name, value) -> {
               if (value != null) {
                  globals.put(
                     name,
                     new ScriptMetadataApi.GlobalDescriptor(
                        name,
                        value instanceof Class<?> type ? type.getName() : value.getClass().getName(),
                        value instanceof Class ? ScriptMetadataApi.BindingKind.TYPE : ScriptMetadataApi.BindingKind.VALUE
                     )
                  );
               }
            }
         );

      for (Entry<String, Class<?>> entry : ScriptApiRegistry.roots().entrySet()) {
         if (!entry.getKey().equals("Math")) {
            globals.putIfAbsent(
               entry.getKey(), new ScriptMetadataApi.GlobalDescriptor(entry.getKey(), entry.getValue().getName(), ScriptMetadataApi.BindingKind.VALUE)
            );
         }
      }

      globals.put("dump", new ScriptMetadataApi.GlobalDescriptor("dump", "noppes.npcs.controllers.ScriptContainer$Dump", ScriptMetadataApi.BindingKind.VALUE));
      globals.put("log", new ScriptMetadataApi.GlobalDescriptor("log", "noppes.npcs.controllers.ScriptContainer$Log", ScriptMetadataApi.BindingKind.VALUE));

      for (Entry<String, ScriptMetadataApi.Globals> entry : registrations.entrySet().stream().sorted(Entry.comparingByKey()).toList()) {
         if (entry.getValue().contexts.contains(contextId)) {
            for (ScriptMetadataApi.GlobalDescriptor descriptor : entry.getValue().values) {
               globals.put(descriptor.name(), descriptor);
            }
         }
      }

      return List.copyOf(globals.values());
   }

   public static synchronized void registerGlobals(String providerId, Set<String> contextIds, List<ScriptMetadataApi.GlobalDescriptor> descriptors) {
      if (providerId != null && providerId.matches("[a-z0-9_.-]+:[a-z0-9_.-]+") && contextIds != null && !contextIds.isEmpty()) {
         Set<String> contexts = Set.copyOf(contextIds);
         List<ScriptMetadataApi.GlobalDescriptor> values = List.copyOf(descriptors);
         HashSet<String> names = new HashSet<>();

         for (ScriptMetadataApi.GlobalDescriptor value : values) {
            if (value.name() != null
               && value.name().matches("[a-zA-Z_$][a-zA-Z0-9_$]*")
               && value.typeName() != null
               && value.kind() != null
               && names.add(value.name())) {
               if (!ScriptContainer.Data.containsKey(value.name())
                  && !ScriptApiRegistry.roots().containsKey(value.name())
                  && !Set.of("dump", "log").contains(value.name())) {
                  continue;
               }

               throw new IllegalArgumentException("Global " + value.name() + " belongs to the host");
            }

            throw new IllegalArgumentException("global descriptor");
         }

         for (Entry<String, ScriptMetadataApi.Globals> entry : registrations.entrySet()) {
            if (!entry.getKey().equals(providerId)
               && !Collections.disjoint(contexts, entry.getValue().contexts)
               && entry.getValue().values.stream().anyMatch(value -> names.contains(value.name()))) {
               throw new IllegalArgumentException("Global conflict with " + entry.getKey());
            }
         }

         TreeMap<String, ScriptMetadataApi.Globals> updated = new TreeMap<>(registrations);
         updated.put(providerId, new ScriptMetadataApi.Globals(contexts, values));
         registrations = Map.copyOf(updated);
      } else {
         throw new IllegalArgumentException("providerId/contextIds");
      }
   }

   public static synchronized void unregisterGlobals(String providerId) {
      TreeMap<String, ScriptMetadataApi.Globals> updated = new TreeMap<>(registrations);
      updated.remove(providerId);
      registrations = Map.copyOf(updated);
   }

   public enum BindingKind {
      VALUE,
      TYPE,
      FUNCTION;
   }

   public record GlobalDescriptor(String name, String typeName, ScriptMetadataApi.BindingKind kind) {
   }

   private record Globals(Set<String> contexts, List<ScriptMetadataApi.GlobalDescriptor> values) {
   }

   public record HookDescriptor(String name, String eventTypeName) {
   }
}

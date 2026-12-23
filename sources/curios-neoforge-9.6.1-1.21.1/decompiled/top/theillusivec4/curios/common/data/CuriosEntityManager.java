package top.theillusivec4.curios.common.data;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.conditions.ICondition;
import top.theillusivec4.curios.CuriosConstants;
import top.theillusivec4.curios.api.type.ISlotType;

public class CuriosEntityManager extends SimpleJsonResourceReloadListener {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   public static CuriosEntityManager SERVER = new CuriosEntityManager();
   public static CuriosEntityManager CLIENT = new CuriosEntityManager();
   private Map<EntityType<?>, Map<String, ISlotType>> entitySlots = ImmutableMap.of();
   private Map<String, Set<String>> idToMods = ImmutableMap.of();
   private final Map<EntityType<?>, com.google.common.collect.ImmutableMap.Builder<String, ISlotType>> pendingEntitySlots = new HashMap<>();
   private final Map<ResourceLocation, com.google.common.collect.ImmutableMap.Builder<String, ISlotType>> pendingTaggedEntitySlots = new HashMap<>();

   public CuriosEntityManager() {
      super(GSON, "curios/entities");
   }

   protected void apply(@Nonnull Map<ResourceLocation, JsonElement> pObject, @Nonnull ResourceManager pResourceManager, @Nonnull ProfilerFiller pProfiler) {
      Map<ResourceLocation, JsonElement> sortedEntityAssignments = new LinkedHashMap<>();
      pResourceManager.listPacks()
         .forEach(
            packResources -> {
               Set<String> namespaces = packResources.getNamespaces(PackType.SERVER_DATA);
               namespaces.forEach(
                  namespace -> packResources.listResources(
                     PackType.SERVER_DATA,
                     namespace,
                     "curios/entities",
                     (resourceLocationx, inputStreamIoSupplier) -> {
                        String path = resourceLocationx.getPath();
                        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(
                           namespace, path.substring("curios/entities/".length(), path.length() - ".json".length())
                        );
                        JsonElement el = pObject.get(rl);
                        if (el != null) {
                           sortedEntityAssignments.put(rl, el);
                        }
                     }
                  )
               );
            }
         );
      this.pendingEntitySlots.clear();
      this.pendingTaggedEntitySlots.clear();
      Map<String, Builder<String>> namespacesByDefinitionId = new HashMap<>();

      for (Entry<ResourceLocation, JsonElement> entityAssignmentEntry : sortedEntityAssignments.entrySet()) {
         ResourceLocation assignmentLocation = entityAssignmentEntry.getKey();
         if (!assignmentLocation.getPath().startsWith("_")) {
            try {
               JsonObject assignmentJson = GsonHelper.convertToJsonObject(entityAssignmentEntry.getValue(), "top element");
               if (!ICondition.conditionsMatched(JsonOps.INSTANCE, assignmentJson)) {
                  CuriosConstants.LOG.debug("Skipping loading entity file {} as its conditions were not met", assignmentLocation);
               } else {
                  Map<String, ISlotType> parsedSlots = parseSlots(assignmentJson);
                  Pair<Set<EntityType<?>>, Set<ResourceLocation>> parsedEntities = parseEntities(assignmentJson);
                  boolean replace = GsonHelper.getAsBoolean(assignmentJson, "replace", false);

                  for (EntityType<?> entityType : (Set)parsedEntities.getFirst()) {
                     if (replace) {
                        com.google.common.collect.ImmutableMap.Builder<String, ISlotType> slotBuilder = ImmutableMap.builder();
                        slotBuilder.putAll(parsedSlots);
                        this.pendingEntitySlots.put(entityType, slotBuilder);
                     } else {
                        this.pendingEntitySlots.computeIfAbsent(entityType, k -> ImmutableMap.builder()).putAll(parsedSlots);
                     }
                  }

                  for (ResourceLocation resourceLocation : (Set)parsedEntities.getSecond()) {
                     if (replace) {
                        com.google.common.collect.ImmutableMap.Builder<String, ISlotType> slotBuilder = ImmutableMap.builder();
                        slotBuilder.putAll(parsedSlots);
                        this.pendingTaggedEntitySlots.put(resourceLocation, slotBuilder);
                     } else {
                        this.pendingTaggedEntitySlots.computeIfAbsent(resourceLocation, k -> ImmutableMap.builder()).putAll(parsedSlots);
                     }
                  }

                  namespacesByDefinitionId.computeIfAbsent(assignmentLocation.getPath(), k -> ImmutableSet.builder()).add(assignmentLocation.getNamespace());
               }
            } catch (IllegalArgumentException | JsonParseException e) {
               CuriosConstants.LOG.error("Failed to parse curio entity slot assignment {}", assignmentLocation, e);
            }
         }
      }

      Map<String, ISlotType> configuredSlotTypes = new HashMap<>();

      for (String configuredSlotId : CuriosSlotManager.SERVER.getConfigSlots()) {
         CuriosSlotManager.SERVER
            .getSlot(configuredSlotId)
            .ifPresentOrElse(
               slot -> configuredSlotTypes.put(configuredSlotId, slot),
               () -> CuriosConstants.LOG.error("Configured slot type '{}' is missing from the server slot registry", configuredSlotId)
            );
      }

      com.google.common.collect.ImmutableMap.Builder<String, ISlotType> playerSlotBuilder = this.pendingEntitySlots
         .computeIfAbsent(EntityType.PLAYER, k -> ImmutableMap.builder());
      playerSlotBuilder.putAll(configuredSlotTypes);
      this.idToMods = namespacesByDefinitionId.entrySet()
         .stream()
         .collect(ImmutableMap.toImmutableMap(Entry::getKey, entry -> ((Builder)entry.getValue()).build()));
      this.entitySlots = this.pendingEntitySlots
         .entrySet()
         .stream()
         .collect(ImmutableMap.toImmutableMap(Entry::getKey, entry -> ((com.google.common.collect.ImmutableMap.Builder)entry.getValue()).buildKeepingLast()));
   }

   private static Map<String, ISlotType> parseSlots(JsonObject jsonObject) {
      JsonArray jsonSlots = GsonHelper.getAsJsonArray(jsonObject, "slots", new JsonArray());
      Map<String, ISlotType> slots = new HashMap<>();

      for (JsonElement jsonSlot : jsonSlots) {
         String id = jsonSlot.getAsString();
         CuriosSlotManager.SERVER
            .getSlot(id)
            .ifPresentOrElse(slot -> slots.put(id, slot), () -> CuriosConstants.LOG.error("{} is not a registered slot type!", id));
      }

      return slots;
   }

   private static Pair<Set<EntityType<?>>, Set<ResourceLocation>> parseEntities(JsonObject jsonObject) {
      JsonArray jsonEntities = GsonHelper.getAsJsonArray(jsonObject, "entities", new JsonArray());
      Set<EntityType<?>> addEntities = new HashSet<>();
      Set<ResourceLocation> addTags = new HashSet<>();

      for (JsonElement jsonEntity : jsonEntities) {
         String entity = jsonEntity.getAsString();
         if (entity.startsWith("#")) {
            addTags.add(ResourceLocation.parse(entity.substring(1)));
         } else {
            EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(entity)).orElse(null);
            if (type != null) {
               addEntities.add(type);
            } else {
               CuriosConstants.LOG.error("{} is not a registered entity type!", entity);
            }
         }
      }

      return Pair.of(addEntities, addTags);
   }

   public void buildEntitySlotsWithTags(Registry<EntityType<?>> entityTypeRegistry) {
      if (!this.entitySlots.isEmpty()) {
         for (Entry<ResourceLocation, com.google.common.collect.ImmutableMap.Builder<String, ISlotType>> entry : this.pendingTaggedEntitySlots.entrySet()) {
            entityTypeRegistry.getTag(TagKey.create(Registries.ENTITY_TYPE, entry.getKey())).ifPresentOrElse(named -> {
               Map<String, ISlotType> slots = entry.getValue().build();

               for (Holder<EntityType<?>> entityTypeHolder : named) {
                  this.pendingEntitySlots.computeIfAbsent((EntityType<?>)entityTypeHolder.value(), k -> ImmutableMap.builder()).putAll(slots);
               }
            }, () -> CuriosConstants.LOG.error("Couldn't find entity type tag: {}!", entry.getKey()));
         }

         this.entitySlots = this.pendingEntitySlots
            .entrySet()
            .stream()
            .collect(
               ImmutableMap.toImmutableMap(Entry::getKey, entryx -> ((com.google.common.collect.ImmutableMap.Builder)entryx.getValue()).buildKeepingLast())
            );
         CuriosConstants.LOG.info("Loaded {} curio entities", this.pendingEntitySlots.size());
         this.pendingEntitySlots.clear();
         this.pendingTaggedEntitySlots.clear();
      }
   }

   public static ListTag getSyncPacket() {
      ListTag tag = new ListTag();

      for (Entry<EntityType<?>, Map<String, ISlotType>> entry : SERVER.entitySlots.entrySet()) {
         ResourceLocation rl = BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey());
         CompoundTag entity = new CompoundTag();
         entity.putString("Entity", rl.toString());
         ListTag tag1 = new ListTag();

         for (Entry<String, ISlotType> val : entry.getValue().entrySet()) {
            tag1.add(StringTag.valueOf(val.getKey()));
         }

         entity.put("Slots", tag1);
         tag.add(entity);
      }

      return tag;
   }

   public static void applySyncPacket(ListTag tag) {
      Map<EntityType<?>, com.google.common.collect.ImmutableMap.Builder<String, ISlotType>> map = new HashMap<>();

      for (Tag tag1 : tag) {
         if (tag1 instanceof CompoundTag entity) {
            EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(entity.getString("Entity"))).orElse(null);
            if (type != null) {
               for (Tag slot : entity.getList("Slots", 8)) {
                  if (slot instanceof StringTag stringTag) {
                     String id = stringTag.getAsString();
                     CuriosSlotManager.CLIENT.getSlot(id).ifPresent(slotType -> map.computeIfAbsent(type, k -> ImmutableMap.builder()).put(id, slotType));
                  }
               }
            }
         }
      }

      CLIENT.entitySlots = map.entrySet()
         .stream()
         .collect(ImmutableMap.toImmutableMap(Entry::getKey, entry -> ((com.google.common.collect.ImmutableMap.Builder)entry.getValue()).build()));
   }

   public Map<String, ISlotType> getEntitySlots(EntityType<?> type) {
      return (Map<String, ISlotType>)(this.entitySlots.containsKey(type) ? this.entitySlots.get(type) : ImmutableMap.of());
   }

   public Map<String, Set<String>> getModsFromSlots() {
      return ImmutableMap.copyOf(this.idToMods);
   }
}

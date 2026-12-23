package eu.ha3.presencefootsteps.world;

import eu.ha3.presencefootsteps.PresenceFootsteps;
import eu.ha3.presencefootsteps.util.JsonObjectWriter;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public record StateLookup(Map<String, StateLookup.Bucket> substrates) implements Lookup<BlockState> {
   public StateLookup() {
      this(new Object2ObjectLinkedOpenHashMap());
   }

   public SoundsKey getAssociation(BlockState state, String substrate) {
      return this.substrates.getOrDefault(substrate, StateLookup.Bucket.EMPTY).get(state).value;
   }

   @Override
   public void add(String key, String value) {
      SoundsKey sound = SoundsKey.of(value);
      if (sound.isResult()) {
         StateLookup.Key k = StateLookup.Key.of(key, sound);
         this.substrates.computeIfAbsent(k.substrate, StateLookup.Bucket.Substrate::new).add(k);
      }
   }

   @Override
   public Set<String> getSubstrates() {
      return this.substrates.keySet();
   }

   public boolean contains(BlockState state) {
      for (StateLookup.Bucket substrate : this.substrates.values()) {
         if (substrate.contains(state)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void writeToReport(boolean full, JsonObjectWriter writer, Map<String, SoundType> groups) throws IOException {
      writer.each(BuiltInRegistries.BLOCK, block -> {
         BlockState state = block.defaultBlockState();
         SoundType group = block.defaultBlockState().getSoundType();
         if (group != null && group.getStepSound() != null) {
            String substrate = String.format(Locale.ENGLISH, "%.2f_%.2f", group.volume, group.pitch);
            groups.put(group.getStepSound().getLocation().toString() + "@" + substrate, group);
         }

         if (full || !this.contains(state)) {
            writer.object(BuiltInRegistries.BLOCK.getKey(block).toString(), () -> {
               writer.field("class", this.getClassData(state));
               writer.field("tags", this.getTagData(state));
               writer.field("sound", this.getSoundData(group));
               writer.object("associations", () -> this.getSubstrates().forEach(substratex -> {
                  try {
                     SoundsKey association = this.getAssociation(state, substratex);
                     if (association.isResult()) {
                        writer.field(substratex, association.raw());
                     }
                  } catch (IOException var5x) {
                  }
               }));
            });
         }
      });
   }

   private String getSoundData(@Nullable SoundType group) {
      if (group == null) {
         return "NULL";
      } else {
         return group.getStepSound() == null ? "NO_SOUND" : group.getStepSound().getLocation().getPath();
      }
   }

   private String getClassData(BlockState state) {
      String canonicalName = state.getBlock().getClass().getCanonicalName();
      return canonicalName == null ? "<anonymous>" : canonicalName;
   }

   private String getTagData(BlockState state) {
      return BuiltInRegistries.BLOCK
         .getTagNames()
         .filter(state::is)
         .map(TagKey::location)
         .<CharSequence>map(ResourceLocation::toString)
         .collect(Collectors.joining(","));
   }

   private interface Bucket {
      StateLookup.Bucket EMPTY = state -> StateLookup.Key.NULL;

      default void add(StateLookup.Key key) {
      }

      StateLookup.Key get(BlockState var1);

      default boolean contains(BlockState state) {
         return false;
      }

      record Substrate(StateLookup.KeyList wildcards, Map<ResourceLocation, StateLookup.Bucket> blocks, Map<ResourceLocation, StateLookup.Bucket> tags)
         implements StateLookup.Bucket {
         Substrate(String substrate) {
            this(new StateLookup.KeyList(), new Object2ObjectLinkedOpenHashMap(), new Object2ObjectLinkedOpenHashMap());
         }

         @Override
         public void add(StateLookup.Key key) {
            if (key.isWildcard()) {
               this.wildcards.add(key);
            } else {
               (key.isTag() ? this.tags : this.blocks).computeIfAbsent(key.identifier(), StateLookup.Bucket.Tile::new).add(key);
            }
         }

         @Override
         public StateLookup.Key get(BlockState state) {
            StateLookup.Key association = this.getTile(state).get(state);
            return association == StateLookup.Key.NULL ? this.wildcards.findMatch(state) : association;
         }

         @Override
         public boolean contains(BlockState state) {
            return this.getTile(state).contains(state) || this.wildcards.findMatch(state) != StateLookup.Key.NULL;
         }

         private StateLookup.Bucket getTile(BlockState state) {
            return this.blocks.computeIfAbsent(BuiltInRegistries.BLOCK.getKey(state.getBlock()), id -> {
               for (ResourceLocation tag : this.tags.keySet()) {
                  if (state.is(TagKey.create(Registries.BLOCK, tag))) {
                     return this.tags.get(tag);
                  }
               }

               return StateLookup.Bucket.EMPTY;
            });
         }
      }

      record Tile(Map<BlockState, StateLookup.Key> cache, StateLookup.KeyList keys) implements StateLookup.Bucket {
         Tile(ResourceLocation id) {
            this(new Object2ObjectLinkedOpenHashMap(), new StateLookup.KeyList());
         }

         @Override
         public void add(StateLookup.Key key) {
            this.keys.add(key);
         }

         @Override
         public StateLookup.Key get(BlockState state) {
            return this.cache.computeIfAbsent(state, this.keys::findMatch);
         }

         @Override
         public boolean contains(BlockState state) {
            return this.get(state) != StateLookup.Key.NULL;
         }
      }
   }

   private record Key(
      ResourceLocation identifier,
      String substrate,
      Set<StateLookup.Key.Attribute> properties,
      SoundsKey value,
      boolean empty,
      boolean isTag,
      boolean isWildcard
   ) {
      public static final StateLookup.Key NULL = new StateLookup.Key(
         ResourceLocation.withDefaultNamespace("air"), "", ObjectSets.emptySet(), SoundsKey.UNASSIGNED, true, false, false
      );

      public static StateLookup.Key of(String key, SoundsKey value) {
         boolean isTag = key.indexOf(35) == 0;
         if (isTag) {
            key = key.replaceFirst("#", "");
         }

         String id = key.split("[\\.\\[]")[0];
         boolean isWildcard = id.indexOf(42) == 0;
         ResourceLocation identifier = ResourceLocation.withDefaultNamespace("air");
         if (!isWildcard) {
            if (id.indexOf(94) > -1) {
               identifier = ResourceLocation.parse(id.split("\\^")[0]);
               PresenceFootsteps.logger.warn("Metadata entry for " + key + "=" + value.raw() + " was ignored");
            } else {
               identifier = ResourceLocation.parse(id);
            }

            if (!isTag && !BuiltInRegistries.BLOCK.containsKey(identifier)) {
               PresenceFootsteps.logger.warn("Sound registered for unknown block id " + identifier);
            }
         }

         key = key.replace(id, "");
         String substrate = key.replaceFirst("\\[[^\\]]+\\]", "");
         String finalSubstrate = "";
         if (substrate.indexOf(46) > -1) {
            finalSubstrate = substrate.split("\\.")[1];
            key = key.replace(substrate, "");
         }

         Set<StateLookup.Key.Attribute> properties = ObjectArrayList.of(key.replace("[", "").replace("]", "").split(","))
            .stream()
            .filter(line -> line.indexOf(61) > -1)
            .map(StateLookup.Key.Attribute::new)
            .collect(ObjectOpenHashSet.toSet());
         boolean empty = properties.isEmpty();
         return new StateLookup.Key(identifier, finalSubstrate, properties, value, empty, isTag, isWildcard);
      }

      boolean matches(BlockState state) {
         if (this.empty) {
            return true;
         }

         Map<Property<?>, Comparable<?>> entries = state.getValues();
         Set<Property<?>> keys = entries.keySet();

         for (StateLookup.Key.Attribute property : this.properties) {
            for (Property<?> key : keys) {
               if (key.getName().equals(property.name)) {
                  Comparable<?> value = entries.get(key);
                  if (!Objects.toString(value).equalsIgnoreCase(property.value)) {
                     return false;
                  }
               }
            }
         }

         return true;
      }

      @Override
      public String toString() {
         return (this.isTag ? "#" : "")
            + this.identifier
            + "["
            + this.properties.stream().map(StateLookup.Key.Attribute::toString).collect(Collectors.joining())
            + "]."
            + this.substrate
            + "="
            + this.value;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.empty, this.identifier, this.isTag, this.isWildcard, this.properties, this.substrate);
      }

      @Override
      public boolean equals(Object obj) {
         return this == obj || obj != null && this.getClass() == obj.getClass() && this.equals((StateLookup.Key)obj);
      }

      private boolean equals(StateLookup.Key other) {
         return this.isTag == other.isTag
            && this.isWildcard == other.isWildcard
            && this.empty == other.empty
            && Objects.equals(this.identifier, other.identifier)
            && Objects.equals(this.substrate, other.substrate)
            && Objects.equals(this.properties, other.properties);
      }

      private record Attribute(String name, String value) {
         Attribute(String prop) {
            this(prop.split("="));
         }

         Attribute(String[] split) {
            this(split[0], split[1]);
         }

         @Override
         public String toString() {
            return this.name + "=" + this.value;
         }
      }
   }

   private record KeyList(Set<StateLookup.Key> priorityKeys, Set<StateLookup.Key> keys) {
      public KeyList() {
         this(new ObjectLinkedOpenHashSet(), new ObjectLinkedOpenHashSet());
      }

      void add(StateLookup.Key key) {
         Set<StateLookup.Key> keys = this.getSetFor(key);
         keys.remove(key);
         keys.add(key);
      }

      private Set<StateLookup.Key> getSetFor(StateLookup.Key key) {
         return key.empty() ? this.keys : this.priorityKeys;
      }

      public StateLookup.Key findMatch(BlockState state) {
         for (StateLookup.Key i : this.priorityKeys) {
            if (i.matches(state)) {
               return i;
            }
         }

         for (StateLookup.Key i : this.keys) {
            if (i.matches(state)) {
               return i;
            }
         }

         return StateLookup.Key.NULL;
      }
   }
}

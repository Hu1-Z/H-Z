package ru.liko.warbornrenewed.content.armorset;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister.Items;
import ru.liko.warbornrenewed.registry.ModItems;

public final class WarbornArmorSet {
   private final String id;
   private final EnumMap<Type, List<DeferredItem<WarbornArmorItem>>> piecesByType;
   private final List<DeferredItem<WarbornArmorItem>> allPieces;

   private WarbornArmorSet(String id, EnumMap<Type, List<DeferredItem<WarbornArmorItem>>> piecesByType, List<DeferredItem<WarbornArmorItem>> allPieces) {
      this.id = id;
      EnumMap<Type, List<DeferredItem<WarbornArmorItem>>> byTypeCopy = new EnumMap<>(Type.class);
      piecesByType.forEach((type, list) -> byTypeCopy.put(type, List.copyOf(list)));
      this.piecesByType = byTypeCopy;
      this.allPieces = List.copyOf(allPieces);
   }

   public String id() {
      return this.id;
   }

   public Collection<DeferredItem<WarbornArmorItem>> pieces() {
      return this.allPieces;
   }

   public Optional<DeferredItem<WarbornArmorItem>> piece(Type type) {
      return Optional.ofNullable(this.piecesByType.get(type)).flatMap(list -> list.stream().findFirst());
   }

   public List<DeferredItem<WarbornArmorItem>> pieces(Type type) {
      List<DeferredItem<WarbornArmorItem>> list = this.piecesByType.get(type);
      return list == null ? List.of() : list;
   }

   static WarbornArmorSet register(Items items, WarbornArmorSet.Builder builder) {
      EnumMap<Type, List<DeferredItem<WarbornArmorItem>>> registrations = new EnumMap<>(Type.class);
      List<DeferredItem<WarbornArmorItem>> all = new ArrayList<>();
      builder.definitions.forEach((type, definitions) -> {
         List<DeferredItem<WarbornArmorItem>> entries = registrations.computeIfAbsent(type, key -> new ArrayList());

         for (WarbornArmorSet.ArmorPieceDefinition definition : definitions) {
            DeferredItem<WarbornArmorItem> entry = items.register(definition.registryName(), () -> definition.create(type));
            entries.add(entry);
            all.add(entry);
            ModItems.trackArmorPiece(entry);
         }
      });
      return new WarbornArmorSet(builder.id, registrations, all);
   }

   public static WarbornArmorSet.Builder builder(String id) {
      return new WarbornArmorSet.Builder(id);
   }

   public static final class ArmorPieceBuilder {
      private final String setId;
      private final Type type;
      private final int sequenceIndex;
      private final List<ArmorAttributeSpec> attributes = new ArrayList<>();
      private final List<String> visionCapabilities = new ArrayList<>();
      private WarbornArmorSet.ArmorPieceDefinition.MaterialProvider materialProvider;
      private ArmorVisualSpec visuals;
      private ArmorBonesSpec bones;
      private WarbornArmorSet.ArmorPieceDefinition.PropertiesProvider propertiesProvider;
      private String registryName;

      private ArmorPieceBuilder(String setId, Type type, WarbornArmorSet.ArmorPieceDefinition defaults, int sequenceIndex) {
         this.setId = setId;
         this.type = type;
         this.sequenceIndex = sequenceIndex;
         if (defaults != null) {
            this.materialProvider = defaults.materialProvider;
            this.visuals = defaults.visuals;
            this.bones = defaults.bones;
            this.propertiesProvider = defaults.propertiesProvider;
            this.registryName = defaults.registryName;
            this.attributes.addAll(defaults.attributes);
            this.visionCapabilities.addAll(defaults.visionCapabilities);
         }
      }

      public WarbornArmorSet.ArmorPieceBuilder registryName(String registryName) {
         this.registryName = registryName;
         return this;
      }

      public WarbornArmorSet.ArmorPieceBuilder material(WarbornArmorSet.ArmorPieceDefinition.MaterialProvider materialProvider) {
         this.materialProvider = materialProvider;
         return this;
      }

      public WarbornArmorSet.ArmorPieceBuilder visuals(Consumer<ArmorVisualSpec.Builder> consumer) {
         ArmorVisualSpec.Builder builder = ArmorVisualSpec.builder();
         consumer.accept(builder);
         this.visuals = builder.build();
         return this;
      }

      public WarbornArmorSet.ArmorPieceBuilder bones(UnaryOperator<ArmorBonesSpec.Builder> operator) {
         ArmorBonesSpec.Builder builder = operator.apply(ArmorBonesSpec.builder());
         this.bones = builder.build();
         return this;
      }

      public WarbornArmorSet.ArmorPieceBuilder properties(UnaryOperator<Properties> operator) {
         this.propertiesProvider = type1 -> {
            Properties base = new Properties().stacksTo(1);
            return operator.apply(base);
         };
         return this;
      }

      public WarbornArmorSet.ArmorPieceBuilder attribute(ArmorAttributeSpec attribute) {
         this.attributes.add(attribute);
         return this;
      }

      public WarbornArmorSet.ArmorPieceBuilder bulletResistance(double value) {
         return this.bulletResistance(value, true);
      }

      public WarbornArmorSet.ArmorPieceBuilder bulletResistance(double value, boolean scaleWithDurability) {
         this.attributes.add(ArmorAttributeSpec.bulletResistance(value, scaleWithDurability));
         return this;
      }

      public WarbornArmorSet.ArmorPieceBuilder withNVG() {
         if (this.type == Type.HELMET) {
            this.visionCapabilities.add("nvg");
         }

         return this;
      }

      public WarbornArmorSet.ArmorPieceBuilder withThermal() {
         if (this.type == Type.HELMET) {
            this.visionCapabilities.add("thermal");
         }

         return this;
      }

      private WarbornArmorSet.ArmorPieceDefinition build() {
         if (this.materialProvider == null) {
            throw new IllegalStateException("Material is required for armor piece " + this.setId + " - " + this.type);
         }

         if (this.visuals == null) {
            throw new IllegalStateException("Visuals are required for armor piece " + this.setId + " - " + this.type);
         }

         WarbornArmorSet.ArmorPieceDefinition.PropertiesProvider properties = this.propertiesProvider != null
            ? this.propertiesProvider
            : WarbornArmorSet.ArmorPieceDefinition.PropertiesProvider.identity();
         ArmorBonesSpec boneSpec = this.bones != null ? this.bones : ArmorBonesSpec.defaults(this.type);
         String registry = this.registryName != null ? this.registryName : this.defaultName();
         return new WarbornArmorSet.ArmorPieceDefinition(
            registry, this.materialProvider, this.visuals, boneSpec, properties, this.attributes, this.visionCapabilities
         );
      }

      private String defaultName() {
         String suffix = this.type.name().toLowerCase(Locale.ROOT);
         return this.sequenceIndex <= 0 ? this.setId + "_" + suffix : this.setId + "_" + suffix + "_" + (this.sequenceIndex + 1);
      }
   }

   public static final class ArmorPieceDefinition {
      private final String registryName;
      private final WarbornArmorSet.ArmorPieceDefinition.MaterialProvider materialProvider;
      private final ArmorVisualSpec visuals;
      private final ArmorBonesSpec bones;
      private final WarbornArmorSet.ArmorPieceDefinition.PropertiesProvider propertiesProvider;
      private final List<ArmorAttributeSpec> attributes;
      private final List<String> visionCapabilities;

      ArmorPieceDefinition(
         String registryName,
         WarbornArmorSet.ArmorPieceDefinition.MaterialProvider materialProvider,
         ArmorVisualSpec visuals,
         ArmorBonesSpec bones,
         WarbornArmorSet.ArmorPieceDefinition.PropertiesProvider propertiesProvider,
         List<ArmorAttributeSpec> attributes,
         List<String> visionCapabilities
      ) {
         this.registryName = registryName;
         this.materialProvider = materialProvider;
         this.visuals = visuals;
         this.bones = bones;
         this.propertiesProvider = propertiesProvider;
         this.attributes = attributes;
         this.visionCapabilities = visionCapabilities;
      }

      static WarbornArmorSet.ArmorPieceDefinition defaults() {
         return new WarbornArmorSet.ArmorPieceDefinition(
            null, null, null, null, WarbornArmorSet.ArmorPieceDefinition.PropertiesProvider.identity(), List.of(), List.of()
         );
      }

      WarbornArmorSet.ArmorPieceDefinition withMaterial(WarbornArmorSet.ArmorPieceDefinition.MaterialProvider material) {
         return new WarbornArmorSet.ArmorPieceDefinition(
            this.registryName, material, this.visuals, this.bones, this.propertiesProvider, this.attributes, this.visionCapabilities
         );
      }

      WarbornArmorSet.ArmorPieceDefinition withVisuals(ArmorVisualSpec visuals) {
         return new WarbornArmorSet.ArmorPieceDefinition(
            this.registryName, this.materialProvider, visuals, this.bones, this.propertiesProvider, this.attributes, this.visionCapabilities
         );
      }

      WarbornArmorSet.ArmorPieceDefinition withBones(ArmorBonesSpec bones) {
         return new WarbornArmorSet.ArmorPieceDefinition(
            this.registryName, this.materialProvider, this.visuals, bones, this.propertiesProvider, this.attributes, this.visionCapabilities
         );
      }

      WarbornArmorSet.ArmorPieceDefinition withProperties(WarbornArmorSet.ArmorPieceDefinition.PropertiesProvider propertiesProvider) {
         return new WarbornArmorSet.ArmorPieceDefinition(
            this.registryName, this.materialProvider, this.visuals, this.bones, propertiesProvider, this.attributes, this.visionCapabilities
         );
      }

      WarbornArmorSet.ArmorPieceDefinition withRegistryName(String registryName) {
         return new WarbornArmorSet.ArmorPieceDefinition(
            registryName, this.materialProvider, this.visuals, this.bones, this.propertiesProvider, this.attributes, this.visionCapabilities
         );
      }

      WarbornArmorSet.ArmorPieceDefinition withAttributes(List<ArmorAttributeSpec> attributes) {
         return new WarbornArmorSet.ArmorPieceDefinition(
            this.registryName, this.materialProvider, this.visuals, this.bones, this.propertiesProvider, List.copyOf(attributes), this.visionCapabilities
         );
      }

      WarbornArmorSet.ArmorPieceDefinition withVisionCapabilities(List<String> visionCapabilities) {
         return new WarbornArmorSet.ArmorPieceDefinition(
            this.registryName, this.materialProvider, this.visuals, this.bones, this.propertiesProvider, this.attributes, List.copyOf(visionCapabilities)
         );
      }

      void validate(String setId) {
         if (this.visuals == null) {
            throw new IllegalStateException("Visuals are not set for armor piece in set " + setId);
         }
      }

      String registryName() {
         if (this.registryName == null) {
            throw new IllegalStateException("Registry name must be provided");
         } else {
            return this.registryName;
         }
      }

      WarbornArmorItem create(Type type) {
         String name = this.registryName();
         WarbornArmorItem item = new WarbornArmorItem(
            name,
            this.materialProvider.material(type),
            type,
            this.propertiesProvider.properties(type),
            this.visuals,
            this.bones != null ? this.bones : ArmorBonesSpec.defaults(type),
            this.attributes
         );
         if (type == Type.HELMET) {
            for (String capability : this.visionCapabilities) {
               item.addVisionCapability(capability);
            }
         }

         return item;
      }

      public interface MaterialProvider {
         Holder<ArmorMaterial> material(Type var1);
      }

      public interface PropertiesProvider {
         Properties properties(Type var1);

         static WarbornArmorSet.ArmorPieceDefinition.PropertiesProvider identity() {
            return type -> new Properties().stacksTo(1);
         }
      }
   }

   public static final class Builder {
      private final String id;
      private final Map<Type, List<WarbornArmorSet.ArmorPieceDefinition>> definitions = new EnumMap<>(Type.class);
      private final Map<Type, Integer> typeCounts = new EnumMap<>(Type.class);
      private WarbornArmorSet.ArmorPieceDefinition defaults;

      private Builder(String id) {
         this.id = Objects.requireNonNull(id, "id");
      }

      public WarbornArmorSet.Builder defaultMaterial(WarbornArmorSet.ArmorPieceDefinition.MaterialProvider material) {
         this.defaults = this.ensureDefaults().withMaterial(material);
         return this;
      }

      public WarbornArmorSet.Builder defaultVisuals(Consumer<ArmorVisualSpec.Builder> visuals) {
         ArmorVisualSpec.Builder builder = ArmorVisualSpec.builder();
         visuals.accept(builder);
         this.defaults = this.ensureDefaults().withVisuals(builder.build());
         return this;
      }

      public WarbornArmorSet.Builder defaultBones(UnaryOperator<ArmorBonesSpec.Builder> operator) {
         ArmorBonesSpec.Builder bonesBuilder = operator.apply(ArmorBonesSpec.builder());
         this.defaults = this.ensureDefaults().withBones(bonesBuilder.build());
         return this;
      }

      public WarbornArmorSet.Builder helmet(Consumer<WarbornArmorSet.ArmorPieceBuilder> consumer) {
         return this.piece(Type.HELMET, consumer);
      }

      public WarbornArmorSet.Builder chestplate(Consumer<WarbornArmorSet.ArmorPieceBuilder> consumer) {
         return this.piece(Type.CHESTPLATE, consumer);
      }

      public WarbornArmorSet.Builder leggings(Consumer<WarbornArmorSet.ArmorPieceBuilder> consumer) {
         return this.piece(Type.LEGGINGS, consumer);
      }

      public WarbornArmorSet.Builder boots(Consumer<WarbornArmorSet.ArmorPieceBuilder> consumer) {
         return this.piece(Type.BOOTS, consumer);
      }

      public WarbornArmorSet register(Items items) {
         int totalPieces = this.definitions.values().stream().mapToInt(List::size).sum();
         if (totalPieces == 0) {
            throw new IllegalStateException("No armor pieces configured for set " + this.id);
         }

         this.definitions.values().stream().flatMap(Collection::stream).forEach(definition -> definition.validate(this.id));
         return WarbornArmorSet.register(items, this);
      }

      private WarbornArmorSet.Builder piece(Type type, Consumer<WarbornArmorSet.ArmorPieceBuilder> consumer) {
         int sequenceIndex = this.typeCounts.compute(type, (key, count) -> count == null ? 1 : count + 1) - 1;
         WarbornArmorSet.ArmorPieceBuilder builder = new WarbornArmorSet.ArmorPieceBuilder(this.id, type, this.defaults, sequenceIndex);
         consumer.accept(builder);
         WarbornArmorSet.ArmorPieceDefinition definition = builder.build();
         this.definitions.computeIfAbsent(type, key -> new ArrayList<>()).add(definition);
         return this;
      }

      private WarbornArmorSet.ArmorPieceDefinition ensureDefaults() {
         if (this.defaults == null) {
            this.defaults = WarbornArmorSet.ArmorPieceDefinition.defaults();
         }

         return this.defaults;
      }
   }
}

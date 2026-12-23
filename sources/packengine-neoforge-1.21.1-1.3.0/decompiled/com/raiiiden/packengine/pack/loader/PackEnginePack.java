package com.raiiiden.packengine.pack.loader;

import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.Collections;
import java.util.List;

public final class PackEnginePack {
   private final String namespace;
   private final String name;
   private final String description;
   private final String version;
   private final int formatVersion;
   private final List<String> requiredMods;
   private final List<ItemDefinition> items;
   private final List<ArmorDefinition> armor;

   public PackEnginePack(
      String namespace, String name, String description, String version, int formatVersion, List<String> requiredMods, List<ItemDefinition> items
   ) {
      this(namespace, name, description, version, formatVersion, requiredMods, items, List.of());
   }

   public PackEnginePack(
      String namespace,
      String name,
      String description,
      String version,
      int formatVersion,
      List<String> requiredMods,
      List<ItemDefinition> items,
      List<ArmorDefinition> armor
   ) {
      this.namespace = namespace;
      this.name = name;
      this.description = description;
      this.version = version;
      this.formatVersion = formatVersion;
      this.requiredMods = List.copyOf(requiredMods);
      this.items = Collections.unmodifiableList(items);
      this.armor = Collections.unmodifiableList(armor);
   }

   public String getNamespace() {
      return this.namespace;
   }

   public String getName() {
      return this.name;
   }

   public String getDescription() {
      return this.description;
   }

   public String getVersion() {
      return this.version;
   }

   public int getFormatVersion() {
      return this.formatVersion;
   }

   public List<String> getRequiredMods() {
      return this.requiredMods;
   }

   public List<ItemDefinition> getItems() {
      return this.items;
   }

   public List<ArmorDefinition> getArmor() {
      return this.armor;
   }
}

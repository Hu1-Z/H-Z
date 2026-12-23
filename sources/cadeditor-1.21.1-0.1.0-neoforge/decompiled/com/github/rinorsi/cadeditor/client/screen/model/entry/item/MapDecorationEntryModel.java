package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemEditorCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.AbstractMap.SimpleEntry;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.MapDecorations.Entry;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;

public class MapDecorationEntryModel extends EntryModel {
   private final ObjectProperty<String> nameProperty = ObjectProperty.create("");
   private final ObjectProperty<String> typeProperty = ObjectProperty.create("");
   private final ObjectProperty<String> xTextProperty = ObjectProperty.create("");
   private final ObjectProperty<String> zTextProperty = ObjectProperty.create("");
   private final ObjectProperty<String> rotationTextProperty = ObjectProperty.create("");
   private String defaultName = "";
   private String defaultType = "";
   private String defaultXText = "";
   private String defaultZText = "";
   private String defaultRotationText = "";

   public MapDecorationEntryModel(ItemEditorCategoryModel category) {
      this(category, "", null);
   }

   public MapDecorationEntryModel(ItemEditorCategoryModel category, String name, Entry entry) {
      super(category);
      if (name != null) {
         this.nameProperty.setValue(name);
      }

      if (entry != null) {
         entry.type().unwrapKey().map(ResourceKey::location).map(ResourceLocation::toString).ifPresent(this.typeProperty::setValue);
         this.xTextProperty.setValue(this.formatDouble(entry.x()));
         this.zTextProperty.setValue(this.formatDouble(entry.z()));
         this.rotationTextProperty.setValue(this.formatDouble(entry.rotation()));
      }

      this.captureDefaults();
   }

   public ObjectProperty<String> nameProperty() {
      return this.nameProperty;
   }

   public ObjectProperty<String> typeProperty() {
      return this.typeProperty;
   }

   public ObjectProperty<String> xTextProperty() {
      return this.xTextProperty;
   }

   public ObjectProperty<String> zTextProperty() {
      return this.zTextProperty;
   }

   public ObjectProperty<String> rotationTextProperty() {
      return this.rotationTextProperty;
   }

   public String getName() {
      String value = this.nameProperty.getValue();
      return value == null ? "" : value.trim();
   }

   public String getTypeId() {
      String value = this.typeProperty.getValue();
      if (value != null && !value.trim().isEmpty()) {
         ResourceLocation normalized = MapDecorationEntryModel.DecorationTypeOption.normalizeId(value);
         return normalized == null ? "" : normalized.toString();
      } else {
         return "";
      }
   }

   public String getXText() {
      String value = this.xTextProperty.getValue();
      return value == null ? "" : value.trim();
   }

   public String getZText() {
      String value = this.zTextProperty.getValue();
      return value == null ? "" : value.trim();
   }

   public String getRotationText() {
      String value = this.rotationTextProperty.getValue();
      return value == null ? "" : value.trim();
   }

   public boolean isBlank() {
      return this.getName().isEmpty() && this.getTypeId().isEmpty();
   }

   public Optional<java.util.Map.Entry<String, Entry>> buildDecoration(RegistryLookup<MapDecorationType> lookup) {
      String name = this.getName();
      String type = this.getTypeId();
      if (name.isEmpty() && type.isEmpty() && this.getXText().isEmpty() && this.getZText().isEmpty() && this.getRotationText().isEmpty()) {
         this.setValid(true);
         return Optional.empty();
      } else if (name.isEmpty() || type.isEmpty()) {
         this.setValid(false);
         return Optional.empty();
      } else if (lookup == null) {
         this.setValid(false);
         return Optional.empty();
      } else {
         ResourceLocation typeId = ResourceLocation.tryParse(type);
         if (typeId == null) {
            this.setValid(false);
            return Optional.empty();
         } else {
            Optional<Reference<MapDecorationType>> holder = lookup.get(ResourceKey.create(Registries.MAP_DECORATION_TYPE, typeId));
            if (holder.isEmpty()) {
               this.setValid(false);
               return Optional.empty();
            } else {
               Double parsedX = this.parseDouble(this.getXText());
               Double parsedZ = this.parseDouble(this.getZText());
               Float parsedRotation = this.parseFloat(this.getRotationText());
               if (parsedX != null && parsedZ != null && parsedRotation != null) {
                  Entry entry = new Entry((Holder)holder.get(), parsedX, parsedZ, parsedRotation);
                  this.setValid(true);
                  return Optional.of(new SimpleEntry<>(name, entry));
               } else {
                  this.setValid(false);
                  return Optional.empty();
               }
            }
         }
      }
   }

   private Double parseDouble(String value) {
      if (value.isEmpty()) {
         return 0.0;
      }

      try {
         return Double.parseDouble(value);
      } catch (NumberFormatException ex) {
         return null;
      }
   }

   private Float parseFloat(String value) {
      if (value.isEmpty()) {
         return 0.0F;
      }

      try {
         return Float.parseFloat(value);
      } catch (NumberFormatException ex) {
         return null;
      }
   }

   private String formatDouble(double value) {
      if (Math.abs(value - Math.rint(value)) < 1.0E-6) {
         return Long.toString(Math.round(value));
      }

      String text = Double.toString(value);
      if (text.contains(".")) {
         while (text.endsWith("0")) {
            text = text.substring(0, text.length() - 1);
         }

         if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
         }
      }

      return text;
   }

   private void captureDefaults() {
      this.defaultName = this.getName();
      this.defaultType = this.getTypeId();
      this.defaultXText = this.getXText();
      this.defaultZText = this.getZText();
      this.defaultRotationText = this.getRotationText();
   }

   @Override
   public void reset() {
      this.nameProperty.setValue(this.defaultName);
      this.typeProperty.setValue(this.defaultType);
      this.xTextProperty.setValue(this.defaultXText);
      this.zTextProperty.setValue(this.defaultZText);
      this.rotationTextProperty.setValue(this.defaultRotationText);
      this.setValid(true);
   }

   @Override
   public void apply() {
      this.captureDefaults();
      this.setValid(true);
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.MAP_DECORATION;
   }

   public record DecorationTypeOption(ResourceLocation id, Component displayName) {
      private static final List<MapDecorationEntryModel.DecorationTypeOption> DEFAULT_OPTIONS = List.of(
         of("minecraft:player"),
         of("minecraft:player_off_map"),
         of("minecraft:player_off_limits"),
         of("minecraft:player_dead"),
         of("minecraft:frame"),
         of("minecraft:red_marker"),
         of("minecraft:blue_marker"),
         of("minecraft:target_point"),
         of("minecraft:mansion"),
         of("minecraft:monument"),
         of("minecraft:banner_white"),
         of("minecraft:banner_orange"),
         of("minecraft:banner_magenta"),
         of("minecraft:banner_light_blue"),
         of("minecraft:banner_yellow"),
         of("minecraft:banner_lime"),
         of("minecraft:banner_pink"),
         of("minecraft:banner_gray"),
         of("minecraft:banner_light_gray"),
         of("minecraft:banner_cyan"),
         of("minecraft:banner_purple"),
         of("minecraft:banner_blue"),
         of("minecraft:banner_brown"),
         of("minecraft:banner_green"),
         of("minecraft:banner_red"),
         of("minecraft:banner_black"),
         of("minecraft:trial_chambers"),
         of("minecraft:pale_oak"),
         of("minecraft:wind_charge")
      );

      public String getResourceId() {
         return this.id.toString();
      }

      public Component getDisplayName() {
         return this.displayName;
      }

      public static List<MapDecorationEntryModel.DecorationTypeOption> collect(RegistryLookup<MapDecorationType> lookup) {
         if (lookup == null) {
            return DEFAULT_OPTIONS;
         }

         List<MapDecorationEntryModel.DecorationTypeOption> options = lookup.listElements()
            .map(holder -> of(holder.key().location()))
            .sorted(Comparator.comparing(MapDecorationEntryModel.DecorationTypeOption::getResourceId))
            .toList();
         return options.isEmpty() ? DEFAULT_OPTIONS : options;
      }

      public static List<MapDecorationEntryModel.DecorationTypeOption> defaults() {
         return DEFAULT_OPTIONS;
      }

      public static MapDecorationEntryModel.DecorationTypeOption find(Collection<MapDecorationEntryModel.DecorationTypeOption> options, String resourceId) {
         if (options != null && !options.isEmpty() && resourceId != null && !resourceId.isBlank()) {
            ResourceLocation normalized = normalize(resourceId);
            if (normalized == null) {
               return null;
            }

            String idString = normalized.toString();

            for (MapDecorationEntryModel.DecorationTypeOption option : options) {
               if (option.getResourceId().equals(idString)) {
                  return option;
               }
            }

            return null;
         } else {
            return null;
         }
      }

      public static ResourceLocation normalizeId(String resourceId) {
         return normalize(resourceId);
      }

      private static ResourceLocation normalize(String resourceId) {
         String value = resourceId.trim();
         if (!value.contains(":")) {
            value = "minecraft:" + value;
         }

         return ResourceLocation.tryParse(value);
      }

      private static MapDecorationEntryModel.DecorationTypeOption of(String id) {
         ResourceLocation parsed = normalize(id);
         if (parsed == null) {
            throw new IllegalArgumentException("Invalid map decoration id: " + id);
         } else {
            return new MapDecorationEntryModel.DecorationTypeOption(parsed, toDisplayName(parsed));
         }
      }

      private static MapDecorationEntryModel.DecorationTypeOption of(ResourceLocation id) {
         return new MapDecorationEntryModel.DecorationTypeOption(id, toDisplayName(id));
      }

      private static Component toDisplayName(ResourceLocation id) {
         String display = id.getPath();
         if (display == null || display.isBlank()) {
            display = id.toString();
         }

         display = display.replace(':', ' ').replace('_', ' ');
         String[] parts = display.split("\\s+");
         StringBuilder builder = new StringBuilder();

         for (String part : parts) {
            if (!part.isEmpty()) {
               if (builder.length() > 0) {
                  builder.append(' ');
               }

               builder.append(Character.toUpperCase(part.charAt(0)));
               if (part.length() > 1) {
                  builder.append(part.substring(1));
               }
            }
         }

         return Component.literal(builder.toString());
      }
   }
}

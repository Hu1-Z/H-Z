package net.mehvahdjukaar.moonlight.core.client.config.schema;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Function;
import net.mehvahdjukaar.codecui.Schema;
import net.mehvahdjukaar.codecui.Schema.AnyOf;
import net.mehvahdjukaar.codecui.Schema.Enum;
import net.mehvahdjukaar.codecui.Schema.ListOf;
import net.mehvahdjukaar.codecui.Schema.OneOf;
import net.mehvahdjukaar.codecui.Schema.Record;
import net.mehvahdjukaar.codecui.Schema.ResourceId;
import net.mehvahdjukaar.codecui.Schema.Str;
import net.mehvahdjukaar.codecui.Schema.TagId;
import net.mehvahdjukaar.codecui.Schema.AnyOf.Option;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigEditSession;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigCategory;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigOption;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

abstract class SchemaCategory extends ConfigCategory implements SchemaForm.FormPart {
   SchemaCategory(Component title) {
      super(title);
   }

   boolean rebuildRowsIfSchemaChanged(ConfigEditSession session) {
      return false;
   }

   abstract static class Entries<E> extends SchemaCategory {
      Entries(Component title) {
         super(title);
      }

      abstract List<E> editedEntries(ConfigEditSession var1);

      abstract void rebuildRows(List<E> var1);

      abstract E newEntry();

      boolean canAdd() {
         return true;
      }

      boolean canRemove() {
         return true;
      }

      void addEntry(ConfigEditSession session) {
         List<E> entries = this.editedEntries(session);
         entries.add(this.newEntry());
         this.rebuildRows(entries);
      }

      void removeEntry(ConfigEditSession session, int index) {
         List<E> entries = this.editedEntries(session);
         if (index < entries.size()) {
            entries.remove(index);
            this.rebuildRows(entries);
         }
      }
   }

   static final class ListEntries extends SchemaCategory.Entries<JsonElement> {
      private final SchemaCategory.ListEntries.EntryField entryField;
      private final JsonElement newEntryTemplate;
      private final int min;
      private final int max;
      private final List<SchemaForm.FormPart> entryValues = new ArrayList<>();

      ListEntries(Component title, SchemaCategory.ListEntries.EntryField entryField, JsonElement newEntryTemplate, int min, int max, List<JsonElement> initial) {
         super(title);
         this.entryField = entryField;
         this.newEntryTemplate = newEntryTemplate;
         this.min = min;
         this.max = max;
         this.rebuildRows(initial);
      }

      static SchemaCategory.ListEntries of(Component title, ListOf<?> schema, @Nullable JsonElement initial, @Nullable JsonElement fallback) {
         JsonElement template = fallback instanceof JsonArray a && !a.isEmpty() ? a.get(0) : SchemaForm.emptyFor(schema.element());
         return new SchemaCategory.ListEntries(
            title,
            (t, json) -> SchemaForm.field(t, schema.element(), json, template),
            template,
            schema.min(),
            schema.max(),
            initial instanceof JsonArray a ? a.asList() : List.of()
         );
      }

      @Override
      public JsonElement toJson(ConfigEditSession session) {
         JsonArray array = new JsonArray();

         for (SchemaForm.FormPart v : this.entryValues) {
            array.add(v.toJson(session));
         }

         return array;
      }

      @Override
      List<JsonElement> editedEntries(ConfigEditSession session) {
         List<JsonElement> entries = new ArrayList<>(this.entryValues.size());

         for (SchemaForm.FormPart v : this.entryValues) {
            entries.add(v.toJson(session));
         }

         return entries;
      }

      @Override
      void rebuildRows(List<JsonElement> entries) {
         this.clear();
         this.entryValues.clear();

         for (int i = 0; i < entries.size(); i++) {
            Component entryTitle = Component.translatable("gui.moonlight.config.list_entry", new Object[]{i + 1});
            this.entryValues.add(SchemaForm.addTo(this, this.entryField.make(entryTitle, entries.get(i))));
         }
      }

      JsonElement newEntry() {
         return this.newEntryTemplate.deepCopy();
      }

      @Override
      boolean canAdd() {
         return this.entryValues.size() < this.max;
      }

      @Override
      boolean canRemove() {
         return this.entryValues.size() > this.min;
      }

      @FunctionalInterface
      interface EntryField {
         SchemaForm.FormField make(Component var1, JsonElement var2);
      }
   }

   static final class MapEntries extends SchemaCategory.Entries<Entry<String, JsonElement>> {
      private static final Component KEY_TITLE = SchemaForm.readable("key");
      private static final Component EDIT_TITLE = Component.translatable("gui.moonlight.config.edit");
      private final Schema<?> keyFieldSchema;
      private final Function<String, Schema<?>> valueSchemaForKey;
      private final boolean valueSchemaDependsOnKey;
      @Nullable
      private final JsonElement newValueTemplate;
      private final List<SchemaCategory.MapEntries.KeyedRow> rows = new ArrayList<>();

      MapEntries(
         Component title,
         Schema<?> keySchema,
         Function<String, Schema<?>> valueSchemaForKey,
         boolean valueSchemaDependsOnKey,
         @Nullable JsonElement initial,
         @Nullable JsonElement fallback
      ) {
         super(title);
         this.keyFieldSchema = (Schema<?>)(isTextLike(keySchema) ? keySchema : Schema.str());
         this.valueSchemaForKey = valueSchemaForKey;
         this.valueSchemaDependsOnKey = valueSchemaDependsOnKey;
         if (valueSchemaDependsOnKey) {
            this.newValueTemplate = null;
         } else {
            this.newValueTemplate = fallback instanceof JsonObject o && !o.isEmpty()
               ? (JsonElement)((Entry)o.entrySet().iterator().next()).getValue()
               : SchemaForm.emptyFor(valueSchemaForKey.apply(""));
         }

         this.rebuildRows(initial instanceof JsonObject o ? List.copyOf(o.entrySet()) : List.of());
      }

      @Override
      public JsonElement toJson(ConfigEditSession session) {
         JsonObject object = new JsonObject();

         for (Entry<String, JsonElement> entry : this.editedEntries(session)) {
            object.add(entry.getKey(), entry.getValue());
         }

         return object;
      }

      ConfigOption<?> keyOption(int index) {
         return this.rows.get(index).keyOption;
      }

      boolean isDuplicateKey(ConfigEditSession session, int index) {
         if (index >= this.rows.size()) {
            return false;
         }

         String key = this.rows.get(index).typedKey(session);

         for (int i = 0; i < this.rows.size(); i++) {
            if (i != index && this.rows.get(i).typedKey(session).equals(key)) {
               return true;
            }
         }

         return false;
      }

      @Override
      List<Entry<String, JsonElement>> editedEntries(ConfigEditSession session) {
         List<Entry<String, JsonElement>> entries = new ArrayList<>(this.rows.size());

         for (SchemaCategory.MapEntries.KeyedRow row : this.rows) {
            entries.add(Map.entry(row.typedKey(session), row.value.toJson(session)));
         }

         return entries;
      }

      @Override
      void rebuildRows(List<Entry<String, JsonElement>> entries) {
         this.clear();
         this.rows.clear();

         for (Entry<String, JsonElement> entry : entries) {
            SchemaForm.FormField key = SchemaForm.field(KEY_TITLE, this.keyFieldSchema, new JsonPrimitive(entry.getKey()), null);
            Schema<?> valueSchema = this.valueSchemaForKey.apply(entry.getKey());
            Component valueTitle = (Component)(SchemaForm.opensPage(valueSchema, entry.getValue()) ? EDIT_TITLE : Component.empty());
            SchemaForm.FormPart value = SchemaForm.addField(this, valueTitle, valueSchema, entry.getValue(), this.newValueTemplate);
            this.rows.add(new SchemaCategory.MapEntries.KeyedRow((ConfigOption<?>)key.node(), key.part(), valueSchema, value));
         }
      }

      Entry<String, JsonElement> newEntry() {
         return Map.entry("", (JsonElement)(this.newValueTemplate != null ? this.newValueTemplate.deepCopy() : JsonNull.INSTANCE));
      }

      @Override
      boolean rebuildRowsIfSchemaChanged(ConfigEditSession session) {
         if (!this.valueSchemaDependsOnKey) {
            return false;
         }

         for (SchemaCategory.MapEntries.KeyedRow row : this.rows) {
            Schema<?> schemaForTypedKey = this.valueSchemaForKey.apply(row.typedKey(session));
            if (!Objects.equals(schemaForTypedKey, row.valueSchema)) {
               this.rebuildRows(this.editedEntries(session));
               return true;
            }
         }

         return false;
      }

      private static boolean isTextLike(Schema<?> schema) {
         return schema instanceof Str || schema instanceof ResourceId || schema instanceof TagId || schema instanceof Enum;
      }

      private record KeyedRow(ConfigOption<?> keyOption, SchemaForm.FormPart key, Schema<?> valueSchema, SchemaForm.FormPart value) {
         String typedKey(ConfigEditSession session) {
            return this.key.toJson(session).getAsString();
         }
      }
   }

   static final class Variant extends SchemaCategory {
      private static final Component TYPE_TITLE = Component.translatable("gui.moonlight.config.schema_type");
      private static final int NO_FIT = 0;
      private static final int SAME_JSON_KIND = 1;
      private static final int EXACT_FIT = 2;
      private final List<String> labels;
      private final Function<String, Schema<?>> schemaForLabel;
      @Nullable
      private final String typeField;
      @Nullable
      private final String valueField;
      private ConfigOption.DropdownOption selector;
      private String selected;
      private SchemaForm.FormPart body;
      @Nullable
      private String bodyKey;

      private Variant(Component title, List<String> labels, Function<String, Schema<?>> schemaForLabel, @Nullable String typeField, @Nullable String valueField) {
         super(title);
         this.labels = labels;
         this.schemaForLabel = schemaForLabel;
         this.typeField = typeField;
         this.valueField = valueField;
      }

      static SchemaCategory.Variant oneOf(Component title, OneOf<?> oneOf, @Nullable JsonElement initial) {
         List<String> labels = new ArrayList<>(oneOf.variants().keySet());
         String typeInJson = initial instanceof JsonObject o ? SchemaForm.asString(o.get(oneOf.typeField()), "") : "";
         String type = matchingVariant(typeInJson, labels);
         if (!labels.contains(type)) {
            if (type.isEmpty() && !labels.isEmpty()) {
               type = labels.getFirst();
            } else {
               labels.addFirst(type);
            }
         }

         Map<String, ? extends Schema<?>> variants = oneOf.variants();
         SchemaCategory.Variant page = new SchemaCategory.Variant(title, labels, variants::get, oneOf.typeField(), oneOf.valueField());
         page.selectVariant(type, initial);
         return page;
      }

      static SchemaCategory.Variant anyOf(Component title, AnyOf<?> anyOf, @Nullable JsonElement initial) {
         Map<String, Schema<?>> schemaByLabel = new LinkedHashMap<>();

         for (Option o : anyOf.options()) {
            schemaByLabel.putIfAbsent(o.label() != null ? o.label() : Schema.kindName(o.schema()), o.schema());
         }

         List<String> labels = new ArrayList<>(schemaByLabel.keySet());
         String bestLabel = labels.getFirst();
         int bestFit = 0;

         for (Entry<String, Schema<?>> e : schemaByLabel.entrySet()) {
            int fit = howWellItFits(e.getValue(), initial);
            if (fit > bestFit) {
               bestFit = fit;
               bestLabel = e.getKey();
            }

            if (fit == 2) {
               break;
            }
         }

         SchemaCategory.Variant page = new SchemaCategory.Variant(title, labels, schemaByLabel::get, null, null);
         page.selectVariant(bestLabel, initial);
         return page;
      }

      @Override
      public JsonElement toJson(ConfigEditSession session) {
         JsonElement bodyJson = this.body.toJson(session);
         if (this.typeField == null) {
            return bodyJson;
         }

         JsonObject object = new JsonObject();
         object.addProperty(this.typeField, this.selected);
         if (this.bodyKey != null) {
            boolean isEmptyOptionalBody = this.valueField != null && bodyJson instanceof JsonObject o && o.isEmpty();
            if (!isEmptyOptionalBody) {
               object.add(this.bodyKey, bodyJson);
            }
         } else if (bodyJson instanceof JsonObject bodyFields) {
            for (Entry<String, JsonElement> e : bodyFields.entrySet()) {
               if (!e.getKey().equals(this.typeField)) {
                  object.add(e.getKey(), e.getValue());
               }
            }
         }

         return object;
      }

      private void selectVariant(String label, @Nullable JsonElement initial) {
         this.clear();
         this.selected = label;
         this.selector = SchemaForm.dropdownOption(TYPE_TITLE, label, this.labels, null);
         this.add(this.selector);
         Schema<?> schema = this.schemaForLabel.apply(label);
         boolean nested = this.typeField != null && schema != null && (this.valueField != null || !(schema instanceof Record));
         this.bodyKey = null;
         if (nested) {
            this.bodyKey = this.valueField != null ? this.valueField : "value";
         }

         if (schema == null) {
            this.body = SchemaForm.addTo(
               this, SchemaForm.rawJsonField(SchemaForm.readable("value"), (JsonElement)(initial != null ? initial : JsonNull.INSTANCE))
            );
         } else if (this.bodyKey != null) {
            JsonElement nestedInitial = initial instanceof JsonObject o ? o.get(this.bodyKey) : null;
            this.body = SchemaForm.addField(this, SchemaForm.readable(this.bodyKey), schema, nestedInitial, null);
         } else if (schema instanceof Record<?> rec) {
            this.body = SchemaForm.addRecordFields(this, rec, initial, null);
         } else {
            this.body = SchemaForm.addField(this, SchemaForm.readable("value"), schema, initial, null);
         }
      }

      @Override
      boolean rebuildRowsIfSchemaChanged(ConfigEditSession session) {
         String picked = session.valueOrPendingValue(this.selector);
         if (picked.equals(this.selected)) {
            return false;
         }

         this.selectVariant(picked, this.toJson(session));
         return true;
      }

      private static String matchingVariant(String type, List<String> variants) {
         if (variants.contains(type)) {
            return type;
         }

         ResourceLocation typeId = ResourceLocation.tryParse(type);
         if (typeId == null) {
            return type;
         }

         for (String variant : variants) {
            if (typeId.equals(ResourceLocation.tryParse(variant))) {
               return variant;
            }
         }

         return type;
      }

      private static int howWellItFits(Schema<?> option, @Nullable JsonElement json) {
         if (!SchemaForm.hasValue(json)) {
            return 0;
         }

         JsonElement roundTripped;
         try {
            roundTripped = SchemaForm.field(Component.empty(), option, json, null).part().initialJson();
         } catch (Exception e) {
            return 0;
         }

         if (json.equals(roundTripped)) {
            return 2;
         } else {
            return roundTripped != null && roundTripped.getClass() == json.getClass() ? 1 : 0;
         }
      }
   }
}

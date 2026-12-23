package net.mehvahdjukaar.moonlight.core.client.config.schema;

import com.google.common.primitives.Longs;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.mehvahdjukaar.codecui.Schema;
import net.mehvahdjukaar.codecui.SchemaCodecs;
import net.mehvahdjukaar.codecui.Schema.AnyOf;
import net.mehvahdjukaar.codecui.Schema.Bool;
import net.mehvahdjukaar.codecui.Schema.Color;
import net.mehvahdjukaar.codecui.Schema.DispatchedMapOf;
import net.mehvahdjukaar.codecui.Schema.DoubleRange;
import net.mehvahdjukaar.codecui.Schema.Enum;
import net.mehvahdjukaar.codecui.Schema.Field;
import net.mehvahdjukaar.codecui.Schema.FloatRange;
import net.mehvahdjukaar.codecui.Schema.IntRange;
import net.mehvahdjukaar.codecui.Schema.ListOf;
import net.mehvahdjukaar.codecui.Schema.LongRange;
import net.mehvahdjukaar.codecui.Schema.MapOf;
import net.mehvahdjukaar.codecui.Schema.OneOf;
import net.mehvahdjukaar.codecui.Schema.PairOf;
import net.mehvahdjukaar.codecui.Schema.Record;
import net.mehvahdjukaar.codecui.Schema.Ref;
import net.mehvahdjukaar.codecui.Schema.ResourceId;
import net.mehvahdjukaar.codecui.Schema.Str;
import net.mehvahdjukaar.codecui.Schema.TagId;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigEditSession;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigCategory;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigNode;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigOption;
import net.mehvahdjukaar.moonlight.api.util.TextHelper;
import net.mehvahdjukaar.moonlight.api.util.math.ColorUtils;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigScreenIcons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

record SchemaForm(ConfigCategory rootPage, SchemaForm.FormPart editedValue) {
   private static final ConfigEditSession NO_EDITS = ConfigEditSession.scratch(null);
   private static final Map<ResourceKey<? extends Registry<?>>, List<String>> SORTED_BUILTIN_REGISTRY_IDS = new HashMap<>();

   static SchemaForm build(Component title, Schema<?> schema, JsonElement current, @Nullable JsonElement defaults) {
      SchemaForm.FormField root = field(title, schema, current, defaults);
      if (root.node() instanceof ConfigCategory page) {
         return new SchemaForm(page, root.part());
      } else {
         ConfigCategory holder = new ConfigCategory(title);
         holder.add(root.node());
         return new SchemaForm(holder, root.part());
      }
   }

   static SchemaForm.FormPart addField(ConfigCategory parent, Component title, Schema<?> schema, @Nullable JsonElement current, @Nullable JsonElement fallback) {
      return addTo(parent, field(title, schema, current, fallback));
   }

   static SchemaForm.FormPart addTo(ConfigCategory parent, SchemaForm.FormField field) {
      parent.add(field.node());
      return field.part();
   }

   static SchemaForm.FormField field(Component title, Schema<?> schema, @Nullable JsonElement current, @Nullable JsonElement fallback) {
      JsonElement initial = hasValue(current) ? current : fallback;

      return switch (schema) {
         case Bool ignored -> {
            boolean v = isPrimitive(initial) && initial.getAsBoolean();
            yield option(new ConfigOption.BooleanOption(title, null, new InMemoryConfigValue<>(v), v), JsonPrimitive::new);
         }
         case IntRange r -> {
            int v = Math.clamp(asNumber(initial).intValue(), r.min(), r.max());
            yield option(new ConfigOption.IntOption(title, null, new InMemoryConfigValue<>(v), v, r.min(), r.max()), JsonPrimitive::new);
         }
         case FloatRange r -> {
            float v = Math.clamp(asNumber(initial).floatValue(), r.min(), r.max());
            yield option(new ConfigOption.FloatOption(title, null, new InMemoryConfigValue<>(v), v, r.min(), r.max()), JsonPrimitive::new);
         }
         case DoubleRange r -> {
            double v = Math.clamp(asNumber(initial).doubleValue(), r.min(), r.max());
            yield option(new ConfigOption.DoubleOption(title, null, new InMemoryConfigValue<>(v), v, r.min(), r.max()), JsonPrimitive::new);
         }
         case LongRange r -> {
            long v = Math.clamp(asNumber(initial).longValue(), r.min(), r.max());
            Predicate<String> isLongInRange = s -> {
               Long typed = Longs.tryParse(s.trim());
               return typed != null && typed >= r.min() && typed <= r.max();
            };
            yield option(textOption(title, Long.toString(v), isLongInRange), s -> {
               Long typed = Longs.tryParse(s.trim());
               return new JsonPrimitive(typed != null ? typed : v);
            });
         }
         case Color c -> {
            int argb = asColor(initial, -1);
            yield option(
               new ConfigOption.ColorOption(title, null, new InMemoryConfigValue<>(argb), argb, c.hasAlpha()),
               color -> c.hexString() ? new JsonPrimitive(ColorUtils.toHexString(color, c.hasAlpha())) : new JsonPrimitive(color)
            );
         }
         case Str str -> {
            Predicate<String> fitsSchema = s -> s.length() >= str.minLen()
               && s.length() <= str.maxLen()
               && (str.pattern() == null || str.pattern().matcher(s).matches());
            yield option(textOption(title, asString(initial, ""), fitsSchema), JsonPrimitive::new);
         }
         case Enum<?> en -> {
            List<String> labels = labelsOf(en);
            String first = labels.isEmpty() ? "" : labels.getFirst();
            String picked = asString(initial, first);
            yield option(dropdownOption(title, labels.contains(picked) ? picked : first, labels, null), JsonPrimitive::new);
         }
         case ResourceId id -> idField(
            title,
            registryIds(id.registry()),
            asString(initial, ""),
            s -> ResourceLocation.tryParse(s) != null,
            UnaryOperator.identity(),
            itemIconsFor(id.registry())
         );
         case TagId tag -> {
            List<String> knownTags = SchemaCodecs.availableTagIds(tag.registry()).stream().map(t -> withCodecTagPrefix(t.toString(), tag.hashed())).toList();
            yield idField(
               title,
               knownTags,
               asString(initial, ""),
               s -> ResourceLocation.tryParse(TextHelper.stripHash(s)) != null,
               s -> withCodecTagPrefix(s, tag.hashed()),
               null
            );
         }
         case Record<?> rec -> {
            ConfigCategory page = new ConfigCategory(title);
            yield new SchemaForm.FormField(page, addRecordFields(page, rec, current, fallback));
         }
         case PairOf<?, ?> pair -> {
            ConfigCategory page = new ConfigCategory(title);
            yield new SchemaForm.FormField(page, addPairFields(page, pair, initial));
         }
         case ListOf<?> list -> new SchemaForm.FormField(SchemaCategory.ListEntries.of(title, list, initial, fallback));
         case MapOf<?, ?> map -> new SchemaForm.FormField(new SchemaCategory.MapEntries(title, map.key(), key -> map.value(), false, initial, fallback));
         case DispatchedMapOf<?, ?> map -> new SchemaForm.FormField(new SchemaCategory.MapEntries(title, map.key(), map.valueForKey(), true, initial, fallback));
         case OneOf<?> oneOf -> new SchemaForm.FormField(SchemaCategory.Variant.oneOf(title, oneOf, initial));
         case AnyOf<?> anyOf -> new SchemaForm.FormField(SchemaCategory.Variant.anyOf(title, anyOf, initial));
         case Ref<?> ref when ref.target() != null && hasValue(initial) -> field(title, ref.target(), current, fallback);
         default -> rawJsonField(title, initial != null ? initial : emptyFor(schema));
      };
   }

   static SchemaCategory.ListEntries listOptionEntries(ConfigOption.ListOption option, List<String> current) {
      List<JsonElement> initial = current.stream().<JsonElement>map(JsonPrimitive::new).toList();
      if (option instanceof ConfigOption.ColorListOption colors) {
         Color hex = new Color(colors.hasAlpha, true);
         return new SchemaCategory.ListEntries(
            option.title(),
            (t, json) -> field(t, hex, json, null),
            new JsonPrimitive(ColorUtils.toHexString(-1, colors.hasAlpha)),
            0,
            Integer.MAX_VALUE,
            initial
         );
      } else {
         List<String> options = option.options == null ? null : option.options.get();
         SchemaCategory.ListEntries.EntryField entry = options == null
            ? (t, json) -> option(textOption(t, asString(json, ""), option::isValidEntry), JsonPrimitive::new)
            : (t, json) -> idField(t, options, asString(json, ""), option::isValidEntry, UnaryOperator.identity(), option.icon);
         String template = options != null && !options.isEmpty() ? options.getFirst() : "";
         return new SchemaCategory.ListEntries(option.title(), entry, new JsonPrimitive(template), 0, Integer.MAX_VALUE, initial);
      }
   }

   static boolean opensPage(Schema<?> schema, @Nullable JsonElement initial) {
      return schema instanceof Ref<?> ref
         ? ref.target() != null && hasValue(initial) && opensPage(ref.target(), initial)
         : schema instanceof Record
            || schema instanceof PairOf
            || schema instanceof ListOf
            || schema instanceof MapOf
            || schema instanceof DispatchedMapOf
            || schema instanceof OneOf
            || schema instanceof AnyOf;
   }

   private static <T> SchemaForm.FormField option(ConfigOption<T> option, Function<T, JsonElement> toJson) {
      return new SchemaForm.FormField(option, session -> toJson.apply(session.valueOrPendingValue(option)));
   }

   private static ConfigOption.StringOption textOption(Component title, String initial, Predicate<String> isValid) {
      return new ConfigOption.StringOption(title, null, new InMemoryConfigValue<>(initial), initial, o -> o instanceof String s && isValid.test(s));
   }

   static ConfigOption.DropdownOption dropdownOption(Component title, String initial, List<String> options, @Nullable Function<String, ItemStack> icon) {
      return new ConfigOption.DropdownOption(title, null, new InMemoryConfigValue<>(initial), initial, () -> options, icon);
   }

   static SchemaForm.FormPart addRecordFields(ConfigCategory page, Record<?> rec, @Nullable JsonElement current, @Nullable JsonElement fallback) {
      JsonObject currentObject = current instanceof JsonObject o ? o : null;
      JsonObject fallbackObject = fallback instanceof JsonObject o ? o : null;
      List<SchemaForm.RecordField> fields = new ArrayList<>(rec.fields().size());

      for (Field<?, ?> f : rec.fields()) {
         JsonElement fieldCurrent = (JsonElement)(f.inline() ? currentObject : (currentObject != null ? currentObject.get(f.name()) : null));
         JsonElement fieldFallback = (JsonElement)(f.inline() ? fallbackObject : (fallbackObject != null ? fallbackObject.get(f.name()) : null));
         JsonElement declaredDefault = primitiveToJson(f.defaultValue());
         if (fieldFallback == null) {
            fieldFallback = declaredDefault;
         }

         SchemaForm.FormPart value = addField(page, readable(f.name()), f.schema(), fieldCurrent, fieldFallback);
         boolean wasAbsent = f.optional() && fieldCurrent == null;
         fields.add(new SchemaForm.RecordField(f, value, wasAbsent ? value.initialJson() : null, declaredDefault));
      }

      return session -> {
         JsonObject jo = new JsonObject();

         for (SchemaForm.RecordField field : fields) {
            JsonElement json = field.value.toJson(session);
            if (!field.isLeftOut(json)) {
               if (field.schema.inline() && json instanceof JsonObject inlined) {
                  jo.asMap().putAll(inlined.asMap());
               } else {
                  jo.add(field.schema.name(), json);
               }
            }
         }

         return jo;
      };
   }

   private static SchemaForm.FormPart addPairFields(ConfigCategory page, PairOf<?, ?> pair, @Nullable JsonElement initial) {
      SchemaForm.FormPart first = addPairHalf(page, "first", pair.first(), initial);
      SchemaForm.FormPart second = addPairHalf(page, "second", pair.second(), initial);
      return session -> {
         JsonElement firstJson = first.toJson(session);
         JsonElement secondJson = second.toJson(session);
         if (firstJson instanceof JsonObject a && secondJson instanceof JsonObject b) {
            JsonObject merged = new JsonObject();
            merged.asMap().putAll(a.asMap());
            merged.asMap().putAll(b.asMap());
            return merged;
         } else {
            return secondJson.isJsonNull() ? firstJson : secondJson;
         }
      };
   }

   private static SchemaForm.FormPart addPairHalf(ConfigCategory page, String name, Schema<?> half, @Nullable JsonElement initial) {
      return half instanceof Record<?> rec ? addRecordFields(page, rec, initial, null) : addField(page, readable(name), half, initial, null);
   }

   private static SchemaForm.FormField idField(
      Component title,
      List<String> knownIds,
      String current,
      Predicate<String> isValidId,
      UnaryOperator<String> toCodecForm,
      @Nullable Function<String, ItemStack> icon
   ) {
      if (knownIds.isEmpty()) {
         return option(textOption(title, current, isValidId), s -> new JsonPrimitive(toCodecForm.apply(s)));
      }

      List<String> idsKeepingCurrent = knownIds.contains(current) ? knownIds : Stream.concat(Stream.of(current), knownIds.stream()).toList();
      return option(dropdownOption(title, current, idsKeepingCurrent, icon), s -> new JsonPrimitive(toCodecForm.apply(s)));
   }

   @Nullable
   private static Function<String, ItemStack> itemIconsFor(@Nullable ResourceKey<? extends Registry<?>> registry) {
      return !Registries.ITEM.equals(registry) && !Registries.BLOCK.equals(registry) ? null : id -> ConfigScreenIcons.resolve(ResourceLocation.tryParse(id));
   }

   private static List<String> registryIds(@Nullable ResourceKey<? extends Registry<?>> key) {
      if (key == null) {
         return List.of();
      }

      List<String> cached = SORTED_BUILTIN_REGISTRY_IDS.get(key);
      if (cached != null) {
         return cached;
      }

      Registry<?> builtIn = (Registry<?>)BuiltInRegistries.REGISTRY.get(key.location());
      Registry<?> registry = builtIn != null ? builtIn : dynamicRegistry(key);
      if (registry == null) {
         return List.of();
      }

      List<String> ids = registry.keySet().stream().<String>map(ResourceLocation::toString).sorted().toList();
      if (builtIn != null) {
         SORTED_BUILTIN_REGISTRY_IDS.put(key, ids);
      }

      return ids;
   }

   @Nullable
   private static Registry<?> dynamicRegistry(ResourceKey<? extends Registry<?>> key) {
      ClientLevel level = Minecraft.getInstance().level;
      return level == null ? null : (Registry)level.registryAccess().registry(key).orElse(null);
   }

   private static <A> List<String> labelsOf(Enum<A> en) {
      return en.options().stream().<String>map(en.label()).toList();
   }

   static SchemaForm.FormField rawJsonField(Component title, JsonElement initial) {
      return option(new ConfigOption.JsonOption(title, null, () -> initial), text -> {
         try {
            return JsonParser.parseString(text);
         } catch (Exception invalidJson) {
            return initial;
         }
      });
   }

   static Component readable(String name) {
      return Component.literal(TextHelper.getReadableName(name));
   }

   static boolean hasValue(@Nullable JsonElement json) {
      return json != null && !json.isJsonNull();
   }

   static boolean isPrimitive(@Nullable JsonElement json) {
      return json != null && json.isJsonPrimitive();
   }

   private static Number asNumber(@Nullable JsonElement json) {
      return json != null && GsonHelper.isNumberValue(json) ? json.getAsNumber() : 0;
   }

   static String asString(@Nullable JsonElement json, String fallback) {
      return isPrimitive(json) ? json.getAsString() : fallback;
   }

   private static int asColor(@Nullable JsonElement json, int fallback) {
      if (!isPrimitive(json)) {
         return fallback;
      }

      JsonPrimitive p = json.getAsJsonPrimitive();
      if (p.isNumber()) {
         return p.getAsInt();
      }

      try {
         return ColorUtils.parseHex(p.getAsString().trim());
      } catch (Exception notHex) {
         return fallback;
      }
   }

   private static String withCodecTagPrefix(String tagId, boolean hashed) {
      return hashed ? "#" + TextHelper.stripHash(tagId) : TextHelper.stripHash(tagId);
   }

   @Nullable
   private static JsonElement primitiveToJson(@Nullable Object value) {
      if (value instanceof Boolean b) {
         return new JsonPrimitive(b);
      } else if (value instanceof Number n) {
         return new JsonPrimitive(n);
      } else {
         return value instanceof String str ? new JsonPrimitive(str) : null;
      }
   }

   static JsonElement emptyFor(Schema<?> schema) {
      return (JsonElement)(switch (schema) {
         case ListOf<?> ignored -> new JsonArray();
         case MapOf<?, ?> ignored -> new JsonObject();
         case DispatchedMapOf<?, ?> ignored -> new JsonObject();
         case OneOf<?> ignored -> new JsonObject();
         case Record<?> ignored -> new JsonObject();
         default -> JsonNull.INSTANCE;
      });
   }

   record FormField(ConfigNode node, SchemaForm.FormPart part) {
      FormField(SchemaCategory page) {
         this(page, page);
      }
   }

   @FunctionalInterface
   interface FormPart {
      JsonElement toJson(ConfigEditSession var1);

      default JsonElement initialJson() {
         return this.toJson(SchemaForm.NO_EDITS);
      }
   }

   private record RecordField(
      Field<?, ?> schema, SchemaForm.FormPart value, @Nullable JsonElement jsonWhenAbsentAndUntouched, @Nullable JsonElement declaredDefault
   ) {
      private boolean isLeftOut(@Nullable JsonElement json) {
         if (json == null) {
            return true;
         } else {
            return !this.schema.optional() ? false : json.isJsonNull() || json.equals(this.jsonWhenAbsentAndUntouched) || json.equals(this.declaredDefault);
         }
      }
   }
}

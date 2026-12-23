package net.mehvahdjukaar.moonlight.api.platform.configs.platform;

import com.google.common.base.Suppliers;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.mehvahdjukaar.codecui.SchemaCodec;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigBuilder;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigMetadata;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigType;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigOption;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigReloadType;
import net.mehvahdjukaar.moonlight.api.util.math.ColorUtils;
import net.mehvahdjukaar.moonlight.core.CompatHandler;
import net.mehvahdjukaar.moonlight.core.databuddy.ConfigHelper;
import net.mehvahdjukaar.moonlight.platform.ConfigHacks;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.EnumValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;
import org.apache.http.annotation.Experimental;
import org.jetbrains.annotations.Nullable;

public class ConfigBuilderImpl extends ConfigBuilder {
   private final List<TrackedConfigValue<?>> trackedValues = new ArrayList<>();
   private final Builder builder = new Builder();

   public static ConfigBuilder create(ResourceLocation name, ConfigType type) {
      return new ConfigBuilderImpl(name, type);
   }

   public ConfigBuilderImpl(ResourceLocation name, ConfigType type) {
      super(name, type);
      ConfigHacks.init();
   }

   private void addUiRow(String name, ConfigOption<?> value) {
      this.recordOption(value);
      this.noteDefined(name, value, null);
   }

   private Component uiTitle(String name) {
      return this.description(name);
   }

   @Nullable
   private Component uiDescription(String name) {
      String key = this.tooltipKey(name);
      return this.translations.containsKey(key) ? this.tooltip(name) : null;
   }

   private ConfigOption.UnsupportedOption unsupported(String name, Supplier<?> handle) {
      return new ConfigOption.UnsupportedOption(this.uiTitle(name), this.uiDescription(name), (Supplier<Object>)handle);
   }

   private ConfigMetadata pendingMeta() {
      return new ConfigMetadata(this.pendingReload, this.pendingDynamicPacks);
   }

   private <T> T track(T value) {
      if (value instanceof TrackedConfigValue<?> trackedValue) {
         this.trackedValues.add(trackedValue);
      }

      return value;
   }

   protected ForgeConfigHolder buildHolder() {
      return new ForgeConfigHolder(this.getName(), this.builder.build(), this.type, this.buildChangeCallback(), this.trackedValues, this.getUiRoot());
   }

   public ConfigBuilderImpl push(String category) {
      this.builder.push(category);
      this.enterCategory(category);
      return this;
   }

   public ConfigBuilderImpl pop() {
      this.flushPendingComment();
      this.builder.pop();
      this.exitCategory();
      return this;
   }

   @Override
   public Supplier<Boolean> define(String name, boolean defaultValue) {
      this.addTranslationsAndComments(name);
      BooleanValue value = this.builder.define(name, defaultValue);
      ForgeConfigValue<Boolean, Boolean> w = this.track(ForgeConfigValue.simple(value, this.pendingMeta()));
      this.addUiRow(name, new ConfigOption.BooleanOption(this.uiTitle(name), this.uiDescription(name), w, defaultValue));
      return w;
   }

   @Override
   public Supplier<Integer> define(String name, int defaultValue, int min, int max) {
      return this.defineInt(name, defaultValue, min, max, false);
   }

   @Override
   public Supplier<Integer> defineSlider(String name, int defaultValue, int min, int max) {
      return this.defineInt(name, defaultValue, min, max, true);
   }

   private Supplier<Integer> defineInt(String name, int defaultValue, int min, int max, boolean slider) {
      this.addTranslationsAndComments(name);
      IntValue value = this.builder.defineInRange(name, defaultValue, min, max);
      ForgeConfigValue<Integer, Integer> forgeVal = this.track(ForgeConfigValue.simple(value, this.pendingMeta()));
      this.addUiRow(
         name,
         slider
            ? new ConfigOption.IntSliderOption(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultValue, min, max)
            : new ConfigOption.IntOption(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultValue, min, max)
      );
      return forgeVal;
   }

   @Override
   public Supplier<Double> define(String name, double defaultValue, double min, double max) {
      return this.defineDouble(name, defaultValue, min, max, false);
   }

   @Override
   public Supplier<Double> defineSlider(String name, double defaultValue, double min, double max) {
      return this.defineDouble(name, defaultValue, min, max, true);
   }

   private Supplier<Double> defineDouble(String name, double defaultValue, double min, double max, boolean slider) {
      this.addTranslationsAndComments(name);
      DoubleValue value = this.builder.defineInRange(name, defaultValue, min, max);
      ForgeConfigValue<Double, Double> w = this.track(ForgeConfigValue.simple(value, this.pendingMeta()));
      this.addUiRow(
         name,
         slider
            ? new ConfigOption.DoubleSliderOption(this.uiTitle(name), this.uiDescription(name), w, defaultValue, min, max)
            : new ConfigOption.DoubleOption(this.uiTitle(name), this.uiDescription(name), w, defaultValue, min, max)
      );
      return w;
   }

   @Override
   public Supplier<Double> definePercentage(String name, double defaultValue) {
      this.addTranslationsAndComments(name);
      DoubleValue value = this.builder.defineInRange(name, defaultValue, 0.0, 1.0);
      ForgeConfigValue<Double, Double> forgeVal = this.track(ForgeConfigValue.simple(value, this.pendingMeta()));
      this.addUiRow(name, new ConfigOption.PercentOption(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultValue));
      return forgeVal;
   }

   @Experimental
   @Override
   public Supplier<Float> define(String name, float defaultValue, float min, float max) {
      return this.defineFloat(name, defaultValue, min, max, false);
   }

   @Override
   public Supplier<Float> defineSlider(String name, float defaultValue, float min, float max) {
      return this.defineFloat(name, defaultValue, min, max, true);
   }

   private Supplier<Float> defineFloat(String name, float defaultValue, float min, float max, boolean slider) {
      this.addTranslationsAndComments(name);
      DoubleValue value = this.builder.defineInRange(name, defaultValue, min, max);
      var forgeVal = (<unrepresentable>)this.track(new ForgeConfigValue<Float, Double>(value, this.pendingMeta()) {
         protected Float map(Double value) {
            return value.floatValue();
         }

         protected Double unmap(Float value) {
            return (double)value.floatValue();
         }
      });
      this.addUiRow(
         name,
         slider
            ? new ConfigOption.FloatSliderOption(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultValue, min, max)
            : new ConfigOption.FloatOption(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultValue, min, max)
      );
      return forgeVal;
   }

   @Override
   public Supplier<Integer> defineColor(String name, int defaultValue, boolean hasAlpha) {
      this.addTranslationsAndComments(name);
      Codec<Integer> codec = ColorUtils.codec(hasAlpha);
      String def = (String)codec.encodeStart(JavaOps.INSTANCE, defaultValue).getOrThrow();
      ConfigValue<String> value = this.builder.define(name, def, o -> o instanceof String s && ColorUtils.isValidString(s));
      ForgeConfigValue<Integer, String> forgeVal = this.track(ForgeConfigValue.fromString(value, codec, this.pendingMeta()));
      this.addUiRow(name, new ConfigOption.ColorOption(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultValue, hasAlpha));
      return forgeVal;
   }

   @Override
   public Supplier<String> define(String name, String defaultValue, Predicate<Object> validator) {
      this.addTranslationsAndComments(name);
      ConfigValue<String> value = this.builder.define(name, defaultValue, validator);
      ForgeConfigValue<String, String> forgeVal = this.track(ForgeConfigValue.simple(value, this.pendingMeta()));
      this.addUiRow(name, new ConfigOption.StringOption(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultValue, validator));
      return forgeVal;
   }

   @Override
   protected Supplier<String> defineRegexInternal(String name, String defaultValue) {
      this.addTranslationsAndComments(name);
      ConfigValue<String> value = this.builder.define(name, defaultValue, ConfigBuilder.REGEX_CHECK);
      ForgeConfigValue<String, String> forgeVal = this.track(ForgeConfigValue.simple(value, this.pendingMeta()));
      this.addUiRow(name, new ConfigOption.RegexOption(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultValue));
      return forgeVal;
   }

   @Override
   protected Supplier<String> defineChoiceInternal(
      String name, String defaultValue, Predicate<Object> validator, Supplier<List<String>> options, Function<String, ItemStack> icon
   ) {
      this.addTranslationsAndComments(name);
      ConfigValue<String> value = this.builder.define(name, defaultValue, validator);
      ForgeConfigValue<String, String> w = this.track(ForgeConfigValue.simple(value, this.pendingMeta()));
      this.addUiRow(name, new ConfigOption.DropdownOption(this.uiTitle(name), this.uiDescription(name), w, defaultValue, options, icon));
      return w;
   }

   public <T> Supplier<T> define(String name, Supplier<T> defaultValue, Predicate<Object> validator) {
      this.addTranslationsAndComments(name);
      ConfigValue<T> value = this.builder.define(name, defaultValue, validator);
      ForgeConfigValue<T, T> w = this.track(ForgeConfigValue.simple(value, this.pendingMeta()));
      this.addUiRow(name, this.unsupported(name, w));
      return w;
   }

   @Override
   public <T extends String> Supplier<List<String>> define(String name, List<? extends T> defaultValue, Predicate<Object> predicate) {
      this.addTranslationsAndComments(name);
      ConfigValue<? extends List<? extends T>> value = this.builder.defineList(name, defaultValue, predicate);
      ConfigValue<List<String>> listValue = (ConfigValue<List<String>>)value;
      ForgeConfigValue<List<String>, List<String>> w = this.track(ForgeConfigValue.simple(listValue, this.pendingMeta()));
      this.addUiRow(name, new ConfigOption.ListOption(this.uiTitle(name), this.uiDescription(name), w, List.copyOf(defaultValue), s -> predicate.test(s)));
      return w;
   }

   @Override
   protected Supplier<List<String>> defineListInternal(
      String name, List<String> defaultValue, Predicate<Object> entryValidator, Supplier<List<String>> options, Function<String, ItemStack> icon
   ) {
      this.addTranslationsAndComments(name);
      ConfigValue<List<? extends String>> value = this.builder.defineList(name, defaultValue, entryValidator);
      ConfigValue<List<String>> listValue = value;
      ForgeConfigValue<List<String>, List<String>> forgeVal = this.track(ForgeConfigValue.simple(listValue, this.pendingMeta()));
      this.addUiRow(
         name,
         new ConfigOption.ListOption(this.uiTitle(name), this.uiDescription(name), forgeVal, List.copyOf(defaultValue), entryValidator::test, options, icon)
      );
      return forgeVal;
   }

   @Override
   public <T> Supplier<T> defineObject(String name, Supplier<T> defaultSupplier, Codec<T> rawCodec) {
      SchemaCodec<T> codec = SchemaCodec.wrap(rawCodec);
      this.addTranslationsAndComments(name);
      if (!this.writeObjectsAsJson) {
         ConfigHelper.ConfigObject<T> forgeVal = this.track(ConfigHelper.defineObject(this.builder, name, codec, defaultSupplier, this.pendingMeta()));
         this.addUiRow(name, new ConfigOption.SchemaOption<>(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultSupplier::get, codec));
         return forgeVal;
      } else {
         Supplier<JsonElement> jsonSupplier = () -> {
            DataResult<JsonElement> e = codec.encodeStart(JsonOps.INSTANCE, defaultSupplier.get());
            Optional<JsonElement> json = e.resultOrPartial(s -> {
               throw new RuntimeException("Invalid default value for config " + name + ": " + s);
            });
            if (json.isEmpty()) {
               throw new RuntimeException("Invalid default value for config " + name);
            } else {
               return json.get();
            }
         };
         ForgeConfigValue<T, String> forgeVal = this.track(
            ForgeConfigValue.codec(
               this.builder
                  .define(
                     name,
                     () -> jsonSupplier.get().toString().replace(" ", "").replace("\"", "'"),
                     o -> o != null && jsonSupplier.get().getClass().isAssignableFrom(o.getClass())
                  ),
               codec,
               this.pendingMeta()
            )
         );
         this.addUiRow(name, new ConfigOption.SchemaOption<>(this.uiTitle(name), this.uiDescription(name), forgeVal, defaultSupplier::get, codec));
         return forgeVal;
      }
   }

   @Override
   public <T> Supplier<List<T>> defineObjectList(String name, Supplier<List<T>> defaultSupplier, Codec<T> codec) {
      this.builder.comment("This is a list. Add more entries with syntax [[...]]");
      return super.defineObjectList(name, defaultSupplier, codec);
   }

   @Override
   public Supplier<JsonElement> defineJson(String path, JsonElement defaultValue) {
      this.addTranslationsAndComments(path);
      ForgeConfigValue<JsonElement, String> forgeVal = this.track(
         ForgeConfigValue.json(this.builder.define(path, defaultValue.toString().replace(" ", "").replace("\"", "'")), this.pendingMeta())
      );
      this.addUiRow(path, new ConfigOption.JsonOption(this.uiTitle(path), this.uiDescription(path), forgeVal));
      return forgeVal;
   }

   @Override
   public Supplier<JsonElement> defineJson(String path, Supplier<JsonElement> defaultValue) {
      this.addTranslationsAndComments(path);
      Supplier<JsonElement> lazyDefaultValue = Suppliers.memoize(defaultValue::get);
      ForgeConfigValue<JsonElement, String> forgeVal = this.track(
         ForgeConfigValue.json(
            this.builder
               .define(
                  path,
                  () -> lazyDefaultValue.get().toString().replace(" ", "").replace("\"", "'"),
                  o -> o != null && lazyDefaultValue.get().getClass().isAssignableFrom(o.getClass())
               ),
            this.pendingMeta()
         )
      );
      this.addUiRow(path, new ConfigOption.JsonOption(this.uiTitle(path), this.uiDescription(path), forgeVal));
      return forgeVal;
   }

   @Override
   public <V extends Enum<V>> Supplier<V> define(String name, V defaultValue) {
      this.addTranslationsAndComments(name);
      EnumValue<V> value = this.builder.defineEnum(name, defaultValue);
      ForgeConfigValue<V, V> forgeVal = this.track(ForgeConfigValue.simple(value, this.pendingMeta()));
      this.addUiRow(
         name,
         new ConfigOption.EnumOption<>(
            this.uiTitle(name), this.uiDescription(name), forgeVal, defaultValue, defaultValue.getDeclaringClass().getEnumConstants()
         )
      );
      return forgeVal;
   }

   private void forwardPendingReload() {
      if (this.pendingReload == ConfigReloadType.GAME_RESTART) {
         this.builder.gameRestart();
      } else if (this.pendingReload == ConfigReloadType.WORLD_RELOAD && !CompatHandler.CONFIGURED) {
         this.builder.worldRestart();
      }
   }

   @Override
   protected void addTranslationsAndComments(String name) {
      this.builder.translation(this.translationKey(name));
      this.forwardPendingComment();
      this.forwardPendingReload();
      super.addTranslationsAndComments(name);
   }

   private void forwardPendingComment() {
      String toForward = this.pollCommentToForward();
      if (toForward != null) {
         this.builder.comment(toForward);
      }
   }
}

package dev.imb11.fog.client.util;

import dev.imb11.mru.yacl.ConfigHelper;
import dev.imb11.mru.yacl.EntryType;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.controller.FloatFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.ValueFormatter;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class FogConfigHelper extends ConfigHelper {
   public static final ValueFormatter<Float> THREE_DECIMAL_FORMATTER = value -> Component.literal(String.format("%.3f", value));

   public FogConfigHelper(@NotNull String modID, @NotNull String configTranslationKey) {
      super(modID, configTranslationKey);
   }

   @NotNull
   public Option<Float> getFieldTDP(
      @NotNull String name,
      float min,
      float max,
      float defaultValue,
      Supplier<Float> getter,
      Consumer<Float> setter,
      ValueFormatter<Float> formatter,
      boolean withImage
   ) {
      return Option.createBuilder()
         .name(this.getText(EntryType.OPTION_NAME, name))
         .description(this.get(name, withImage))
         .binding(defaultValue, getter, setter)
         .controller(
            opt -> ((FloatFieldControllerBuilder)((FloatFieldControllerBuilder)FloatFieldControllerBuilder.create(opt).min(min)).max(max))
               .formatValue(formatter)
         )
         .build();
   }

   @NotNull
   public Option<Float> getFieldTDP(@NotNull String name, float min, float max, float defaultValue, Supplier<Float> getter, Consumer<Float> setter) {
      return this.getFieldTDP(name, min, max, defaultValue, getter, setter, THREE_DECIMAL_FORMATTER, false);
   }
}

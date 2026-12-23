package com.mrcrayfish.framework.api.config;

import com.electronwill.nightconfig.core.ConfigSpec;
import com.google.common.base.Preconditions;
import com.mrcrayfish.framework.api.config.validate.NumberRange;
import com.mrcrayfish.framework.api.config.validate.Validator;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class LongProperty extends AbstractProperty<Long> {
   LongProperty(long defaultValue, Validator<Long> validator) {
      super(defaultValue, (config, path) -> config.getLongOrElse(path, defaultValue), validator);
   }

   @Override
   public StreamCodec<ByteBuf, Long> streamCodec() {
      return ByteBufCodecs.VAR_LONG;
   }

   @Override
   public void defineSpec(ConfigSpec spec) {
      Preconditions.checkState(this.data != null, "Config property is not initialized yet");
      spec.define(this.data.getPath(), this.defaultValue, o -> {
         if (!(o instanceof Long) && !(o instanceof Integer)) {
            return false;
         }

         Long value = ((Number)o).longValue();
         return this.isValid(value);
      });
   }

   public boolean isValid(Long value) {
      return value != null && (this.validator == null || this.validator.test(value));
   }

   public static LongProperty create(long defaultValue) {
      return create(defaultValue, null);
   }

   public static LongProperty create(long defaultValue, long minValue, long maxValue) {
      return create(defaultValue, new NumberRange<>(minValue, maxValue));
   }

   public static LongProperty create(long defaultValue, Validator<Long> validator) {
      return new LongProperty(defaultValue, validator);
   }
}

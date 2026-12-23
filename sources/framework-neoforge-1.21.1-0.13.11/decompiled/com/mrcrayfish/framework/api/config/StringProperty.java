package com.mrcrayfish.framework.api.config;

import com.electronwill.nightconfig.core.ConfigSpec;
import com.google.common.base.Preconditions;
import com.mrcrayfish.framework.api.config.validate.Validator;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class StringProperty extends AbstractProperty<String> {
   StringProperty(String defaultValue, Validator<String> validator) {
      super(defaultValue, validator);
   }

   @Override
   public StreamCodec<ByteBuf, String> streamCodec() {
      return ByteBufCodecs.STRING_UTF8;
   }

   @Override
   public void defineSpec(ConfigSpec spec) {
      Preconditions.checkState(this.data != null, "Config property is not initialized yet");
      spec.define(this.data.getPath(), this.defaultValue, e -> e instanceof String s && this.isValid(s));
   }

   public boolean isValid(String value) {
      return value != null && (this.validator == null || this.validator.test(value));
   }

   public static StringProperty create(String defaultValue) {
      return create(defaultValue, null);
   }

   public static <V extends Validator<String>> StringProperty create(String defaultValue, V validator) {
      return new StringProperty(defaultValue, validator);
   }
}

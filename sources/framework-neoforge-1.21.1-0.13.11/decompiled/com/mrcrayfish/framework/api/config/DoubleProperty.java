package com.mrcrayfish.framework.api.config;

import com.electronwill.nightconfig.core.ConfigSpec;
import com.google.common.base.Preconditions;
import com.mrcrayfish.framework.api.config.validate.NumberRange;
import com.mrcrayfish.framework.api.config.validate.Validator;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class DoubleProperty extends AbstractProperty<Double> {
   DoubleProperty(double defaultValue, Validator<Double> validator) {
      super(defaultValue, validator);
   }

   @Override
   public StreamCodec<ByteBuf, Double> streamCodec() {
      return ByteBufCodecs.DOUBLE;
   }

   @Override
   public void defineSpec(ConfigSpec spec) {
      Preconditions.checkState(this.data != null, "Config property is not initialized yet");
      spec.define(this.data.getPath(), this.defaultValue, e -> e instanceof Double && this.isValid((Double)e));
   }

   public boolean isValid(Double value) {
      return value != null && (this.validator == null || this.validator.test(value));
   }

   public static DoubleProperty create(double defaultValue) {
      return create(defaultValue, -Double.MAX_VALUE, Double.MAX_VALUE);
   }

   public static DoubleProperty create(double defaultValue, double minValue, double maxValue) {
      return create(defaultValue, new NumberRange<>(minValue, maxValue));
   }

   public static DoubleProperty create(double defaultValue, Validator<Double> validator) {
      return new DoubleProperty(defaultValue, validator);
   }
}

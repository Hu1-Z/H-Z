package com.mrcrayfish.framework.api.config;

import com.electronwill.nightconfig.core.ConfigSpec;
import com.electronwill.nightconfig.core.EnumGetMethod;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public final class EnumProperty<T extends Enum<T>> extends AbstractProperty<T> {
   private final Class<T> enumClass;
   private final Set<T> allowedValues;

   EnumProperty(T defaultValue, Set<T> allowedValues) {
      super(defaultValue, (config, path) -> (T)config.getEnumOrElse(path, defaultValue));
      this.enumClass = defaultValue.getDeclaringClass();
      this.allowedValues = ImmutableSet.copyOf(allowedValues);
   }

   @Override
   public StreamCodec<FriendlyByteBuf, T> streamCodec() {
      return StreamCodec.of(FriendlyByteBuf::writeEnum, buf -> buf.readEnum(this.enumClass));
   }

   @Override
   public void defineSpec(ConfigSpec spec) {
      Preconditions.checkState(this.data != null, "Config property is not initialized yet");
      spec.defineRestrictedEnum(this.data.getPath(), this.defaultValue, this.allowedValues, EnumGetMethod.NAME_IGNORECASE);
   }

   public boolean isValid(T value) {
      return value != null && this.allowedValues.contains(value);
   }

   public Set<T> getAllowedValues() {
      return this.allowedValues;
   }

   @Override
   public String getAllowedValuesString() {
      return "Valid values: " + String.join(", ", this.allowedValues.stream().map(Enum::name).toList());
   }

   public static <T extends Enum<T>> EnumProperty<T> create(T defaultValue) {
      return create(defaultValue, new LinkedHashSet<>(List.of(defaultValue.getDeclaringClass().getEnumConstants())));
   }

   public static <T extends Enum<T>> EnumProperty<T> create(T defaultValue, Set<T> allowedValues) {
      return new EnumProperty<>(defaultValue, allowedValues);
   }
}

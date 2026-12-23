package com.sk89q.worldedit.util.formatting.text.util;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class NameMap<E extends Enum<E>> {
   private final Map<String, E> nameToValue;
   private final Map<E, String> valueToName;

   private NameMap(final Map<String, E> nameToValue, final Map<E, String> valueToName) {
      this.nameToValue = nameToValue;
      this.valueToName = valueToName;
   }

   public static <E extends Enum<E>> @NonNull NameMap<E> create(final Class<E> type, final @NonNull Function<E, String> namer) {
      E[] constants = (E[])type.getEnumConstants();
      int length = constants.length;
      Map<String, E> nameToValue = new HashMap<>(length);
      Map<E, String> valueToName = new EnumMap<>(type);

      for (int i = 0; i < length; i++) {
         E constant = constants[i];
         String name = namer.apply(constant);
         nameToValue.put(name, constant);
         valueToName.put(constant, name);
      }

      return new NameMap<>(Collections.unmodifiableMap(nameToValue), Collections.unmodifiableMap(valueToName));
   }

   @Deprecated
   public static <E extends Enum<E>> @NonNull NameMap<E> create(final E @NonNull [] constants, final @NonNull Function<E, String> namer) {
      int length = constants.length;
      Map<String, E> nameToValue = new HashMap<>(length);
      Map<E, String> valueToName = new HashMap<>(length);

      for (int i = 0; i < length; i++) {
         E constant = constants[i];
         String name = namer.apply(constant);
         nameToValue.put(name, constant);
         valueToName.put(constant, name);
      }

      return new NameMap<>(Collections.unmodifiableMap(nameToValue), Collections.unmodifiableMap(valueToName));
   }

   public @NonNull String name(final @NonNull E value) {
      return this.valueToName.get(value);
   }

   public @NonNull Optional<E> value(final @NonNull String name) {
      return Optional.ofNullable(this.nameToValue.get(name));
   }

   @Deprecated
   public @NonNull Optional<E> get(final @NonNull String name) {
      return this.value(name);
   }
}

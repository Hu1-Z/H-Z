package com.moulberry.axiom.utils;

import net.minecraft.class_2769;

public record PropertyWithValue<T extends Comparable<T>>(class_2769<T> property, T value) {
   public static <T extends Comparable<T>> PropertyWithValue<T> create(class_2769<T> property, Object value) {
      return new PropertyWithValue<>(property, (T)value);
   }
}

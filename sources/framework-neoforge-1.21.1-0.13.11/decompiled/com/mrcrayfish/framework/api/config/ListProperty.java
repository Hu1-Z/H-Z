package com.mrcrayfish.framework.api.config;

import com.electronwill.nightconfig.core.ConfigSpec;
import com.google.common.base.Preconditions;
import com.mrcrayfish.framework.api.config.validate.Validator;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class ListProperty<T> extends AbstractProperty<List<T>> {
   public static final ListProperty.Type<Boolean> BOOL = new ListProperty.Type<>(ByteBufCodecs.BOOL, Boolean.class);
   public static final ListProperty.Type<Double> DOUBLE = new ListProperty.Type<>(ByteBufCodecs.DOUBLE, Double.class);
   public static final ListProperty.Type<Integer> INT = new ListProperty.Type<>(ByteBufCodecs.INT, Integer.class);
   public static final ListProperty.Type<Long> LONG = new ListProperty.Type<>(ByteBufCodecs.VAR_LONG, Long.class, Integer.class);
   public static final ListProperty.Type<String> STRING = new ListProperty.Type<>(ByteBufCodecs.STRING_UTF8, String.class);
   private final Supplier<List<T>> defaultList;
   private final ListProperty.Type<T> type;
   private final Validator<T> elementValidator;

   ListProperty(Supplier<List<T>> defaultList, ListProperty.Type<T> type, Validator<T> elementValidator) {
      super(null, (config, path) -> (List<T>)config.getOrElse(path, defaultList.get()));
      this.defaultList = defaultList;
      this.type = type;
      this.elementValidator = elementValidator;
   }

   public ListProperty.Type<T> getType() {
      return this.type;
   }

   @Override
   public StreamCodec<? super FriendlyByteBuf, List<T>> streamCodec() {
      return this.type.streamCodec.apply(ByteBufCodecs.list());
   }

   public List<T> getDefaultValue() {
      return this.defaultList.get();
   }

   @Override
   public boolean isDefault() {
      return compareLists(this.get(), this.getDefaultValue(), this.getType());
   }

   @Override
   public void defineSpec(ConfigSpec spec) {
      Preconditions.checkState(this.data != null, "Config property is not initialized yet");
      spec.defineList(this.data.getPath(), this.defaultList::get, e -> {
         if (this.type == LONG && this.type.test(e)) {
            e = ((Number)e).longValue();
         }

         return e != null && this.type.test(e) && (this.elementValidator == null || this.elementValidator.test((T)e));
      });
   }

   public boolean isValid(List<T> value) {
      return value != null
         && value.stream().allMatch(e -> e != null && this.type.test(e) && (this.elementValidator == null || this.elementValidator.test((T)e)));
   }

   public static <T> ListProperty<T> create(ListProperty.Type<T> type) {
      return create(type, ArrayList::new);
   }

   public static <T> ListProperty<T> create(ListProperty.Type<T> type, Supplier<List<T>> defaultList) {
      return create(type, null, defaultList);
   }

   public static <T> ListProperty<T> create(ListProperty.Type<T> type, Validator<T> elementValidator) {
      return create(type, elementValidator, ArrayList::new);
   }

   public static <T> ListProperty<T> create(ListProperty.Type<T> type, Validator<T> elementValidator, Supplier<List<T>> defaultList) {
      return new ListProperty<>(defaultList, type, elementValidator);
   }

   public static <T> boolean compareLists(List<T> a, List<T> b, ListProperty.Type<T> type) {
      if (a.size() != b.size()) {
         return false;
      }

      for (int i = 0; i < a.size(); i++) {
         if (type == LONG) {
            long v1 = ((Number)a.get(i)).longValue();
            long v2 = ((Number)b.get(i)).longValue();
            if (!Objects.equals(v1, v2)) {
               return false;
            }
         } else if (!Objects.equals(a.get(i), b.get(i))) {
            return false;
         }
      }

      return true;
   }

   public static final class Type<T> {
      private final StreamCodec<ByteBuf, T> streamCodec;
      private final Class<T> classType;
      private final Class<?>[] additionalTypes;

      private Type(StreamCodec<ByteBuf, T> streamCodec, Class<T> classType, Class<?>... additionalTypes) {
         this.streamCodec = streamCodec;
         this.classType = classType;
         this.additionalTypes = additionalTypes;
      }

      private boolean test(Object o) {
         Preconditions.checkNotNull(o);

         for (Class<?> validType : this.additionalTypes) {
            if (validType == o.getClass()) {
               return true;
            }
         }

         return this.classType == o.getClass();
      }
   }
}

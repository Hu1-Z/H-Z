package com.euphoriapatches.shadow.com.google.gson.internal.bind;

import com.euphoriapatches.shadow.com.google.gson.Gson;
import com.euphoriapatches.shadow.com.google.gson.ToNumberPolicy;
import com.euphoriapatches.shadow.com.google.gson.ToNumberStrategy;
import com.euphoriapatches.shadow.com.google.gson.TypeAdapter;
import com.euphoriapatches.shadow.com.google.gson.TypeAdapterFactory;
import com.euphoriapatches.shadow.com.google.gson.internal.LinkedTreeMap;
import com.euphoriapatches.shadow.com.google.gson.reflect.TypeToken;
import com.euphoriapatches.shadow.com.google.gson.stream.JsonReader;
import com.euphoriapatches.shadow.com.google.gson.stream.JsonToken;
import com.euphoriapatches.shadow.com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ObjectTypeAdapter extends TypeAdapter<Object> {
   private static final TypeAdapterFactory DOUBLE_FACTORY = newFactory(ToNumberPolicy.DOUBLE);
   private final Gson gson;
   private final ToNumberStrategy toNumberStrategy;

   private ObjectTypeAdapter(Gson gson, ToNumberStrategy toNumberStrategy) {
      this.gson = gson;
      this.toNumberStrategy = toNumberStrategy;
   }

   private static TypeAdapterFactory newFactory(final ToNumberStrategy toNumberStrategy) {
      return new TypeAdapterFactory() {
         @Override
         public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
            return type.getRawType() == Object.class ? new ObjectTypeAdapter(gson, toNumberStrategy) : null;
         }
      };
   }

   public static TypeAdapterFactory getFactory(ToNumberStrategy toNumberStrategy) {
      return toNumberStrategy == ToNumberPolicy.DOUBLE ? DOUBLE_FACTORY : newFactory(toNumberStrategy);
   }

   @Override
   public Object read(JsonReader in) throws IOException {
      JsonToken token = in.peek();
      switch (token) {
         case BEGIN_ARRAY:
            List<Object> list = new ArrayList<>();
            in.beginArray();

            while (in.hasNext()) {
               list.add(this.read(in));
            }

            in.endArray();
            return list;
         case BEGIN_OBJECT:
            Map<String, Object> map = new LinkedTreeMap<>();
            in.beginObject();

            while (in.hasNext()) {
               map.put(in.nextName(), this.read(in));
            }

            in.endObject();
            return map;
         case STRING:
            return in.nextString();
         case NUMBER:
            return this.toNumberStrategy.readNumber(in);
         case BOOLEAN:
            return in.nextBoolean();
         case NULL:
            in.nextNull();
            return null;
         default:
            throw new IllegalStateException();
      }
   }

   @Override
   public void write(JsonWriter out, Object value) throws IOException {
      if (value == null) {
         out.nullValue();
      } else {
         TypeAdapter<Object> typeAdapter = this.gson.getAdapter((Class<Object>)value.getClass());
         if (typeAdapter instanceof ObjectTypeAdapter) {
            out.beginObject();
            out.endObject();
         } else {
            typeAdapter.write(out, value);
         }
      }
   }
}

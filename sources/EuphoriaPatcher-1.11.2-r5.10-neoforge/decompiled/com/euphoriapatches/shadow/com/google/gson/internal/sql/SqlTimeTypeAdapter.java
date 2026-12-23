package com.euphoriapatches.shadow.com.google.gson.internal.sql;

import com.euphoriapatches.shadow.com.google.gson.Gson;
import com.euphoriapatches.shadow.com.google.gson.JsonSyntaxException;
import com.euphoriapatches.shadow.com.google.gson.TypeAdapter;
import com.euphoriapatches.shadow.com.google.gson.TypeAdapterFactory;
import com.euphoriapatches.shadow.com.google.gson.reflect.TypeToken;
import com.euphoriapatches.shadow.com.google.gson.stream.JsonReader;
import com.euphoriapatches.shadow.com.google.gson.stream.JsonToken;
import com.euphoriapatches.shadow.com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.sql.Time;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

final class SqlTimeTypeAdapter extends TypeAdapter<Time> {
   static final TypeAdapterFactory FACTORY = new TypeAdapterFactory() {
      @Override
      public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> typeToken) {
         return typeToken.getRawType() == Time.class ? new SqlTimeTypeAdapter() : null;
      }
   };
   private final DateFormat format = new SimpleDateFormat("hh:mm:ss a");

   private SqlTimeTypeAdapter() {
   }

   public synchronized Time read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.NULL) {
         in.nextNull();
         return null;
      }

      try {
         Date date = this.format.parse(in.nextString());
         return new Time(date.getTime());
      } catch (ParseException e) {
         throw new JsonSyntaxException(e);
      }
   }

   public synchronized void write(JsonWriter out, Time value) throws IOException {
      out.value(value == null ? null : this.format.format(value));
   }
}

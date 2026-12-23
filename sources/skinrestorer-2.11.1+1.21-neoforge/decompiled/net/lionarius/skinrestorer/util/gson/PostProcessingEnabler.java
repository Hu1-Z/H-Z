package net.lionarius.skinrestorer.util.gson;

import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;

public class PostProcessingEnabler implements TypeAdapterFactory {
   public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
      final TypeAdapter<T> adapter = gson.getDelegateAdapter(this, type);
      return new TypeAdapter<T>() {
         public void write(JsonWriter out, T value) throws IOException {
            adapter.write(out, value);
         }

         public T read(JsonReader in) throws IOException {
            T value = (T)adapter.read(in);
            if (value instanceof GsonPostProcessable postProcessable) {
               postProcessable.gsonPostProcess();
            }

            return value;
         }
      };
   }
}

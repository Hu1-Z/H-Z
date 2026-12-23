package eu.ha3.presencefootsteps.world;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.Reader;

public interface Loadable {
   Gson GSON = new Gson();

   void add(String var1, String var2);

   default void load(Reader reader) {
      JsonObject json = (JsonObject)GSON.fromJson(reader, JsonObject.class);
      json.entrySet().forEach(entry -> this.add((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsString()));
   }
}

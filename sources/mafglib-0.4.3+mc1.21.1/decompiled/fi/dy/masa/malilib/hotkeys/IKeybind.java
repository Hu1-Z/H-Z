package fi.dy.masa.malilib.hotkeys;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.malilib.config.IConfigResettable;
import fi.dy.masa.malilib.config.IStringRepresentable;
import fi.dy.masa.malilib.util.JsonUtils;
import java.util.List;
import javax.annotation.Nullable;

public interface IKeybind extends IConfigResettable, IStringRepresentable {
   boolean isValid();

   boolean isPressed();

   boolean isKeybindHeld();

   boolean updateIsPressed();

   KeybindSettings getSettings();

   void setSettings(KeybindSettings var1);

   void clearKeys();

   void addKey(int var1);

   void removeKey(int var1);

   boolean matches(int var1);

   boolean overlaps(IKeybind var1);

   void tick();

   String getKeysDisplayString();

   List<Integer> getKeys();

   void setCallback(@Nullable IHotkeyCallback var1);

   boolean areSettingsModified();

   void resetSettingsToDefaults();

   default JsonElement getAsJsonElement() {
      JsonObject obj = new JsonObject();
      obj.add("keys", new JsonPrimitive(this.getStringValue()));
      if (this.areSettingsModified()) {
         obj.add("settings", this.getSettings().toJson());
      }

      return obj;
   }

   default void setValueFromJsonElement(JsonElement element) {
      if (element.isJsonObject()) {
         JsonObject obj = element.getAsJsonObject();
         if (JsonUtils.hasString(obj, "keys")) {
            this.setValueFromString(obj.get("keys").getAsString());
         }

         if (JsonUtils.hasObject(obj, "settings")) {
            this.setSettings(KeybindSettings.fromJson(obj.getAsJsonObject("settings")));
         }
      }
   }
}

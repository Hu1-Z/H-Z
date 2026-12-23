package team.creative.creativecore.common.config.converation;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.creative.creativecore.Side;
import team.creative.creativecore.common.config.gui.GuiButtonKeyConfig;
import team.creative.creativecore.common.config.key.ConfigKey;
import team.creative.creativecore.common.config.premade.KeyConfig;
import team.creative.creativecore.common.gui.GuiParent;

public class ConfigTypeConverationSided {
   public static void registerSide() {
      ConfigTypeConveration.registerType(
         KeyConfig.class,
         new ConfigTypeConveration.SimpleConfigTypeConveration<KeyConfig>() {
            public KeyConfig set(ConfigKey key, KeyConfig value) {
               return value;
            }

            public JsonElement writeElement(KeyConfig value, ConfigKey key, Side side) {
               JsonObject object = new JsonObject();
               object.addProperty("key", value.keyCode);
               object.addProperty("scan", value.scanCode);
               object.addProperty("modifier", value.modifier);
               return object;
            }

            public KeyConfig readElement(ConfigKey key, KeyConfig defaultValue, Side side, JsonElement element) {
               return element instanceof JsonObject object
                  ? new KeyConfig(object.get("key").getAsInt(), object.get("scan").getAsInt(), object.get("modifier").getAsInt())
                  : KeyConfig.UNBOUND;
            }

            @OnlyIn(Dist.CLIENT)
            @Environment(EnvType.CLIENT)
            protected KeyConfig saveValue(GuiParent parent, ConfigKey key) {
               return parent.get("key", GuiButtonKeyConfig.class).getValue();
            }

            @OnlyIn(Dist.CLIENT)
            @Environment(EnvType.CLIENT)
            public void loadValue(KeyConfig value, GuiParent parent) {
               parent.get("key", GuiButtonKeyConfig.class).setValue(value);
            }

            @OnlyIn(Dist.CLIENT)
            @Environment(EnvType.CLIENT)
            @Override
            public void createControls(GuiParent parent, ConfigKey key) {
               parent.add(new GuiButtonKeyConfig("key", KeyConfig.UNBOUND));
            }
         }
      );
   }
}

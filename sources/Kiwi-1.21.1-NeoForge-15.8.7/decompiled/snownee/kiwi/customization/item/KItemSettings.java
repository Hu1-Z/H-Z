package snownee.kiwi.customization.item;

import java.util.function.Consumer;
import net.minecraft.world.item.Item.Properties;

public class KItemSettings {
   private KItemSettings(KItemSettings.Builder builder) {
   }

   public static KItemSettings empty() {
      return new KItemSettings(builder());
   }

   public static KItemSettings.Builder builder() {
      return new KItemSettings.Builder(new Properties());
   }

   public static class Builder {
      private final Properties properties;

      private Builder(Properties properties) {
         this.properties = properties;
      }

      public Properties get() {
         return this.properties;
      }

      public KItemSettings.Builder configure(Consumer<Properties> configurator) {
         configurator.accept(this.properties);
         return this;
      }
   }
}

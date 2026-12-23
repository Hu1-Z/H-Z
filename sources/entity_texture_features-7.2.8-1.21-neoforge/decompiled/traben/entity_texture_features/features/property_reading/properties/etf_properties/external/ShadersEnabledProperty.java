package traben.entity_texture_features.features.property_reading.properties.etf_properties.external;

import java.util.Properties;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import traben.entity_texture_features.compat.IrisHandler;
import traben.entity_texture_features.features.property_reading.properties.RandomProperty;
import traben.entity_texture_features.features.property_reading.properties.generic_properties.BooleanProperty;
import traben.entity_texture_features.features.state.ETFEntityRenderState;

public class ShadersEnabledProperty extends BooleanProperty {
   protected ShadersEnabledProperty(Properties properties, int propertyNum) throws RandomProperty.RandomPropertyException {
      super(getGenericBooleanThatCanNull(properties, propertyNum, "usingShaders"));
   }

   public static ShadersEnabledProperty getPropertyOrNull(Properties properties, int propertyNum) {
      try {
         return new ShadersEnabledProperty(properties, propertyNum);
      } catch (RandomProperty.RandomPropertyException e) {
         return null;
      }
   }

   @Nullable
   @Override
   protected Boolean getValueFromEntity(ETFEntityRenderState entity) {
      return IrisHandler.getInstance().isShaderActive();
   }

   @NotNull
   @Override
   public String[] getPropertyIds() {
      return new String[]{"usingShaders"};
   }
}

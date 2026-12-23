package traben.entity_texture_features.features.state;

import java.util.HashMap;
import java.util.Map;

public class ETFSubmitData {
   public ETFEntityRenderState backupState = ETFState.state();
   public final Map<String, Object> data = new HashMap<>();
}

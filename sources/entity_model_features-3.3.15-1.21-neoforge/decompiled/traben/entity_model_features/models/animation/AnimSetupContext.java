package traben.entity_model_features.models.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.models.animation.math.expression_tree.OldEMFAnimationHandler;
import traben.entity_model_features.models.parts.EMFModelPart;

public class AnimSetupContext implements AutoCloseable {
   public OldEMFAnimationHandler oldAnimationHandler;
   public HashMap<String, EMFModelPart> allPartsBySingleAndFullHeirachicalId;
   private final HashMap<String, EMFModelPart> hierarchicalIdResults = new HashMap<>();
   @Nullable
   public String animKey = null;
   public final String modelName;

   public AnimSetupContext(String modelName, OldEMFAnimationHandler oldAnimationHandler, HashMap<String, EMFModelPart> allPartsBySingleAndFullHeirachicalId) {
      this.modelName = modelName;
      this.oldAnimationHandler = oldAnimationHandler;
      this.allPartsBySingleAndFullHeirachicalId = allPartsBySingleAndFullHeirachicalId;
   }

   @Nullable
   public EMFModelPart getModelFromHierarchicalId(String hierarchId) {
      if (this.hierarchicalIdResults.containsKey(hierarchId)) {
         return this.hierarchicalIdResults.get(hierarchId);
      }

      EMFModelPart part = getModelFromHierarchicalId(hierarchId, this.allPartsBySingleAndFullHeirachicalId);
      this.hierarchicalIdResults.put(hierarchId, part);
      return part;
   }

   @Override
   public void close() {
      this.oldAnimationHandler = null;
      this.allPartsBySingleAndFullHeirachicalId = null;
      this.hierarchicalIdResults.clear();
   }

   private static EMFModelPart getModelFromHierarchicalId(String hierarchId, Map<String, EMFModelPart> map) {
      if (hierarchId != null && !hierarchId.isBlank()) {
         EMFModelPart part = map.get(hierarchId);
         if (part == null) {
            part = map.get("EMF_" + hierarchId);
         }

         if (part != null) {
            return part;
         }

         String idSuffix = ":" + hierarchId;
         String emfIdSuffix = ":EMF_" + hierarchId;
         String[] parts = hierarchId.split(":");
         String last = parts[parts.length - 1];
         String lastSuffix = ":" + last;
         String emfLastSuffix = ":EMF_" + last;

         for (Entry<String, EMFModelPart> entry : map.entrySet()) {
            String key = entry.getKey();
            if (key.endsWith(idSuffix) || key.endsWith(emfIdSuffix)) {
               return entry.getValue();
            }

            if ((key.equals(last) || key.endsWith(lastSuffix) || key.endsWith(emfLastSuffix)) && allPartsContainedIn(key, parts)) {
               return entry.getValue();
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static boolean allPartsContainedIn(String key, String[] parts) {
      for (String part : parts) {
         if (!key.contains(part) && !key.contains("EMF_" + part)) {
            return false;
         }
      }

      return true;
   }
}

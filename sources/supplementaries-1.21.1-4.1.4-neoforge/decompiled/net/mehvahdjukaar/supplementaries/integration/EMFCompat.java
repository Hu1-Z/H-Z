package net.mehvahdjukaar.supplementaries.integration;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.models.IEMFModel;
import traben.entity_model_features.models.parts.EMFModelPartVanilla;

public class EMFCompat {
   @Nullable
   public static ModelPart getFirstEMFModelPart(Model model) {
      if (model instanceof IEMFModel em && em.emf$isEMFModel()) {
         for (EMFModelPartVanilla part : em.emf$getEMFRootModel().getAllVanillaPartsEMF()) {
            ModelPart[] var4 = part.getAllEMFCustomChildren();
            int var5 = var4.length;
            byte var6 = 0;
            if (var6 < var5) {
               return var4[var6];
            }
         }
      }

      return null;
   }
}

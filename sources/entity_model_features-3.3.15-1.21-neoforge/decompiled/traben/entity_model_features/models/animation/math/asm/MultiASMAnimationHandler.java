package traben.entity_model_features.models.animation.math.asm;

import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import traben.entity_model_features.EMF;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.models.animation.EMFAnimationHandler;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.utils.EMFLODHandler;
import traben.entity_model_features.utils.EMFUtils;

public class MultiASMAnimationHandler extends EMFAnimationHandler {
   private final boolean logsASM = ((EMFConfig)EMF.config().getConfig()).logASM;
   private final boolean lod = ((EMFConfig)EMF.config().getConfig()).animationLODDistance != 0;
   private final ASMAnimationHandler[] delegates;

   public MultiASMAnimationHandler(String modelName, List<EMFAnimationHandler.AnimLineData> animLineDataList, ASMAnimationHandler... delegates) {
      super(modelName, animLineDataList);
      this.delegates = delegates;
   }

   @Override
   protected void animateInner(ModelPart[] pausedParts) throws Throwable {
      EMFEntityRenderState state = EMFState.state();
      if (this.lod && EMFLODHandler.isLODSkippingThisFrame(this.modelName) && state != null) {
         boolean canLODPause = true;

         for (ASMAnimationHandler delegate : this.delegates) {
            if (!delegate.canLODPause(state)) {
               canLODPause = false;
               break;
            }
         }

         if (canLODPause) {
            for (ASMAnimationHandler delegate : this.delegates) {
               delegate.animateInnerLOD(state);
            }

            return;
         }
      }

      if (this.logsASM) {
         EMFUtils.log(this + "\n - Animating " + this.delegates.length + " delegates");
      }

      for (ASMAnimationHandler delegate : this.delegates) {
         if (this.logsASM) {
            EMFUtils.log(" - Animating delegate: " + delegate.delegateIndex);
         }

         delegate.animateInnerNoLOD(state);
      }
   }

   @Override
   public boolean finishAndValidate() {
      boolean allValid = true;
      if (this.logsASM) {
         EMFUtils.log(this + "\n - Validating " + this.delegates.length + " delegates");
      }

      for (ASMAnimationHandler delegate : this.delegates) {
         if (this.logsASM) {
            EMFUtils.log(" - Validating delegate: " + delegate.delegateIndex);
         }

         allValid &= delegate.finishAndValidate();
      }

      return allValid;
   }
}

package traben.entity_texture_features.compat;

import java.util.Objects;
import net.irisshaders.iris.api.v0.IrisApi;
import traben.entity_texture_features.ETF;
import traben.entity_texture_features.utils.ETFUtils2;

public abstract class IrisHandler {
   private static IrisHandler instance;

   public abstract boolean isShaderActive();

   public static IrisHandler getInstance() {
      if (instance == null) {
         try {
            instance = new IrisHandler.IrisHandlerImpl();
         } catch (Throwable e) {
            ETFUtils2.logMessage("ETF did not find the Iris API, disabling shader detection");
            instance = new IrisHandler() {
               @Override
               public boolean isShaderActive() {
                  return false;
               }
            };
         }
      }

      return instance;
   }

   private static class IrisHandlerImpl extends IrisHandler {
      IrisHandlerImpl() {
         if (!ETF.IRIS_DETECTED) {
            throw new RuntimeException("Iris not detected, cannot use this class");
         }

         Objects.requireNonNull(IrisApi.getInstance());
      }

      @Override
      public boolean isShaderActive() {
         return IrisApi.getInstance().isShaderPackInUse();
      }
   }
}

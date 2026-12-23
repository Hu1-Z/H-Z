package traben.entity_texture_features.features.state;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;
import java.util.Optional;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import traben.entity_texture_features.ETF;
import traben.entity_texture_features.config.ETFConfig;
import traben.entity_texture_features.features.ETFManager;
import traben.entity_texture_features.utils.ETFRenderLayerWithTexture;
import traben.entity_texture_features.utils.ETFUtils2;
import traben.entity_texture_features.utils.ETFVertexConsumer;
import traben.entity_texture_features.utils.URenderTypeToVertexConsumer;

public abstract class ETFState {
   private static final Deque<ETFEntityRenderState> stateStack = new ArrayDeque<ETFEntityRenderState>() {
      public void push(ETFEntityRenderState etfEntityRenderState) {
         super.push(etfEntityRenderState == null ? ETFEntityRenderState.NULL : etfEntityRenderState);
      }

      public ETFEntityRenderState peek() {
         ETFEntityRenderState peeked = (ETFEntityRenderState)super.peek();
         return peeked == ETFEntityRenderState.NULL ? null : peeked;
      }
   };
   private static boolean stackVerifyHasFailed = false;
   public static int currentModelPartDepth = 0;
   public static boolean isRenderingFeatures = false;
   public static boolean onlyRandomizeViaPropertiesFiles = false;
   public static boolean allowTexturePatching = false;
   private static final Deque<Boolean> specialPhaseStack = new ArrayDeque<>();
   private static final Deque<Boolean> renderLayerModifyStack = new ArrayDeque<>();

   public static void mount(@Nullable ETFEntityRenderState state) {
      if (RenderSystem.isOnRenderThread()) {
         ETFEntityRenderState current = state();
         if (state == null || current != state) {
            if (current != null) {
               current.deactivate(true);
            }

            stateStack.push(state);
            if (state != null) {
               state.activate(true);
            }

            pushRenderLayerModifyState(true);
            announceStack("mount");
         }
      }
   }

   public static void unMount() {
      if (RenderSystem.isOnRenderThread()) {
         try {
            ETFEntityRenderState popped = stateStack.peek();
            if (popped != null) {
               popped.deactivate(false);
            }

            stateStack.pop();
            ETFEntityRenderState current = state();
            if (current != null) {
               current.activate(false);
            }
         } catch (NoSuchElementException var2) {
         }

         currentModelPartDepth = 0;
         popRenderLayerModifyState();
         announceStack("unmount");
      }
   }

   public static void mountNone() {
      mount(null);
   }

   @Nullable
   public static ETFEntityRenderState state() {
      return !RenderSystem.isOnRenderThread() ? null : stateStack.peek();
   }

   public static boolean isStateActive() {
      return state() != null;
   }

   public static void clear() {
      ETFEntityRenderState state = state();
      if (state != null) {
         state.deactivate(false);
      }

      stateStack.clear();
      specialPhaseStack.clear();
      renderLayerModifyStack.clear();
      currentModelPartDepth = 0;
      onlyRandomizeViaPropertiesFiles = false;
      isRenderingFeatures = false;
      allowTexturePatching = false;
      announceStack("clear");
      stackVerifyHasFailed = false;
   }

   public static void announceStack(String action) {
      if (stackVerifyHasFailed && ETF.config().getConfig().stackDebugPrinting) {
         StringBuilder str = new StringBuilder();
         str.append("ETF state stack: \n - action = ").append(action).append("\n - size = ").append(stateStack.size()).append("\n");
         int count = 1;

         for (ETFEntityRenderState state : stateStack) {
            str.append(" ").append("-".repeat(count++)).append(" ").append(state != null ? state.entityKey() : "null").append("\n");
         }

         ETFUtils2.logWarn(str.toString());
         new Exception().printStackTrace();
      }
   }

   public static void stackVerify(ETFEntityRenderState shouldBeHere) {
      if (shouldBeHere == null) {
         if (ETF.config().getConfig().stackDebugPrinting) {
            ETFUtils2.logWarn("ETFState stack verify called with null, this is likely a bug");
         }

         stackVerifyHasFailed = true;
      } else {
         if (state() != shouldBeHere) {
            boolean log = ETF.config().getConfig().stackDebugPrinting;
            stackVerifyHasFailed = false;
            if (log) {
               ETFUtils2.logWarn("ETFState stack is not correct");
            }

            if (stateStack.contains(shouldBeHere)) {
               if (log) {
                  ETFUtils2.logWarn("ETFState stack is too deep");
               }

               for (; !stateStack.isEmpty() && stateStack.peek() != shouldBeHere; unMount()) {
                  if (log) {
                     ETFUtils2.logWarn("- unmounting " + stateStack.peek().entityKey());
                  }
               }
            } else {
               ETFUtils2.logError("ETFState stack has popped early");
               mount(shouldBeHere);
            }

            stackVerifyHasFailed = true;
         }
      }
   }

   public static void stackVerifyEmpty() {
      if (!stateStack.isEmpty()) {
         stackVerifyHasFailed = false;
         boolean log = ETF.config().getConfig().stackDebugPrinting;
         if (log) {
            ETFUtils2.logWarn("ETFState stack is not empty on verifyEmpty, clearing stack");
         }

         for (; !stateStack.isEmpty(); unMount()) {
            if (log) {
               ETFUtils2.logWarn("- unmounting " + stateStack.peek().entityKey());
            }
         }

         stackVerifyHasFailed = true;
      }

      specialPhaseStack.clear();
      renderLayerModifyStack.clear();
   }

   public static boolean isIsInSpecialRenderOverlayPhase() {
      return RenderSystem.isOnRenderThread() && !specialPhaseStack.isEmpty();
   }

   public static void startSpecialRenderOverlayPhase() {
      if (RenderSystem.isOnRenderThread()) {
         specialPhaseStack.push(true);
      }
   }

   public static void endSpecialRenderOverlayPhase() {
      if (RenderSystem.isOnRenderThread()) {
         specialPhaseStack.pollFirst();
      }
   }

   public static boolean isAllowedToRenderLayerTextureModify() {
      if (!ETF.config().getConfig().canDoCustomTextures()) {
         return false;
      }

      if (!RenderSystem.isOnRenderThread()) {
         return true;
      }

      Boolean peek = renderLayerModifyStack.peek();
      return peek == null || peek;
   }

   public static void pushRenderLayerModifyState(boolean allow) {
      if (RenderSystem.isOnRenderThread()) {
         renderLayerModifyStack.push(allow);
      }
   }

   public static void popRenderLayerModifyState() {
      if (RenderSystem.isOnRenderThread()) {
         renderLayerModifyStack.pollFirst();
      }
   }

   public static RenderType modifyRenderLayerIfRequired(RenderType value) {
      ETFConfig.RenderLayerOverride layer = ETF.config().getConfig().getRenderLayerOverride();
      if (layer != null
         && isStateActive()
         && isAllowedToRenderLayerTextureModify()
         && !value.isOutline()
         && value instanceof ETFRenderLayerWithTexture multiphase) {
         Optional<ResourceLocation> texture = multiphase.etf$getId();
         if (texture.isPresent()) {
            pushRenderLayerModifyState(false);

            RenderType forReturn = switch (layer) {
               case TRANSLUCENT -> RenderType.entityTranslucent(texture.get());
               case TRANSLUCENT_CULL -> RenderType.entityTranslucentCull(texture.get());
               case END -> RenderType.endGateway();
               case OUTLINE -> RenderType.outline(texture.get());
            };
            popRenderLayerModifyState();
            return forReturn;
         }
      }

      return value;
   }

   public static void insertETFDataIntoVertexConsumer(URenderTypeToVertexConsumer provider, RenderType renderLayer, VertexConsumer vertexConsumer) {
      if (vertexConsumer instanceof ETFVertexConsumer etfVertexConsumer) {
         etfVertexConsumer.etf$initETFVertexConsumer(provider, renderLayer);
      }
   }

   public static boolean canRenderInBrightMode() {
      boolean setForBrightMode = ETFManager.getEmissiveMode() == ETFConfig.EmissiveRenderModes.BRIGHT;
      if (setForBrightMode) {
         ETFEntityRenderState currentEntity = state();
         return currentEntity != null ? currentEntity.canRenderBright() : true;
      } else {
         return false;
      }
   }

   public static boolean shouldEmissiveUseCullingLayer() {
      ETFEntityRenderState currentEntity = state();
      return currentEntity != null ? currentEntity.isBlockEntity() : true;
   }
}

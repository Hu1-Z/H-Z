package net.karto.mc2.mc2_interactivefoliage.mixin.snowrealmagic.neoforge;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "snownee.snow.client.FabricRendererRenderAPI", remap = false)
public abstract class SnowRenderApiMixin {
   @Shadow
   @Final
   private BlockAndTintGetter level;
   @Shadow
   @Final
   private BlockPos pos;
   @Unique
   private boolean mc2$indigo;
   @Unique
   private boolean mc2$pushed;
   @Unique
   private static Field mc2$contextField;
   @Unique
   private static Method mc2$getModelData;
   @Unique
   private static Method mc2$pushModelData;
   @Unique
   private static Method mc2$popModelData;
   @Unique
   private static Class<?> mc2$contextClass;
   @Unique
   private static boolean mc2$unknown;

   @Inject(method = "render", at = @At("HEAD"), require = 0, remap = false)
   private void mc2$beginPart(CallbackInfoReturnable<Boolean> cir) {
      this.mc2$indigo = false;
      this.mc2$pushed = false;
   }

   @ModifyArg(
      method = "render",
      require = 0,
      remap = false,
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lnet/fabricmc/fabric/impl/client/indigo/renderer/render/BlockRenderInfo;prepareForBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;ZLnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)V"
      ),
      index = 3
   )
   private ModelData mc2$ownModelData(BlockState state, BlockPos at, boolean ao, ModelData snowData, RenderType layer, @Local(argsOnly = true) BakedModel model) {
      this.mc2$indigo = true;
      return model.getModelData(this.level, this.pos, state, snowData);
   }

   @Inject(
      method = "render",
      require = 0,
      remap = false,
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lnet/fabricmc/fabric/api/renderer/v1/model/FabricBakedModel;emitBlockQuads(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Ljava/util/function/Supplier;Lnet/fabricmc/fabric/api/renderer/v1/render/RenderContext;)V"
      )
   )
   private void mc2$pushOwnModelData(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BakedModel model) {
      if (!this.mc2$indigo) {
         Object context = this.mc2$context();
         if (context != null) {
            try {
               ModelData snowData = (ModelData)mc2$getModelData.invoke(context);
               ModelData own = model.getModelData(this.level, this.pos, state, snowData != null ? snowData : ModelData.EMPTY);
               if (own != snowData) {
                  mc2$pushModelData.invoke(context, own);
                  this.mc2$pushed = true;
               }
            } catch (ReflectiveOperationException | RuntimeException e) {
               mc2$fail(e);
            }
         }
      }
   }

   @Inject(
      method = "render",
      require = 0,
      remap = false,
      at = @At(
         value = "INVOKE",
         shift = Shift.AFTER,
         remap = false,
         target = "Lnet/fabricmc/fabric/api/renderer/v1/model/FabricBakedModel;emitBlockQuads(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Ljava/util/function/Supplier;Lnet/fabricmc/fabric/api/renderer/v1/render/RenderContext;)V"
      )
   )
   private void mc2$popOwnModelData(CallbackInfoReturnable<Boolean> cir) {
      if (this.mc2$pushed) {
         this.mc2$pushed = false;

         try {
            mc2$popModelData.invoke(this.mc2$context());
         } catch (ReflectiveOperationException | RuntimeException e) {
            mc2$fail(e);
         }
      }
   }

   @ModifyExpressionValue(
      method = "lambda$render$0",
      require = 0,
      remap = false,
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lnet/minecraft/client/color/block/BlockColors;getColor(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;I)I"
      )
   )
   private int mc2$tintOnce(int color) {
      return this.mc2$indigo ? -1 : color;
   }

   @Unique
   private Object mc2$context() {
      if (mc2$unknown) {
         return null;
      }

      try {
         if (mc2$contextField == null) {
            mc2$contextField = this.getClass().getDeclaredField("context");
            mc2$contextField.setAccessible(true);
         }

         Object context = mc2$contextField.get(this);
         if (context == null) {
            return null;
         }

         if (context.getClass() != mc2$contextClass) {
            mc2$getModelData = context.getClass().getMethod("getModelData");
            mc2$pushModelData = context.getClass().getMethod("pushModelData", ModelData.class);
            mc2$popModelData = context.getClass().getMethod("popModelData");
            mc2$contextClass = context.getClass();
         }

         return context;
      } catch (NoSuchMethodException e) {
         return null;
      } catch (ReflectiveOperationException | RuntimeException e) {
         mc2$fail(e);
         return null;
      }
   }

   @Unique
   private static void mc2$fail(Exception e) {
      if (!mc2$unknown) {
         mc2$unknown = true;
         ModTemplate.LOGGER.warn("Could not hand the plant in Snow! Real Magic's snow its own model data: it is drawn as the snow draws it", e);
      }
   }
}

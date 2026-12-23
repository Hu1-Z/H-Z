package snownee.kiwi.mixin.customization.property_inject;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.kiwi.customization.block.KBlockSettings;

@Mixin(Builder.class)
public abstract class StateDefinitionBuilderMixin<O, S extends StateHolder<O, S>> {
   @Shadow
   public abstract Builder<O, S> add(Property<?>... var1);

   @Inject(method = "<init>", at = @At("RETURN"))
   private void kiwi$init(O pOwner, CallbackInfo ci) {
      if (pOwner instanceof Block block) {
         KBlockSettings settings = KBlockSettings.of(block);
         if (settings != null) {
            settings.injectProperties(block, (Builder<Block, BlockState>)this);
         }
      }
   }
}

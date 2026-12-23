package snownee.kiwi.mixin.customization;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import snownee.kiwi.customization.block.KBlockSettings;
import snownee.kiwi.customization.block.loader.BuiltInBlockTemplate;
import snownee.kiwi.customization.block.loader.InjectedCodec;
import snownee.kiwi.customization.duck.KBlockProperties;

@Mixin(Properties.class)
public class BlockPropertiesMixin implements KBlockProperties {
   @Unique
   private KBlockSettings settings;

   @Nullable
   @Override
   public KBlockSettings kiwi$getSettings() {
      return this.settings;
   }

   @Override
   public void kiwi$setSettings(KBlockSettings settings) {
      this.settings = settings;
   }

   @WrapOperation(
      method = "<clinit>",
      at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;unit(Ljava/util/function/Supplier;)Lcom/mojang/serialization/Codec;")
   )
   private static Codec<Properties> kiwi$injectCodec(Supplier<Properties> defaultValue, Operation<Codec<Properties>> original) {
      return new InjectedCodec<>((Codec<Properties>)original.call(new Object[]{defaultValue}), BuiltInBlockTemplate.PROPERTIES_INJECTOR);
   }
}

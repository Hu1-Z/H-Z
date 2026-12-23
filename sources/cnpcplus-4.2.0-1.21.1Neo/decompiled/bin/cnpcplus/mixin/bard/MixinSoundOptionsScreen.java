package bin.cnpcplus.mixin.bard;

import bin.cnpcplus.config.CnpcPlusConfig;
import java.util.Arrays;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.OptionInstance.UnitDouble;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SoundOptionsScreen.class, remap = false)
public class MixinSoundOptionsScreen {
   @Inject(method = "getAllSoundOptionsExceptMaster", at = @At("RETURN"), cancellable = true)
   private void cnpcplus$addBardSlider(CallbackInfoReturnable<OptionInstance<?>[]> cir) {
      OptionInstance<?>[] vanilla = (OptionInstance<?>[])cir.getReturnValue();
      if (vanilla != null) {
         OptionInstance<Double> bard = new OptionInstance(
            "options.cnpcplus.bardVolume",
            OptionInstance.noTooltip(),
            (component, value) -> component.copy().append(Component.literal(": " + Math.round(value * 100.0) + "%")),
            UnitDouble.INSTANCE,
            (Double)CnpcPlusConfig.BARD_VOLUME.get(),
            value -> CnpcPlusConfig.BARD_VOLUME.set(value)
         );
         OptionInstance<?>[] merged = Arrays.copyOf(vanilla, vanilla.length + 1);
         merged[vanilla.length] = bard;
         cir.setReturnValue(merged);
      }
   }
}

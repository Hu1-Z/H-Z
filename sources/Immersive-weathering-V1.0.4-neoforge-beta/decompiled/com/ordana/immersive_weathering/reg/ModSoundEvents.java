package com.ordana.immersive_weathering.reg;

import com.ordana.immersive_weathering.ImmersiveWeathering;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.NotNull;

public class ModSoundEvents {
   public static Supplier<SoundEvent> ICICLE_CRACK = registerSoundEvent("icicle_crack");

   public static void init() {
   }

   @NotNull
   private static RegSupplier<SoundEvent> registerSoundEvent(@NotNull String name) {
      ResourceLocation id = ImmersiveWeathering.res(name);
      return RegHelper.registerSound(id);
   }
}

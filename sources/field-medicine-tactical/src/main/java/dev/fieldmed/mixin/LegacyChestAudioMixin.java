package dev.fieldmed.mixin;
import dev.fieldmed.client.FieldMedicineClient;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** The former separate chest-break packet would play over the new prioritized cue. */
@Mixin(value=FieldMedicineClient.class,remap=false)
abstract class LegacyChestAudioMixin {
    @Inject(method="receive",at=@At("HEAD"),cancellable=true,require=1)
    private static void hzsurvival$chest(CompoundTag data,CallbackInfo ci){
        if(data.getBoolean("chestSound"))ci.cancel();
    }
}

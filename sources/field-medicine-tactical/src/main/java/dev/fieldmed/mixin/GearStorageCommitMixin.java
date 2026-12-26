package dev.fieldmed.mixin;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** FP's StorageSlot.setChanged is empty. Commit in-place count mutations
 * from quick moves/merges so they survive closing the backpack. */
@Pseudo
@Mixin(targets="com.raiiiden.fracturepoint.gear.GearMenu$StorageSlot",remap=false)
abstract class GearStorageCommitMixin {
    @Inject(method="setChanged",at=@At("HEAD"),require=0)
    private void fieldmed$persistCount(CallbackInfo ci){
        Slot slot=(Slot)(Object)this;
        if(slot.isActive())slot.set(slot.getItem().copy());
    }
}

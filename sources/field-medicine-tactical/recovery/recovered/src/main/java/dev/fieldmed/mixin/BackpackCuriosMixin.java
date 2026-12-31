package dev.fieldmed.mixin;

import java.util.List;
import com.raiiiden.fracturepoint.pack.GearCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** FP defaults to both "backpack" and "back". Restrict its own equip predicate too. */
@Pseudo
@Mixin(targets="com.raiiiden.fracturepoint.pack.ArmorDefinition",remap=false)
abstract class BackpackCuriosMixin {
    @Shadow public abstract GearCategory category();
    @Inject(method="curios()Ljava/util/List;",at=@At("HEAD"),cancellable=true)
    private void hzsurvival$onlyBackpack(CallbackInfoReturnable<List<String>> ci){
        if(category()==GearCategory.BACKPACK)ci.setReturnValue(List.of("backpack"));
    }
}

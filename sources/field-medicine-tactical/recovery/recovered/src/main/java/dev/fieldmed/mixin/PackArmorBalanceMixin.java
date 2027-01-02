package dev.fieldmed.mixin;

import dev.fieldmed.ArmorLoad;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.GearSpec;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Both PackEngine vanilla material and FracturePoint Curios read these accessors. */
@Pseudo
@Mixin(targets="com.raiiiden.packengine.pack.definition.ArmorDefinition",remap=false)
abstract class PackArmorBalanceMixin {
    @Unique private ArmorLoad.ArmorStats hzsurvival$stats(){
        if(!ModList.get().isLoaded("fracturepoint"))return null;
        ArmorDefinition definition=(ArmorDefinition)(Object)this;
        if(dev.fieldmed.ClothPocketCapacity.hzcloth(definition.namespace()))return null;
        GearSpec spec=definition.extension("fracturepoint",GearSpec.class);
        return spec==null?null:ArmorLoad.balanced(spec.category().name(),definition.id());
    }
    @Inject(method="armor()I",at=@At("HEAD"),cancellable=true,require=1)
    private void hzsurvival$armor(CallbackInfoReturnable<Integer> ci){
        var stats=hzsurvival$stats();
        if(stats!=null)ci.setReturnValue(stats.armor());
    }
    @Inject(method="toughness()F",at=@At("HEAD"),cancellable=true,require=1)
    private void hzsurvival$toughness(CallbackInfoReturnable<Float> ci){
        var stats=hzsurvival$stats();
        if(stats!=null)ci.setReturnValue(stats.toughness());
    }
}


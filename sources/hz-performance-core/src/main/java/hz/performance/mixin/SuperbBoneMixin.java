package hz.performance.mixin;

import hz.performance.animation.BoneNames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets="com.atsuishio.superbwarfare.client.ItemModelHelper",remap=false)
abstract class SuperbBoneMixin {
    @Unique private static final boolean hz$bones = Boolean.parseBoolean(System.getProperty("hz.superb.bones","true"));
    @Redirect(method={"splitBoneName","splitAndHideBone","splitAndHideBoneAmmoType"},
        at=@At(value="INVOKE",target="Ljava/lang/String;split(Ljava/lang/String;)[Ljava/lang/String;"),require=0)
    private static String[] hz$parts(String name, String regex) {
        return hz$bones ? BoneNames.split(name,regex) : name.split(regex);
    }
}

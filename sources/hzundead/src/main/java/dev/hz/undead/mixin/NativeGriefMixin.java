package dev.hz.undead.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The three legacy tree sweeps bypass the siege whitelist and claim protection. */
@Pseudo
@Mixin(targets={"net.petemc.mutantszombies.entity.ZombieBruteEntity",
        "net.petemc.mutantszombies.entity.MutantBruteEntity",
        "net.petemc.mutantszombies.entity.SpitterEntity"},remap=false)
abstract class NativeGriefMixin {
    @Redirect(method="tick()V",at=@At(value="INVOKE",target="Lnet/petemc/mutantszombies/config/Config;getZombieBrutesBreakLogsAndLeavesAroundThem()Z"),require=0,remap=false)
    private boolean hzundead$zombieBrute(){return false;}
    @Redirect(method="tick()V",at=@At(value="INVOKE",target="Lnet/petemc/mutantszombies/config/Config;getMutantBrutesBreakLogsAndLeavesAroundThem()Z"),require=0,remap=false)
    private boolean hzundead$mutantBrute(){return false;}
    @Redirect(method="tick()V",at=@At(value="INVOKE",target="Lnet/petemc/mutantszombies/config/Config;getSpittersBreakLogsAndLeavesAroundThem()Z"),require=0,remap=false)
    private boolean hzundead$spitter(){return false;}
}

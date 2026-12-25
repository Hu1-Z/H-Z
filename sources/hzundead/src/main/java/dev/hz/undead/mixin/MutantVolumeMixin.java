package dev.hz.undead.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets={"net.petemc.mutantszombies.entity.CrawlerEntity",
        "net.petemc.mutantszombies.entity.BlisterZombieEntity"},remap=false)
abstract class MutantVolumeMixin extends Monster {
    protected MutantVolumeMixin(EntityType<? extends Monster> type, Level level) {
        super(type,level);
    }

    // Ambient, hurt and death calls use the inherited voice volume. Alerts have their own gain.
    @Override protected float getSoundVolume() {
        return super.getSoundVolume()*1.4f;
    }

    // Both 1.3.1 entities supply this literal directly instead of consulting getSoundVolume().
    @ModifyConstant(method="playStepSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            constant=@Constant(floatValue=.15f),require=0,remap=false)
    private float hzundead$stepVolume(float volume) {
        return volume*1.4f;
    }
}

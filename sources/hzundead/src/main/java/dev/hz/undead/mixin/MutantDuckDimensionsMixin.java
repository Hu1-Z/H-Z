package dev.hz.undead.mixin;

import dev.hz.undead.MutantDuck;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets={"net.petemc.mutantszombies.entity.BlisterZombieEntity",
        "net.petemc.mutantszombies.entity.RottenMutantEntity",
        "net.petemc.mutantszombies.entity.SplitHeadZombieEntity"},remap=false)
abstract class MutantDuckDimensionsMixin extends Monster {
    protected MutantDuckDimensionsMixin(EntityType<? extends Monster> type,Level level){super(type,level);}
    @Override protected EntityDimensions getDefaultDimensions(Pose pose){
        EntityDimensions normal=super.getDefaultDimensions(pose);
        return pose==Pose.CROUCHING?MutantDuck.crouched(normal):normal;
    }
}

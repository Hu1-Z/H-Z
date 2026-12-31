package dev.fieldmed.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.fieldmed.HealthNetwork;
import dev.fieldmed.PlateStatus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value=HealthNetwork.class,remap=false)
abstract class PlateSnapshotMixin {
    @ModifyExpressionValue(method="sync",at=@At(value="INVOKE",target="Ldev/fieldmed/HealthState;snapshot()Lnet/minecraft/nbt/CompoundTag;"))
    private static CompoundTag fieldmed$plates(CompoundTag snapshot,ServerPlayer player,boolean force){
        PlateStatus.add(snapshot,player);
        return snapshot;
    }
}

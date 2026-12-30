package dev.hz.blood.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets="dev.fieldmed.HealthNetwork",remap=false)
public interface FieldNetworkInvoker {
    @Invoker(value="drip",remap=false)
    static void hz$drip(ServerPlayer player,int intensity){
        throw new AssertionError("FieldMedicine drip invoker not transformed");
    }
}

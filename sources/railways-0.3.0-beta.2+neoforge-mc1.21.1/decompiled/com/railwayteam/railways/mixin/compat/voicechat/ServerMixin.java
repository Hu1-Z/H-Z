package com.railwayteam.railways.mixin.compat.voicechat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.annotation.mixin.ConditionalMixin;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.content.conductor.ConductorPossessionController;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@ConditionalMixin(mods = Mods.VOICECHAT)
@Mixin(targets = "de.maxhenkel.voicechat.voice.server.Server")
public class ServerMixin {
   @WrapOperation(
      method = "processProximityPacket",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;position()Lnet/minecraft/world/phys/Vec3;")
   )
   private Vec3 useConductorSpyPosition(ServerPlayer instance, Operation<Vec3> original) {
      return ConductorPossessionController.isPossessingConductor(instance) ? instance.getCamera().position() : (Vec3)original.call(new Object[]{instance});
   }

   @WrapOperation(method = "processProximityPacket", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getUUID()Ljava/util/UUID;"))
   private UUID useConductorSpyUUID(ServerPlayer instance, Operation<UUID> original) {
      return ConductorPossessionController.isPossessingConductor(instance) ? instance.getCamera().getUUID() : (UUID)original.call(new Object[]{instance});
   }
}

package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.MarketCache;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.RoleTrader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RoleTrader.class, remap = false)
public abstract class MixinRoleTraderMarketCache {
   @Inject(method = "load(Lnoppes/npcs/roles/RoleTrader;Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private static void cnpcplus$cachedLoad(RoleTrader role, String name, CallbackInfo ci) {
      EntityNPCInterface npc = role.npc;
      if (npc == null || npc.level() == null || npc.level().isClientSide) {
         ci.cancel();
      } else if (name != null && !name.isEmpty()) {
         CompoundTag tag = MarketCache.load(name);
         if (tag != null) {
            role.readNBT(tag);
         }

         ci.cancel();
      } else {
         ci.cancel();
      }
   }

   @Inject(method = "save(Lnoppes/npcs/roles/RoleTrader;Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private static void cnpcplus$cachedSave(RoleTrader role, String name, CallbackInfo ci) {
      if (name != null && !name.isEmpty()) {
         MarketCache.store(name, role.writeNBT(new CompoundTag()));
         ci.cancel();
      } else {
         ci.cancel();
      }
   }
}

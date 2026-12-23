package bincnpc.gun.mixin.compat;

import bincnpc.gun.common.combat.CombatContext;
import bincnpc.gun.common.combat.CombatService;
import bincnpc.gun.compat.superb.SuperbAmmo;
import bincnpc.gun.gun.ammo.AmmoController;
import bincnpc.gun.gun.ammo.AmmoInventory;
import com.atsuishio.superbwarfare.data.gun.GunData;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.energy.IEnergyStorage;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.atsuishio.superbwarfare.data.gun.GunData", remap = false)
public abstract class SuperbAmmoMixin {
   @Unique
   private static final IEnergyStorage cnpcgun$infiniteEnergy = new IEnergyStorage() {
      public int receiveEnergy(int amount, boolean simulate) {
         return 0;
      }

      public int extractEnergy(int amount, boolean simulate) {
         return Math.max(0, amount);
      }

      public int getEnergyStored() {
         return Integer.MAX_VALUE;
      }

      public int getMaxEnergyStored() {
         return Integer.MAX_VALUE;
      }

      public boolean canExtract() {
         return true;
      }

      public boolean canReceive() {
         return false;
      }
   };

   @Inject(
      method = "getEnergyProvider(Lnet/minecraft/world/entity/Entity;)Lnet/neoforged/neoforge/energy/IEnergyStorage;",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void cnpcgun$energy(Entity entity, CallbackInfoReturnable<IEnergyStorage> cir) {
      if (entity instanceof EntityNPCInterface npc
         && CombatService.serverThread(npc)
         && CombatService.isControlled(npc)
         && CombatService.data(npc).config.bool("ammo.infinite")) {
         cir.setReturnValue(cnpcgun$infiniteEnergy);
      }
   }

   @Inject(method = "countBackupAmmo(Lnet/minecraft/world/entity/Entity;)I", at = @At("HEAD"), cancellable = true, require = 0)
   private void cnpcgun$count(Entity entity, CallbackInfoReturnable<Integer> cir) {
      if (entity instanceof EntityNPCInterface npc && CombatService.serverThread(npc) && CombatService.isControlled(npc)) {
         CombatContext context = new CombatContext(npc);
         if (context.config.bool("ammo.infinite")) {
            cir.setReturnValue(Integer.MAX_VALUE);
         } else if (SuperbAmmo.inventory((GunData)this)) {
            cir.setReturnValue(((GunData)this).countBackupAmmo(new AmmoInventory(npc, AmmoController.allowsItems(context))));
         }
      }
   }

   @Inject(method = "consumeBackupAmmo(Lnet/minecraft/world/entity/Entity;I)V", at = @At("HEAD"), cancellable = true, require = 0)
   private void cnpcgun$consume(Entity entity, int amount, CallbackInfo ci) {
      if (entity instanceof EntityNPCInterface npc && CombatService.serverThread(npc) && CombatService.isControlled(npc)) {
         CombatContext context = new CombatContext(npc);
         if (context.config.bool("ammo.infinite")) {
            ci.cancel();
         } else if (SuperbAmmo.inventory((GunData)this)) {
            ((GunData)this).consumeBackupAmmo(new AmmoInventory(npc, AmmoController.allowsItems(context)), amount);
            ci.cancel();
         }
      }
   }
}

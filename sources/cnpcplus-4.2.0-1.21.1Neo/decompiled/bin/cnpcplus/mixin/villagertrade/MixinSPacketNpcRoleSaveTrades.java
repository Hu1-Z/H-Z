package bin.cnpcplus.mixin.villagertrade;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.packets.server.SPacketNpcRoleSave;
import noppes.npcs.roles.RoleInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.cnpcplus.roles.RoleVillagerTrader;
import top.cnpcplus.villagertrade.TradeDataStore;

@Mixin(value = SPacketNpcRoleSave.class, remap = false)
public class MixinSPacketNpcRoleSaveTrades {
   @Redirect(method = "handle()V", at = @At(value = "INVOKE", target = "Lnoppes/npcs/roles/RoleInterface;load(Lnet/minecraft/nbt/CompoundTag;)V"), require = 1)
   private void cnpcplus$saveTrades(RoleInterface role, CompoundTag tag) {
      if (tag != null) {
         if (role instanceof RoleVillagerTrader trader) {
            if (tag.contains("CNPCPlusVillagerTrades", 10)) {
               CompoundTag data = tag.getCompound("CNPCPlusVillagerTrades");
               if (data.getList("Trades", 10).size() <= 256) {
                  trader.saveTrades(TradeDataStore.parseTrades(role.npc.level().registryAccess(), data));
               }
            }
         } else {
            role.load(tag);
         }
      }
   }
}

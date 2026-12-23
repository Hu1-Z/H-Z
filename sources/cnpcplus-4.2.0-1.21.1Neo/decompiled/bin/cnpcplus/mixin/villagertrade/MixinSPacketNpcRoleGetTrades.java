package bin.cnpcplus.mixin.villagertrade;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.packets.server.SPacketNpcRoleGet;
import noppes.npcs.roles.RoleInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.cnpcplus.roles.RoleVillagerTrader;
import top.cnpcplus.roles.TradeData;
import top.cnpcplus.villagertrade.TradeDataStore;

@Mixin(value = SPacketNpcRoleGet.class, remap = false)
public class MixinSPacketNpcRoleGetTrades {
   @Redirect(
      method = "handle()V",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/roles/RoleInterface;save(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;"),
      require = 1
   )
   private CompoundTag cnpcplus$sendTrades(RoleInterface role, CompoundTag tag) {
      if (role instanceof RoleVillagerTrader trader) {
         List<TradeData> trades = trader.getTrades();
         role.save(tag);
         tag.put("CNPCPlusVillagerTrades", TradeDataStore.encodeTrades(role.npc.level().registryAccess(), trades));
         return tag;
      } else {
         return role.save(tag);
      }
   }
}

package bin.cnpcplus.mixin.trader;

import bin.cnpcplus.trader.TraderPager;
import bin.cnpcplus.trader.network.PacketTraderPageSync;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.containers.ContainerNPCTrader;
import noppes.npcs.containers.ContainerNPCTraderSetup;
import noppes.npcs.roles.RoleTrader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {ContainerNPCTrader.class, ContainerNPCTraderSetup.class}, remap = false)
public class MixinContainerNPCTraderSync {
   @Inject(method = "<init>", at = @At("TAIL"))
   private void cnpcplus$syncPage(int containerId, Inventory player, int entityId, CallbackInfo ci) {
      if (player.player instanceof ServerPlayer sp) {
         RoleTrader role;
         if (this instanceof ContainerNPCTraderSetup setup) {
            role = setup.role;
         } else {
            role = ((ContainerNPCTrader)this).role;
         }

         TraderPager.resetToFirstPage(role);
         ((AbstractContainerMenu)this).broadcastChanges();
         PacketDistributor.sendToPlayer(sp, new PacketTraderPageSync(TraderPager.getPage(role)), new CustomPacketPayload[0]);
      }
   }
}

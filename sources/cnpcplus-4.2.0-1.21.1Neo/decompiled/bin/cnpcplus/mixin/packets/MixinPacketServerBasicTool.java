package bin.cnpcplus.mixin.packets;

import net.minecraft.world.item.ItemStack;
import noppes.npcs.packets.PacketServerBasic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PacketServerBasic.class, remap = false)
public class MixinPacketServerBasicTool {
   @Redirect(
      method = "handle(Lnoppes/npcs/packets/PacketServerBasic;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/level/ServerPlayer;)V",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/packets/PacketServerBasic;toolAllowed(Lnet/minecraft/world/item/ItemStack;)Z"),
      remap = false
   )
   private static boolean cnpcplus$skipToolCheck(PacketServerBasic instance, ItemStack item) {
      return true;
   }
}

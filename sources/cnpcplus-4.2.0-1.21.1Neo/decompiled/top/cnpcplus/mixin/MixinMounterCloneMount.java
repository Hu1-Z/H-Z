package top.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import noppes.npcs.controllers.ServerCloneController;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.packets.PacketServerBasic;
import noppes.npcs.packets.server.SPacketToolMounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.clone.CloneMounts;

@Mixin(value = SPacketToolMounter.class, remap = false)
public abstract class MixinMounterCloneMount extends PacketServerBasic {
   @Shadow
   private int type;
   @Shadow
   private String name;
   @Shadow
   private int tab;
   @Shadow
   private CompoundTag compound;

   @Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$mountWholeClone(CallbackInfo ci) {
      if (this.type == 0 || this.type == 1) {
         ci.cancel();
         Entity vehicle = PlayerData.get(this.player).mounted;
         if (vehicle != null) {
            CompoundTag tag = this.type == 0
               ? this.compound
               : ServerCloneController.Instance.getCloneData(this.player.createCommandSourceStack(), this.name, this.tab);
            if (CloneMounts.spawn(tag, vehicle.getX(), vehicle.getY(), vehicle.getZ(), this.player.level(), vehicle) == null) {
               this.player.sendSystemMessage(Component.translatable("cnpcplus.clone.mountSpawnFailed"));
            }
         }
      }
   }
}

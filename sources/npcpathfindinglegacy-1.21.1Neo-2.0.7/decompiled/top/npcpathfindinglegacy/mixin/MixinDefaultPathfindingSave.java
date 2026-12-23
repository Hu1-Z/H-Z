package top.npcpathfindinglegacy.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import noppes.npcs.CustomNpcsPermissions;
import noppes.npcs.constants.EnumMenuType;
import noppes.npcs.packets.PacketServerBasic;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.client.PacketGuiData;
import noppes.npcs.packets.server.SPacketMenuSave;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.npcpathfindinglegacy.pathfinding.DefaultPathfinding;

@Mixin(value = SPacketMenuSave.class, remap = false)
public abstract class MixinDefaultPathfindingSave extends PacketServerBasic {
   @Shadow
   private EnumMenuType type;
   @Shadow
   private CompoundTag data;

   @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
   private void npcpathfindinglegacy$saveDefault(CallbackInfo ci) {
      if (this.type == EnumMenuType.AI && this.data != null && this.data.contains("NPC_SetDefaultPathfinding")) {
         ci.cancel();
         if (this.data.contains("NPC_SetDefaultPathfinding", 3)) {
            if (this.player != null && this.npc != null && this.npc.level() instanceof ServerLevel level && level.getServer().isSameThread()) {
               DefaultPathfinding defaults = DefaultPathfinding.get(level);
               if (!CustomNpcsPermissions.hasPermission(this.player, CustomNpcsPermissions.NPC_CREATE)) {
                  this.npcpathfindinglegacy$replyDefault(defaults.mode());
               } else {
                  int mode = this.data.getInt("NPC_SetDefaultPathfinding");
                  if (mode >= 0 && mode <= 7) {
                     defaults.setMode(mode);
                     this.npcpathfindinglegacy$replyDefault(defaults.mode());
                     this.player.sendSystemMessage(Component.translatable("npcpathfindinglegacy.gui.default_saved"));
                  }
               }
            }
         }
      }
   }

   private void npcpathfindinglegacy$replyDefault(int mode) {
      CompoundTag reply = new CompoundTag();
      reply.putInt("NPC_DefaultPathfindingMode", mode);
      Packets.send(this.player, new PacketGuiData(reply));
   }
}

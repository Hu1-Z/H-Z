package top.cnpcplus.mixin;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import noppes.npcs.controllers.TransportController;
import noppes.npcs.controllers.data.TransportCategory;
import noppes.npcs.controllers.data.TransportLocation;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.RoleTransporter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.transport.TransportLocationIndex;
import top.cnpcplus.transport.TransportOwnership;
import top.cnpcplus.transport.TransportVisualMeta;
import top.cnpcplus.transport.network.PacketTransportMetaResponse;

@Mixin(value = TransportController.class, remap = false)
public abstract class MixinTransportControllerLocationIndex {
   @Shadow
   private HashMap<Integer, TransportLocation> locations;
   @Shadow
   public HashMap<Integer, TransportCategory> categories;

   @Shadow
   public abstract void saveCategories();

   @Shadow
   public abstract boolean containsLocationName(String var1);

   @Shadow
   private int getUniqueIdLocation() {
      throw new AssertionError();
   }

   @Inject(method = "setLocation", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$setLocation(TransportLocation location, CallbackInfo ci) {
      TransportLocationIndex.put(this.locations, this.categories, location);
      ci.cancel();
   }

   @Inject(method = "saveLocation", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$saveLocation(
      int categoryId, CompoundTag tag, ServerPlayer player, EntityNPCInterface npc, CallbackInfoReturnable<TransportLocation> cir
   ) {
      TransportCategory category = this.categories.get(categoryId);
      if (category != null && tag != null && npc != null && npc.role instanceof RoleTransporter role) {
         TransportLocation previous = role.getLocation();
         UUID owner = previous == null ? null : TransportOwnership.owner(previous);
         TransportLocation location = new TransportLocation();
         location.readNBT(tag);
         location.category = category;
         location.id = previous == null || owner != null && !owner.equals(npc.getUUID()) ? -1 : previous.id;
         if (location.id < 0 || !previous.name.equals(location.name)) {
            while (this.containsLocationName(location.name)) {
               location.name = location.name + "_";
            }
         }

         if (location.id < 0) {
            location.id = this.getUniqueIdLocation();
         }

         ((TransportVisualMeta)location).cnpcplus$setOwner(npc.getUUID());
         TransportLocationIndex.put(this.locations, this.categories, location);
         this.saveCategories();
         cir.setReturnValue(location);
      } else {
         cir.setReturnValue(null);
      }
   }

   @Inject(method = "removeLocation", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$removeEveryIndex(int id, CallbackInfoReturnable<TransportLocation> cir) {
      TransportLocation removed = TransportLocationIndex.remove(this.locations, this.categories, id);
      if (removed != null) {
         this.saveCategories();
      }

      this.cnpcplus$notifyDeleted(new int[]{id});
      cir.setReturnValue(removed);
   }

   @Inject(method = "removeCategory", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$removeCategory(int id, CallbackInfo ci) {
      ci.cancel();
      TransportCategory category = this.categories.get(id);
      if (this.categories.size() != 1 && category != null) {
         LinkedHashSet<Integer> ids = new LinkedHashSet<>(category.locations.keySet());

         for (TransportLocation location : this.locations.values()) {
            if (location.category == category) {
               ids.add(location.id);
            }
         }

         for (int location : ids) {
            TransportLocationIndex.remove(this.locations, this.categories, location);
         }

         this.categories.remove(id);
         this.saveCategories();
         this.cnpcplus$notifyDeleted(ids.stream().mapToInt(Integer::intValue).toArray());
      }
   }

   @Unique
   private void cnpcplus$notifyDeleted(int[] ids) {
      MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
      if (server != null && ids.length != 0) {
         CompoundTag update = new CompoundTag();
         update.putIntArray("Deleted", ids);

         for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (NetworkRegistry.hasChannel(player.connection, PacketTransportMetaResponse.TYPE.id())) {
               PacketDistributor.sendToPlayer(player, new PacketTransportMetaResponse(update, true), new CustomPacketPayload[0]);
            }
         }
      }
   }
}

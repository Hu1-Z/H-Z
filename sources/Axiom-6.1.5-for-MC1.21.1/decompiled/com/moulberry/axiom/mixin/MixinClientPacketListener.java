package com.moulberry.axiom.mixin;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.HotbarManager;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.capabilities.NoClip;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.render.BiomeOverlayRenderer;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.axiom.render.CollisionMeshOverlayRenderer;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2535;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2666;
import net.minecraft.class_2672;
import net.minecraft.class_2678;
import net.minecraft.class_2724;
import net.minecraft.class_2735;
import net.minecraft.class_2739;
import net.minecraft.class_310;
import net.minecraft.class_4050;
import net.minecraft.class_5321;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_8212;
import net.minecraft.class_8673;
import net.minecraft.class_8675;
import net.minecraft.class_5455.class_6890;
import net.minecraft.class_8212.class_8213;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public abstract class MixinClientPacketListener extends class_8673 {
   @Shadow
   private class_638 field_3699;

   @Shadow
   public abstract class_6890 method_29091();

   protected MixinClientPacketListener(class_310 minecraft, class_2535 connection, class_8675 commonListenerCookie) {
      super(minecraft, connection, commonListenerCookie);
   }

   @Inject(method = "method_52798", at = @At("HEAD"))
   public void handleConfigurationStart(CallbackInfo ci) {
      if (this.field_45588.method_18854()) {
         HotbarManager.unload(this.method_29091());
      }
   }

   @Inject(method = "method_11135", at = @At("RETURN"))
   public void handleSetCarriedItem(class_2735 clientboundSetCarriedItemPacket, CallbackInfo ci) {
      BuilderToolManager.setToolSlotActive(false);
      DisplayEntityManipulator.disableActive();
      MarkerEntityManipulator.disableActive();
   }

   @Inject(method = "method_11093", at = @At("RETURN"))
   public void handleSetEntityData(class_2739 clientboundSetEntityDataPacket, CallbackInfo ci) {
      class_746 player = this.field_45588.field_1724;
      if (player.method_5628() == clientboundSetEntityDataPacket.comp_1127() && NoClip.canNoClip(player) && player.method_18376() != class_4050.field_18076) {
         player.method_18380(class_4050.field_18076);
      }
   }

   @Inject(
      method = "method_11117",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_310;method_1481(Lnet/minecraft/class_638;Lnet/minecraft/class_434$class_9678;)V",
         shift = Shift.AFTER
      )
   )
   public void handleRespawn(class_2724 clientboundRespawnPacket, CallbackInfo ci) {
      class_5321<class_1937> resourceKey = clientboundRespawnPacket.comp_1728().comp_1554();
      Axiom.getInstance().dimensionChanged(resourceKey);
   }

   @Inject(method = "method_11120", at = @At("RETURN"))
   public void handleLogin(class_2678 clientboundLoginPacket, CallbackInfo ci) {
      class_5321<class_1937> resourceKey = clientboundLoginPacket.comp_1727().comp_1554();
      Axiom.getInstance().dimensionChanged(resourceKey);
   }

   @Inject(method = "method_11128", at = @At("RETURN"))
   public void handleLevelChunkWithLight(class_2672 packet, CallbackInfo ci) {
      int minSection = this.field_3699.method_32891();
      int maxSection = this.field_3699.method_31597() - 1;

      for (int y = minSection; y <= maxSection; y++) {
         ChunkRenderOverrider.invalidateChunkSection(packet.method_11523(), y, packet.method_11524());
      }

      BiomeOverlayRenderer.INSTANCE.markDirty(packet.method_11523(), packet.method_11524());
      BiomeOverlayRenderer.INSTANCE.markDirty(packet.method_11523() + 1, packet.method_11524());
      BiomeOverlayRenderer.INSTANCE.markDirty(packet.method_11523() - 1, packet.method_11524());
      BiomeOverlayRenderer.INSTANCE.markDirty(packet.method_11523(), packet.method_11524() + 1);
      BiomeOverlayRenderer.INSTANCE.markDirty(packet.method_11523(), packet.method_11524() - 1);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(packet.method_11523(), packet.method_11524());
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(packet.method_11523() + 1, packet.method_11524());
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(packet.method_11523() - 1, packet.method_11524());
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(packet.method_11523(), packet.method_11524() + 1);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(packet.method_11523(), packet.method_11524() - 1);
   }

   @Inject(method = "method_49631", at = @At("RETURN"))
   public void handleChunksBiomes(class_8212 packet, CallbackInfo ci) {
      for (class_8213 chunkBiomeDatum : packet.comp_1313()) {
         class_1923 pos = chunkBiomeDatum.comp_1314();
         BiomeOverlayRenderer.INSTANCE.markDirty(pos.field_9181, pos.field_9180);
         BiomeOverlayRenderer.INSTANCE.markDirty(pos.field_9181 + 1, pos.field_9180);
         BiomeOverlayRenderer.INSTANCE.markDirty(pos.field_9181 - 1, pos.field_9180);
         BiomeOverlayRenderer.INSTANCE.markDirty(pos.field_9181, pos.field_9180 + 1);
         BiomeOverlayRenderer.INSTANCE.markDirty(pos.field_9181, pos.field_9180 - 1);
      }
   }

   @Inject(method = "method_11107", at = @At("RETURN"))
   public void handleForgetLevelChunk(class_2666 packet, CallbackInfo ci) {
      BiomeOverlayRenderer.INSTANCE.forgetChunk(packet.comp_1726().field_9181, packet.comp_1726().field_9180);
      CollisionMeshOverlayRenderer.INSTANCE.forgetChunk(packet.comp_1726().field_9181, packet.comp_1726().field_9180);
   }

   @Inject(method = "method_11136", at = @At("RETURN"))
   public void handleBlockUpdate(class_2626 packet, CallbackInfo ci) {
      ChunkRenderOverrider.invalidateChunkSection(
         packet.method_11309().method_10263() >> 4, packet.method_11309().method_10264() >> 4, packet.method_11309().method_10260() >> 4
      );
      int chunkX = packet.method_11309().method_10263() >> 4;
      int chunkZ = packet.method_11309().method_10260() >> 4;
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX, chunkZ);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX + 1, chunkZ);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX - 1, chunkZ);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX, chunkZ + 1);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX, chunkZ - 1);
   }

   @Inject(method = "method_11100", at = @At("RETURN"))
   public void handleChunkBlocksUpdate(class_2637 packet, CallbackInfo ci) {
      ChunkRenderOverrider.invalidateChunkSection(packet.field_26345.method_18674(), packet.field_26345.method_18683(), packet.field_26345.method_18687());
      int chunkX = packet.field_26345.method_18674();
      int chunkZ = packet.field_26345.method_18687();
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX, chunkZ);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX + 1, chunkZ);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX - 1, chunkZ);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX, chunkZ + 1);
      CollisionMeshOverlayRenderer.INSTANCE.markDirty(chunkX, chunkZ - 1);
   }
}

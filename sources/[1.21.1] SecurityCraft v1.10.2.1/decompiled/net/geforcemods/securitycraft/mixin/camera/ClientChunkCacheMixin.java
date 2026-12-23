package net.geforcemods.securitycraft.mixin.camera;

import java.util.function.Consumer;
import net.geforcemods.securitycraft.entity.camera.CameraClientChunkCacheExtension;
import net.geforcemods.securitycraft.entity.camera.FrameFeedHandler;
import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.geforcemods.securitycraft.misc.IChunkStorageProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientChunkCache.Storage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData.BlockEntityTagOutput;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientChunkCache.class, priority = 1100)
public abstract class ClientChunkCacheMixin implements IChunkStorageProvider {
   @Shadow
   volatile Storage storage;
   @Shadow
   @Final
   ClientLevel level;

   @Inject(method = "drop", at = @At("HEAD"))
   private void securitycraft$onDrop(ChunkPos pos, CallbackInfo ci) {
      int renderDistance = (Integer)Minecraft.getInstance().options.renderDistance().get();
      Entity cameraEntity = Minecraft.getInstance().cameraEntity;
      if ((!(cameraEntity instanceof SecurityCamera) || pos.getChessboardDistance(cameraEntity.chunkPosition()) > renderDistance + 1)
         && !FrameFeedHandler.shouldAddChunk(pos, renderDistance)) {
         CameraClientChunkCacheExtension.drop(this.level, pos);
      }
   }

   @Inject(method = "replaceWithPacketData", at = @At("HEAD"), cancellable = true)
   private void securitycraft$onReplaceChunk(
      int x, int z, FriendlyByteBuf buffer, CompoundTag chunkTag, Consumer<BlockEntityTagOutput> tagOutputConsumer, CallbackInfoReturnable<LevelChunk> cir
   ) {
      int renderDistance = (Integer)Minecraft.getInstance().options.renderDistance().get();
      Entity cameraEntity = Minecraft.getInstance().cameraEntity;
      ChunkPos pos = new ChunkPos(x, z);
      boolean isInPlayerRange = this.storage.inRange(x, z);
      boolean shouldAddChunk = false;
      if (cameraEntity instanceof SecurityCamera && pos.getChessboardDistance(cameraEntity.chunkPosition()) <= renderDistance + 1) {
         shouldAddChunk = true;
      } else {
         shouldAddChunk = FrameFeedHandler.shouldAddChunk(pos, renderDistance);
      }

      if (shouldAddChunk) {
         LevelChunk newChunk = CameraClientChunkCacheExtension.replaceWithPacketData(
            this.level, x, z, new FriendlyByteBuf(buffer.copy()), chunkTag, tagOutputConsumer
         );
         if (!isInPlayerRange) {
            cir.setReturnValue(newChunk);
         }
      }
   }

   @Inject(
      method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/LevelChunk;",
      at = @At("TAIL"),
      cancellable = true
   )
   private void securitycraft$onGetChunk(int x, int z, ChunkStatus requiredStatus, boolean requireChunk, CallbackInfoReturnable<LevelChunk> cir) {
      if (!this.storage.inRange(x, z)) {
         LevelChunk chunk = CameraClientChunkCacheExtension.getChunk(x, z);
         if (chunk != null) {
            cir.setReturnValue(chunk);
         }
      }
   }
}

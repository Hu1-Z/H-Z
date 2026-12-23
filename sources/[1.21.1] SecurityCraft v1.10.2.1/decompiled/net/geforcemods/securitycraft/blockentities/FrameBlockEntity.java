package net.geforcemods.securitycraft.blockentities;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.FrameBlock;
import net.geforcemods.securitycraft.components.NamedPositions;
import net.geforcemods.securitycraft.entity.camera.FrameFeedHandler;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.network.server.SyncFrame;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;

public class FrameBlockEntity extends CustomizableBlockEntity implements ITickingBlockEntity {
   private final Option.DisabledOption disabled = new Option.DisabledOption(false);
   private final Option.IntOption chunkLoadingDistance = new Option.IntOption("chunkLoadingDistance", 16, 2, 32, 1);
   private List<NamedPositions.Entry> cameraPositions = new ArrayList<>();
   private GlobalPos currentCameraPosition;
   private GlobalPos newCameraPosition;
   private boolean activatedByRedstone = false;
   private boolean clientInteracted;
   private boolean switchCamera;

   public FrameBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.FRAME_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (this.activatedByRedstone) {
         boolean wasPowered = (Boolean)state.getValue(FrameBlock.POWERED);
         if (level.isClientSide && !wasPowered && this.clientInteracted) {
            this.switchCameraOnClient(this.currentCameraPosition, true);
         } else if (!level.isClientSide) {
            boolean hasNeighborSignal = level.hasNeighborSignal(pos);
            if (wasPowered && !hasNeighborSignal) {
               this.disableCameraFeedOnServer(this.currentCameraPosition);
            }

            if (wasPowered != hasNeighborSignal) {
               level.setBlockAndUpdate(pos, (BlockState)state.setValue(FrameBlock.POWERED, hasNeighborSignal));
            }
         }
      }

      if (this.switchCamera) {
         this.switchCamera = false;
         if (!level.isClientSide) {
            this.disableCameraFeedOnServer(this.newCameraPosition);
         } else {
            this.switchCameraOnClient(this.newCameraPosition, true);
         }
      }
   }

   public void setRemoved() {
      super.setRemoved();
      if (this.currentCameraPosition != null) {
         if (!this.level.isClientSide) {
            if (this.level.isLoaded(this.worldPosition)) {
               this.disableCameraFeedOnServer(this.currentCameraPosition);
            }
         } else if (this.clientInteracted) {
            this.switchCameraOnClient(this.currentCameraPosition, true);
            PacketDistributor.sendToServer(
               new SyncFrame(
                  this.getBlockPos(), FrameFeedHandler.getFrameFeedViewDistance(this), Optional.empty(), Optional.ofNullable(this.currentCameraPosition), true
               ),
               new CustomPacketPayload[0]
            );
         }
      }
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      if (tag.contains("cameras")) {
         ListTag cameras = tag.getList("cameras", 10);
         this.cameraPositions.clear();

         for (int i = 0; i < cameras.size(); i++) {
            CompoundTag cameraTag = cameras.getCompound(i);
            this.cameraPositions
               .add(cameraTag.isEmpty() ? null : (NamedPositions.Entry)NamedPositions.Entry.CODEC.parse(NbtOps.INSTANCE, cameraTag).getOrThrow());
         }
      }

      GlobalPos newCameraPos;
      if (tag.contains("current_camera")) {
         newCameraPos = (GlobalPos)GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("current_camera")).getOrThrow();
      } else {
         newCameraPos = null;
      }

      if (this.currentCameraPosition == null && newCameraPos != null || this.currentCameraPosition != null && !this.currentCameraPosition.equals(newCameraPos)) {
         this.switchCamera = true;
         this.newCameraPosition = newCameraPos;
      }

      this.activatedByRedstone = this.isModuleEnabled(ModuleType.REDSTONE);
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      ListTag camerasTag = new ListTag();

      for (NamedPositions.Entry camera : this.cameraPositions) {
         camerasTag.add(camera == null ? new CompoundTag() : (Tag)NamedPositions.Entry.CODEC.encodeStart(NbtOps.INSTANCE, camera).getOrThrow());
      }

      tag.put("cameras", camerasTag);
      if (this.currentCameraPosition != null) {
         tag.put("current_camera", (Tag)GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.currentCameraPosition).getOrThrow());
      }
   }

   public boolean applyCameraPositions(ItemStack cameraMonitor) {
      if (cameraMonitor.has(SCContent.BOUND_CAMERAS)) {
         List<NamedPositions.Entry> newCameraPositions = ((NamedPositions)cameraMonitor.get(SCContent.BOUND_CAMERAS)).positions();
         if (!this.cameraPositions.equals(newCameraPositions)) {
            this.cameraPositions = new ArrayList<>(newCameraPositions);
            this.setChanged();
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
            return true;
         }
      }

      return false;
   }

   public List<NamedPositions.Entry> getCameraPositions() {
      return this.cameraPositions;
   }

   public void removeCameraOnClient(GlobalPos cameraPos) {
      this.removeCamera(cameraPos);
      if (cameraPos == this.currentCameraPosition) {
         FrameFeedHandler.removeFrameLink(this.currentCameraPosition, this);
         this.currentCameraPosition = null;
      }

      PacketDistributor.sendToServer(
         new SyncFrame(
            this.getBlockPos(), FrameFeedHandler.getFrameFeedViewDistance(this), Optional.of(cameraPos), Optional.ofNullable(this.currentCameraPosition), false
         ),
         new CustomPacketPayload[0]
      );
   }

   public void removeCamera(GlobalPos cameraPos) {
      for (int i = 0; i < this.cameraPositions.size(); i++) {
         NamedPositions.Entry entry = this.cameraPositions.get(i);
         if (entry != null && entry.globalPos().equals(cameraPos)) {
            this.cameraPositions.set(i, null);
            break;
         }
      }

      if (this.cameraPositions.stream().allMatch(Objects::isNull)) {
         this.cameraPositions = new ArrayList<>();
      }

      this.setChanged();
      this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
   }

   public void setCameraOnClientAndUpdate(GlobalPos camera) {
      this.switchCameraOnClient(camera, false);
      PacketDistributor.sendToServer(
         new SyncFrame(
            this.getBlockPos(), FrameFeedHandler.getFrameFeedViewDistance(this), Optional.empty(), Optional.ofNullable(this.currentCameraPosition), false
         ),
         new CustomPacketPayload[0]
      );
   }

   public void disableCameraFeedOnServer(GlobalPos newCameraPos) {
      this.switchCameraOnServer(newCameraPos, null, 0, true);
   }

   public void unsetCurrentCameraOnServer() {
      this.switchCameraOnServer(null, null, 0, false);
   }

   public void switchCameraOnServer(GlobalPos newCameraPos, Player player, int requestedRenderDistance, boolean disableNewCamera) {
      if (!this.level.isClientSide) {
         GlobalPos previousCameraPos = this.getCurrentCamera();
         this.setCurrentCamera(newCameraPos);
         if (previousCameraPos != null && this.level.getBlockEntity(previousCameraPos.pos()) instanceof SecurityCameraBlockEntity previousCamera) {
            if (previousCameraPos.equals(newCameraPos) && (player != null || !disableNewCamera)) {
               if (disableNewCamera) {
                  previousCamera.unlinkFrameForPlayer(player.getUUID(), this.worldPosition);
               }
            } else {
               previousCamera.unlinkFrameForAllPlayers(this.worldPosition);
            }
         }

         if (player instanceof ServerPlayer serverPlayer && !disableNewCamera && newCameraPos != null) {
            if (!(
               this.level.dimension() == newCameraPos.dimension()
                  && this.level.getBlockEntity(newCameraPos.pos()) instanceof SecurityCameraBlockEntity newCamera
            )) {
               PlayerUtils.sendMessageToPlayer(
                  player,
                  Utils.localize(((FrameBlock)SCContent.FRAME.get()).getDescriptionId()),
                  Utils.localize("messages.securitycraft:cameraMonitor.cameraNotAvailable", newCameraPos.pos()),
                  ChatFormatting.RED
               );
            } else if (!newCameraPos.equals(previousCameraPos) || !newCamera.isFrameLinked(player, this.worldPosition)) {
               if (this.redstoneSignalDisabled()) {
                  PlayerUtils.sendMessageToPlayer(
                     player,
                     Utils.localize(((FrameBlock)SCContent.FRAME.get()).getDescriptionId()),
                     Utils.localize("messages.securitycraft:frame.noRedstoneSignal", newCameraPos.pos()),
                     ChatFormatting.RED
                  );
               } else {
                  newCamera.linkFrameForPlayer(
                     serverPlayer,
                     this.worldPosition,
                     Mth.clamp(
                        requestedRenderDistance,
                        2,
                        Math.min(
                           this.getChunkLoadingDistanceOption(),
                           Math.min((Integer)ConfigHandler.SERVER.frameFeedViewDistance.get(), serverPlayer.server.getPlayerList().getViewDistance())
                        )
                     )
                  );
               }
            }
         }

         this.setChanged();
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      }
   }

   public void switchCameraOnClient(GlobalPos newCameraPos, boolean disableNewCamera) {
      if (this.level.isClientSide) {
         GlobalPos previousCameraPos = this.getCurrentCamera();
         this.setCurrentCamera(newCameraPos);
         if (previousCameraPos != null) {
            FrameFeedHandler.removeFrameLink(previousCameraPos, this);
         }

         if (newCameraPos != null && !disableNewCamera) {
            FrameFeedHandler.addFrameLink(this, newCameraPos);
            this.clientInteracted = true;
         } else if (disableNewCamera) {
            this.clientInteracted = false;
         }
      }
   }

   public boolean hasClientInteracted() {
      return this.clientInteracted;
   }

   public void setCurrentCamera(GlobalPos camera) {
      this.currentCameraPosition = camera;
      this.setChanged();
   }

   public GlobalPos getCurrentCamera() {
      return this.currentCameraPosition;
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   public int getChunkLoadingDistanceOption() {
      return (Integer)this.chunkLoadingDistance.get();
   }

   public boolean redstoneSignalDisabled() {
      return this.activatedByRedstone && !(Boolean)this.getBlockState().getValue(FrameBlock.POWERED);
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.disabled, this.chunkLoadingDistance};
   }

   @Override
   public <T> void onOptionChanged(Option<T> option) {
      if (!this.level.isClientSide
         && (option.getName().equals(this.disabled.getName()) && (Boolean)this.disabled.get() || option.getName().equals(this.chunkLoadingDistance.getName()))) {
         this.unsetCurrentCameraOnServer();
      }
   }

   @Override
   public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleInserted(stack, module, toggled);
      if (module == ModuleType.REDSTONE) {
         this.activatedByRedstone = true;
         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(FrameBlock.POWERED, true));
         this.setChanged();
      }
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleRemoved(stack, module, toggled);
      if (module == ModuleType.ALLOWLIST && !this.level.isClientSide) {
         this.unsetCurrentCameraOnServer();
      } else if (module == ModuleType.REDSTONE) {
         this.activatedByRedstone = false;
         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(FrameBlock.POWERED, false));
         this.setChanged();
      }
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST, ModuleType.REDSTONE};
   }
}

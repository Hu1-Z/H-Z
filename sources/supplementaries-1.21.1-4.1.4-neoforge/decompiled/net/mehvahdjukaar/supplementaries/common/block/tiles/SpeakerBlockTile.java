package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.block.IOneUserInteractable;
import net.mehvahdjukaar.moonlight.api.client.IScreenProvider;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.screens.SpeakerBlockScreen;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpeakerBlock;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundPlaySpeakerMessagePacket;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SpeakerBlockTile extends BlockEntity implements Nameable, IOneUserInteractable, IScreenProvider {
   public Object ccHack = null;
   private Component message = Component.empty();
   private Component filteredMessage = Component.empty();
   private SpeakerBlockTile.Mode mode = SpeakerBlockTile.Mode.CHAT;
   private double volume = CommonConfigs.Redstone.SPEAKER_RANGE.get().intValue();
   private Component customName;
   @Nullable
   private UUID playerWhoMayEdit = null;

   public SpeakerBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.SPEAKER_BLOCK_TILE.get(), pos, state);
   }

   public Component getName() {
      return this.customName != null ? this.customName : this.getDefaultName();
   }

   public Component getCustomName() {
      return this.customName;
   }

   public void setCustomName(Component name) {
      this.customName = name;
   }

   public Component getDefaultName() {
      return this.getBlockState().getBlock().getName();
   }

   public double getVolume() {
      return this.volume;
   }

   public void setVolume(double volume) {
      this.volume = Math.clamp(volume, 0.0, CommonConfigs.Redstone.SPEAKER_RANGE.get().intValue());
   }

   public SpeakerBlockTile.Mode getMode() {
      return this.mode;
   }

   public void setMode(SpeakerBlockTile.Mode mode) {
      if (mode == SpeakerBlockTile.Mode.NARRATOR && !CommonConfigs.Redstone.SPEAKER_NARRATOR.get()) {
         mode = SpeakerBlockTile.Mode.CHAT;
      }

      this.mode = mode;
   }

   public Component getMessage(boolean filtered) {
      return filtered ? this.filteredMessage : this.message;
   }

   public void setMessage(Component message) {
      this.setMessage(message, message);
   }

   public void setMessage(Component message, Component filteredMessage) {
      int maxLength = CommonConfigs.Redstone.SPEAKER_BLOCK_MAX_TEXT.get();
      this.message = MiscUtils.truncateComponent(message, maxLength);
      this.filteredMessage = MiscUtils.truncateComponent(filteredMessage, maxLength);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("CustomName", 8)) {
         this.customName = Serializer.fromJson(tag.getString("CustomName"), registries);
      }

      this.message = Serializer.fromJson(tag.getString("Message"), registries);
      if (tag.contains("FilteredMessage")) {
         this.filteredMessage = Serializer.fromJson(tag.getString("FilteredMessage"), registries);
      } else {
         this.filteredMessage = this.message;
      }

      SpeakerBlockTile.Mode m = SpeakerBlockTile.Mode.values()[tag.getInt("Mode")];
      if (m == SpeakerBlockTile.Mode.NARRATOR && !CommonConfigs.Redstone.SPEAKER_NARRATOR.get()) {
         m = SpeakerBlockTile.Mode.CHAT;
      }

      this.mode = m;
      this.volume = tag.getDouble("Volume");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      if (this.customName != null) {
         tag.putString("CustomName", Serializer.toJson(this.customName, registries));
      }

      tag.putString("Message", Serializer.toJson(this.message, registries));
      if (this.message != this.filteredMessage) {
         tag.putString("FilteredMessage", Serializer.toJson(this.filteredMessage, registries));
      }

      tag.putInt("Mode", this.mode.ordinal());
      tag.putDouble("Volume", this.volume);
   }

   protected void applyImplicitComponents(DataComponentInput componentInput) {
      super.applyImplicitComponents(componentInput);
      Component name = (Component)componentInput.get(DataComponents.CUSTOM_NAME);
      if (name != null) {
         this.customName = name;
      }
   }

   protected void collectImplicitComponents(Builder components) {
      super.collectImplicitComponents(components);
   }

   public void sendMessage() {
      BlockState state = this.getBlockState();
      if (this.level instanceof ServerLevel server && !this.message.equals("")) {
         BlockPos pos = this.getBlockPos();
         this.level.blockEvent(pos, this.getBlockState().getBlock(), 0, 0);
         Style style = !state.getValue(SpeakerBlock.ANTIQUE)
            ? Style.EMPTY.applyFormats(new ChatFormatting[]{ChatFormatting.ITALIC})
            : Style.EMPTY.withFont(ModTextures.ANTIQUABLE_FONT).applyFormats(new ChatFormatting[]{ChatFormatting.ITALIC});
         String name = this.getName().getString();
         String s = "";
         if (name.isEmpty()) {
            s = "Speaker Block: ";
         } else if (!name.equals("\"\"") && !name.equals("\"")) {
            s = s + name + ": ";
         }

         Component component = Component.literal(s + this.message.getString()).withStyle(style);
         Component filtered = Component.literal(s + this.filteredMessage.getString()).withStyle(style);
         NetworkHelper.sendToAllClientPlayersInRange(server, pos, this.volume, new ClientBoundPlaySpeakerMessagePacket(component, filtered, this.mode));
      }
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public boolean tryAcceptingClientText(ServerPlayer player, FilteredText filteredText, SpeakerBlockTile.Mode mode, double volume) {
      boolean tooLong = filteredText.raw().length() > CommonConfigs.Redstone.SPEAKER_BLOCK_MAX_TEXT.get();
      if (!tooLong && this.canBeUsedBy(this.worldPosition, player) && this.isCloseEnoughToUse(player, this.worldPosition)) {
         this.setVolume(volume);
         this.setMode(mode);
         this.acceptClientMessages(player, filteredText);
         this.setCurrentUser(null);
         return true;
      } else {
         Supplementaries.LOGGER.warn("Player {} just tried to change non-editable speaker block", player.getName().getString());
         return false;
      }
   }

   private void acceptClientMessages(Player player, FilteredText filteredText) {
      Style style = this.getMessage(player.isTextFilteringEnabled()).getStyle();
      if (player.isTextFilteringEnabled()) {
         this.setMessage(Component.literal(filteredText.filteredOrEmpty()).setStyle(style));
      } else {
         this.setMessage(Component.literal(filteredText.raw()).setStyle(style), Component.literal(filteredText.filteredOrEmpty()).setStyle(style));
      }
   }

   public UUID getCurrentUser() {
      return this.playerWhoMayEdit;
   }

   public void setCurrentUser(UUID playerWhoMayEdit) {
      this.playerWhoMayEdit = playerWhoMayEdit;
   }

   public void openScreen(Level level, Player player, Direction direction, Vec3 pos) {
      SpeakerBlockScreen.open(this);
   }

   public enum Mode {
      CHAT,
      STATUS_MESSAGE,
      TITLE,
      NARRATOR;
   }
}

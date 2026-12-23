package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.block.IOneUserInteractable;
import net.mehvahdjukaar.moonlight.api.block.IWaxable;
import net.mehvahdjukaar.moonlight.api.client.IScreenProvider;
import net.mehvahdjukaar.moonlight.api.client.model.IExtraModelDataProvider;
import net.mehvahdjukaar.moonlight.api.client.model.ModelDataKey;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData.Builder;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.screens.BlackBoardScreen;
import net.mehvahdjukaar.supplementaries.common.block.IGlowable;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlackboardBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.NoticeBoardBlock;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class BlackboardBlockTile extends BlockEntity implements IOneUserInteractable, IScreenProvider, IWaxable, IGlowable, IExtraModelDataProvider {
   public static final ModelDataKey<BlackboardData> BLACKBOARD_KEY = ModBlockProperties.BLACKBOARD;
   @Nullable
   private UUID playerWhoMayEdit = null;
   private BlackboardData data = BlackboardData.EMPTY;

   public BlackboardBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.BLACKBOARD_TILE.get(), pos, state);
      this.clearPixels();
   }

   public void addExtraModelData(Builder builder) {
      builder.with(BLACKBOARD_KEY, this.data);
   }

   public void setChanged() {
      if (this.level != null && !this.level.isClientSide) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         super.setChanged();
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (!tag.contains("Waxed") && !tag.contains("Pixels")) {
         if (tag.contains("values")) {
            RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
            this.data = (BlackboardData)BlackboardData.CODEC.parse(ops, tag).getOrThrow();
         }
      } else {
         boolean waxed = tag.contains("Waxed") && tag.getBoolean("Waxed");
         byte[][] pixels = new byte[16][16];
         if (tag.contains("Pixels")) {
            pixels = BlackboardData.unpackPixels(tag.getLongArray("Pixels"));
         }

         this.data = new BlackboardData(pixels, false, waxed);
      }

      this.requestModelReload();
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      if (!this.data.equals(BlackboardData.EMPTY)) {
         RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
         tag.merge((CompoundTag)BlackboardData.CODEC.encodeStart(ops, this.data).getOrThrow());
      }
   }

   protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap.Builder components) {
      super.collectImplicitComponents(components);
      if (!this.isEmpty()) {
         components.set(ModComponents.BLACKBOARD.get(), this.data);
      }
   }

   protected void applyImplicitComponents(DataComponentInput componentInput) {
      super.applyImplicitComponents(componentInput);
      BlackboardData data = (BlackboardData)componentInput.get(ModComponents.BLACKBOARD.get());
      if (data != null) {
         this.data = data;
      } else {
         this.clearPixels();
      }

      this.requestModelReload();
   }

   public void removeComponentsFromTag(CompoundTag tag) {
      super.removeComponentsFromTag(tag);
      tag.remove("values");
      tag.remove("glow");
      tag.remove("waxed");
   }

   public void clearPixels() {
      this.data = this.data.makeCleared();
   }

   public boolean isEmpty() {
      return this.data.isEmpty();
   }

   public void setPixel(int x, int y, byte b) {
      this.data = this.data.withPixel(x, y, b);
   }

   public byte getPixel(int xx, int yy) {
      return this.data.getPixel(xx, yy);
   }

   public void setPixels(byte[][] pixels) {
      this.data = this.data.withPixels(pixels);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag c = this.saveWithoutMetadata(registries);
      if (c.isEmpty()) {
         c.putBoolean("Empty", true);
      }

      return c;
   }

   public Direction getDirection() {
      return (Direction)this.getBlockState().getValue(NoticeBoardBlock.FACING);
   }

   public void openScreen(Level level, Player player, Direction direction, Vec3 pos) {
      BlackBoardScreen.open(this);
   }

   public boolean isWaxed() {
      return this.data.isWaxed();
   }

   public void setWaxed(boolean b) {
      this.data = this.data.withWaxed(b);
   }

   @Override
   public boolean isGlowing() {
      return this.data.isGlow();
   }

   @Override
   public void setGlowing(boolean b) {
      this.data = this.data.withGlow(b);
   }

   public UUID getCurrentUser() {
      return this.playerWhoMayEdit;
   }

   public void setCurrentUser(UUID playerWhoMayEdit) {
      this.playerWhoMayEdit = playerWhoMayEdit;
   }

   public boolean tryAcceptingClientPixels(ServerPlayer player, byte[][] pixels) {
      if (this.canBeUsedBy(this.worldPosition, player) && !this.isWaxed() && this.isCloseEnoughToUse(player, this.worldPosition)) {
         if (pixels.length != 16) {
            return false;
         }

         for (byte[] row : pixels) {
            if (row.length != 16) {
               return false;
            }

            for (byte b : row) {
               if (b < 0 || b > 15) {
                  return false;
               }
            }
         }

         if (!CommonConfigs.Building.BLACKBOARD_COLOR.get()) {
            byte black = BlackboardBlock.colorToByte(DyeColor.BLACK);
            byte white = BlackboardBlock.colorToByte(DyeColor.WHITE);

            for (byte[] pixel : pixels) {
               for (byte b : pixel) {
                  if (b != black && b != white) {
                     Supplementaries.LOGGER.warn("Player {} just tried to change blackboard block with colored pixels", player.getName().getString());
                     return false;
                  }
               }
            }
         }

         if (!this.data.hasSamePixels(pixels)) {
            this.level.playSound(null, this.worldPosition, ModSounds.BLACKBOARD_DRAW_COMPLETE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            this.setCurrentUser(null);
            this.setPixels(pixels);
            return true;
         } else {
            return false;
         }
      } else {
         Supplementaries.LOGGER.warn("Player {} just tried to change non-editable blackboard block", player.getName().getString());
         return false;
      }
   }
}

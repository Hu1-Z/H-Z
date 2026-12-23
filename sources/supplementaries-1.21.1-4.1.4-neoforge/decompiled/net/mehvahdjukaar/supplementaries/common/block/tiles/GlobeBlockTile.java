package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.GlobeRenderData;
import net.mehvahdjukaar.supplementaries.common.block.blocks.GlobeBlock;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class GlobeBlockTile extends BlockEntity implements Nameable {
   public static final int SPIN_EVENT = 1;
   public static final int SHEAR_EVENT = 2;
   private final boolean sepia;
   private boolean sheared = false;
   private Component customName = null;
   private float yaw = 0.0F;
   private float prevYaw = 0.0F;
   private GlobeRenderData forcedRenderData = null;

   public GlobeBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.GLOBE_TILE.get(), pos, state);
      this.sepia = state.is(ModRegistry.GLOBE_SEPIA.get());
   }

   public static void tick(Level pLevel, BlockPos pPos, BlockState pState, GlobeBlockTile tile) {
      if (tile.decaySpin()) {
         pLevel.updateNeighbourForOutputSignal(pPos, pState.getBlock());
      }
   }

   public boolean decaySpin() {
      this.prevYaw = this.yaw;
      if (this.yaw == 0.0F) {
         return false;
      } else if (this.yaw < 0.0F) {
         this.yaw = 0.0F;
         return true;
      } else {
         this.yaw = this.yaw * 0.94F - 0.7F;
         return false;
      }
   }

   public int getFaceRot() {
      return (3 - (Integer)this.getBlockState().getValue(GlobeBlock.ROTATION)) * 90;
   }

   public float getRotation(float partialTicks) {
      int face = this.getFaceRot();
      return Mth.lerp(partialTicks, this.prevYaw + face, this.yaw + face);
   }

   @NotNull
   public GlobeRenderData getRenderData() {
      return this.forcedRenderData != null ? this.forcedRenderData : GlobeManager.computeRenderData(this.sheared, this.customName);
   }

   public void setRenderData(GlobeRenderData data) {
      this.forcedRenderData = data;
   }

   public boolean isSepia() {
      return this.sepia;
   }

   public void toggleShearing() {
      this.sheared = !this.sheared;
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
      return Component.translatable("block.supplementaries.globe");
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("CustomName", 8)) {
         this.setCustomName(Serializer.fromJson(tag.getString("CustomName"), registries));
      }

      this.yaw = tag.getFloat("Yaw");
      this.sheared = tag.getBoolean("Sheared");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      if (this.customName != null) {
         tag.putString("CustomName", Serializer.toJson(this.customName, registries));
      }

      tag.putFloat("Yaw", this.yaw);
      tag.putBoolean("Sheared", this.sheared);
   }

   public void spin() {
      int spin = 360;
      int inc = 90;
      int face = (this.getFaceRot() - inc + 360) % 360;
      this.yaw = this.yaw + spin + inc;
      this.prevYaw = this.prevYaw + spin + inc;
      BlockState spun = (BlockState)this.getBlockState().setValue(GlobeBlock.ROTATION, 3 - face / 90);
      if (this.level == null) {
         this.setBlockState(spun);
      } else {
         this.level.setBlockAndUpdate(this.worldPosition, spun);
         this.setChanged();
      }
   }

   public boolean triggerEvent(int id, int type) {
      if (id == 1) {
         this.spin();
         this.level
            .playSound(null, this.worldPosition, ModSounds.GLOBE_SPIN.get(), SoundSource.BLOCKS, 0.65F, MthUtils.nextWeighted(this.level.random, 0.2F) + 0.9F);
         return true;
      } else if (id == 2) {
         this.level.addDestroyBlockEffect(this.worldPosition, this.getBlockState());
         return true;
      } else {
         return super.triggerEvent(id, type);
      }
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public Direction getDirection() {
      return (Direction)this.getBlockState().getValue(GlobeBlock.FACING);
   }

   public boolean isSpinningVeryFast() {
      return this.yaw > 1500.0F;
   }

   public int getSignalPower() {
      return this.yaw != 0.0F ? 15 : this.getFaceRot() / 90 + 1;
   }
}

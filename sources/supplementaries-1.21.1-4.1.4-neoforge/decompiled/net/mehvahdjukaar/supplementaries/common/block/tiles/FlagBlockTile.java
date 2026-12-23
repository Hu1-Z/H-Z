package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.IColored;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlagBlock;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class FlagBlockTile extends BlockEntity implements Nameable, IColored {
   public final float offset;
   private final DyeColor baseColor;
   @Nullable
   private Component name;
   private BannerPatternLayers patterns;

   public FlagBlockTile(BlockPos pos, BlockState state) {
      this(pos, state, ((IColored)state.getBlock()).getColor());
   }

   public FlagBlockTile(BlockPos pos, BlockState state, DyeColor color) {
      super(ModRegistry.FLAG_TILE.get(), pos, state);
      this.baseColor = color;
      this.offset = 3.0F * (Mth.sin(this.worldPosition.getX()) + Mth.sin(this.worldPosition.getZ()));
      this.patterns = BannerPatternLayers.EMPTY;
   }

   public BannerPatternLayers getPatterns() {
      return this.patterns;
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      if (!this.patterns.equals(BannerPatternLayers.EMPTY)) {
         tag.put("patterns", (Tag)BannerPatternLayers.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.patterns).getOrThrow());
      }

      if (this.name != null) {
         tag.putString("CustomName", Serializer.toJson(this.name, registries));
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("CustomName", 8)) {
         this.name = Serializer.fromJson(tag.getString("CustomName"), registries);
      }

      if (tag.contains("patterns")) {
         BannerPatternLayers.CODEC
            .parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("patterns"))
            .resultOrPartial(string -> Supplementaries.LOGGER.error("Failed to parse flag patterns: '{}'", string))
            .ifPresent(bannerPatternLayers -> this.patterns = bannerPatternLayers);
      }
   }

   protected void applyImplicitComponents(DataComponentInput componentInput) {
      super.applyImplicitComponents(componentInput);
      this.patterns = (BannerPatternLayers)componentInput.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
      this.name = (Component)componentInput.get(DataComponents.CUSTOM_NAME);
   }

   protected void collectImplicitComponents(Builder components) {
      super.collectImplicitComponents(components);
      components.set(DataComponents.BANNER_PATTERNS, this.patterns);
      components.set(DataComponents.CUSTOM_NAME, this.name);
   }

   public void removeComponentsFromTag(CompoundTag tag) {
      tag.remove("patterns");
      tag.remove("CustomName");
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public Direction getDirection() {
      return (Direction)this.getBlockState().getValue(FlagBlock.FACING);
   }

   public Component getName() {
      return (Component)(this.name != null ? this.name : Component.translatable("block.supplementaries.flag_" + this.baseColor.getName()));
   }

   @Nullable
   public Component getCustomName() {
      return this.name;
   }

   public void setCustomName(Component component) {
      this.name = component;
   }

   @Nullable
   public DyeColor getColor() {
      return this.baseColor;
   }
}

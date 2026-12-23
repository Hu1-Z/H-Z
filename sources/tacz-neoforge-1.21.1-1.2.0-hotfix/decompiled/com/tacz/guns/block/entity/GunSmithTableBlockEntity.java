package com.tacz.guns.block.entity;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.inventory.GunSmithTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GunSmithTableBlockEntity extends BlockEntity implements MenuProvider {
   public static final BlockEntityType<GunSmithTableBlockEntity> TYPE = Builder.of(
         GunSmithTableBlockEntity::new,
         new Block[]{
            (Block)ModBlocks.GUN_SMITH_TABLE.get(),
            (Block)ModBlocks.WORKBENCH_111.get(),
            (Block)ModBlocks.WORKBENCH_121.get(),
            (Block)ModBlocks.WORKBENCH_211.get()
         }
      )
      .build(null);
   private static final String ID_TAG = "BlockId";
   @Nullable
   private ResourceLocation id = null;

   public GunSmithTableBlockEntity(BlockPos pos, BlockState blockState) {
      super(TYPE, pos, blockState);
   }

   public void setId(ResourceLocation id) {
      this.id = id;
   }

   @Nullable
   public ResourceLocation getId() {
      return this.id;
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public Component getDisplayName() {
      return Component.literal("Gun Smith Table");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return new GunSmithTableMenu(id, inventory, this.getId());
   }

   protected void loadAdditional(CompoundTag tag, Provider provider) {
      super.loadAdditional(tag, provider);
      if (tag.contains("BlockId", 8)) {
         this.id = ResourceLocation.tryParse(tag.getString("BlockId"));
      } else {
         this.id = DefaultAssets.DEFAULT_BLOCK_ID;
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      if (this.id != null) {
         tag.putString("BlockId", this.id.toString());
      }
   }

   public CompoundTag getUpdateTag(Provider provider) {
      return this.saveWithoutMetadata(provider);
   }
}

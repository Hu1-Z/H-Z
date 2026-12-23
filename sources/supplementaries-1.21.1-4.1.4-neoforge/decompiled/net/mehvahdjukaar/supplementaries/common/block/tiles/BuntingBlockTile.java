package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.mehvahdjukaar.moonlight.api.block.DynamicRenderedItemDisplayTile;
import net.mehvahdjukaar.moonlight.api.client.model.ModelDataKey;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData.Builder;
import net.mehvahdjukaar.moonlight.api.client.util.LOD;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RopeBuntingBlock;
import net.mehvahdjukaar.supplementaries.common.items.BuntingItem;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BuntingBlockTile extends DynamicRenderedItemDisplayTile {
   public static final ModelDataKey<DyeColor> NORTH_BUNTING = new ModelDataKey(DyeColor.class);
   public static final ModelDataKey<DyeColor> SOUTH_BUNTING = new ModelDataKey(DyeColor.class);
   public static final ModelDataKey<DyeColor> EAST_BUNTING = new ModelDataKey(DyeColor.class);
   public static final ModelDataKey<DyeColor> WEST_BUNTING = new ModelDataKey(DyeColor.class);
   private final Map<Direction, DyeColor> buntings = new EnumMap<>(Direction.class);

   public BuntingBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.BUNTING_TILE.get(), pos, state, 4);
   }

   @Nullable
   public DyeColor getBunting(Direction direction) {
      if (this.isStructureRotated()) {
         direction = direction.getClockWise();
      }

      return this.buntings.get(direction);
   }

   public void setBunting(Direction direction, @Nullable DyeColor color) {
      if (this.isStructureRotated()) {
         direction = direction.getCounterClockWise();
      }

      if (color == null) {
         this.buntings.remove(direction);
      } else {
         this.buntings.put(direction, color);
      }
   }

   @NotNull
   private Boolean isStructureRotated() {
      return (Boolean)this.getBlockState().getValue(RopeBuntingBlock.FLIP_TILE);
   }

   public void clientSideUpdateWhenChanged(Provider registries) {
      this.buntings.clear();

      for (Direction d : Plane.HORIZONTAL) {
         ItemStack stack = this.getItem(d.get2DDataValue());
         if (stack.getItem() instanceof BuntingItem bi) {
            DyeColor color = bi.getColor();
            this.setBunting(d, color);
         }
      }

      if (this.buntings.isEmpty()) {
      }

      this.requestModelReload();
   }

   public void serverSideUpdateWhenChanged(Provider registries) {
      super.serverSideUpdateWhenChanged(registries);
      BlockState state = this.getBlockState();
      if (this.isEmpty()) {
         this.level.setBlockAndUpdate(this.worldPosition, RopeBuntingBlock.toRope(state));
      } else {
         BlockState state2 = state;

         for (Direction dir : Plane.HORIZONTAL) {
            EnumProperty<ModBlockProperties.Bunting> prop = RopeBuntingBlock.HORIZONTAL_FACING_TO_PROPERTY_MAP.get(dir);
            ModBlockProperties.Bunting old = (ModBlockProperties.Bunting)state2.getValue(prop);
            boolean isEmpty = this.getItem(dir.get2DDataValue()).isEmpty();
            state2 = (BlockState)state2.setValue(
               prop,
               isEmpty
                  ? (old == ModBlockProperties.Bunting.NONE ? ModBlockProperties.Bunting.NONE : ModBlockProperties.Bunting.ROPE)
                  : ModBlockProperties.Bunting.BUNTING
            );
         }

         if (state != state2) {
            this.level.setBlockAndUpdate(this.worldPosition, state2);
         }
      }
   }

   public boolean needsToUpdateClientWhenChanged() {
      return false;
   }

   public boolean isNeverFancy() {
      return ClientConfigs.Blocks.FAST_BUNTINGS.get();
   }

   public void addExtraModelData(Builder builder) {
      super.addExtraModelData(builder);
      builder.with(NORTH_BUNTING, this.getBunting(Direction.NORTH));
      builder.with(SOUTH_BUNTING, this.getBunting(Direction.SOUTH));
      builder.with(EAST_BUNTING, this.getBunting(Direction.EAST));
      builder.with(WEST_BUNTING, this.getBunting(Direction.WEST));
   }

   protected boolean getFancyDistance() {
      LOD lod = LOD.at(this);
      return lod.isNear();
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      return stack.getItem() instanceof BuntingItem && this.getItem(index).isEmpty() && RopeBuntingBlock.canSupportBunting(this.getBlockState(), index);
   }

   public boolean canTakeItem(Container container, int i, ItemStack itemStack) {
      return false;
   }

   public boolean canOpen(Player player) {
      return false;
   }

   public boolean rotateBuntings(BlockState state, Rotation rotation) {
      Map<Direction, ItemStack> newMap = new HashMap<>();

      for (Direction dir : Plane.HORIZONTAL) {
         ItemStack stack = this.getItem(dir.get2DDataValue());
         if (!stack.isEmpty()) {
            Direction newDir = rotation.rotate(dir);
            if (!RopeBuntingBlock.canSupportBunting(state, newDir.get2DDataValue())) {
               return false;
            }

            newMap.put(newDir, stack);
         }
      }

      if (!newMap.isEmpty()) {
         this.clearContent();
         newMap.forEach((dirx, stackx) -> this.setItem(dirx.get2DDataValue(), stackx));
         return true;
      } else {
         return false;
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      ListTag listTag = tag.getList("Items", 10);

      for (int i = 0; i < listTag.size(); i++) {
         CompoundTag compoundTag = listTag.getCompound(i);
         CompoundTag nbt = compoundTag.getCompound("tag");
         if (!nbt.isEmpty()) {
            int j = compoundTag.getByte("Slot") & 255;
            DyeColor dye = DyeColor.byName(nbt.getString("Color"), DyeColor.WHITE);
            this.getItem(j).set(DataComponents.BASE_COLOR, dye);
         }
      }
   }
}

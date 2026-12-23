package net.mehvahdjukaar.supplementaries.common.misc.map_data;

import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.map.MapDataRegistry;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData.Simple;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData.SimpleDirtyCounter;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData.Type;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DepthDataHandler {
   private static final String DEPTH_LOCK_KEY = "depth_lock";
   public static final Type<Optional<Integer>, DepthDataHandler.DepthMapData> DEPTH_DATA_KEY = MapDataRegistry.registerCustomMapSavedData(
      Supplementaries.res("depth_lock"), DepthDataHandler.DepthMapData::new, ByteBufCodecs.optional(ByteBufCodecs.VAR_INT)
   );
   private static final RandomSource RAND = RandomSource.createNewThreadLocalInstance();

   public static void init() {
   }

   public static Optional<Integer> getMapHeight(MapItemSavedData data) {
      return ((DepthDataHandler.DepthMapData)DEPTH_DATA_KEY.get(data)).getValue();
   }

   public static ItemStack createSliceMap(Level level, int x, int z, byte scale, boolean trackingPosition, boolean unlimitedTracking, int slice) {
      ItemStack itemStack = new ItemStack(Items.FILLED_MAP);
      MapItemSavedData data = MapItemSavedData.createFresh(x, z, scale, trackingPosition, unlimitedTracking, level.dimension());
      DepthDataHandler.DepthMapData instance = (DepthDataHandler.DepthMapData)DEPTH_DATA_KEY.get(data);
      instance.set(slice);
      instance.setDirty(data, SimpleDirtyCounter::markDirty);
      MapId mapId = level.getFreeMapId();
      level.setMapData(mapId, data);
      itemStack.set(DataComponents.MAP_ID, mapId);
      return itemStack;
   }

   public static MapColor getCutoffColor(BlockPos pos, BlockGetter level) {
      return (pos.getX() + pos.getZ()) % 2 == 0 ? MapColor.NONE : WeatheredHandler.ANTIQUE_LIGHT;
   }

   public static double getRangeMultiplier() {
      return CommonConfigs.Tools.SLICE_MAP_RANGE.get();
   }

   public static boolean canPlayerSee(int targetY, Entity entity) {
      Level level = entity.level();
      int py = entity.getBlockY();
      MutableBlockPos p = new MutableBlockPos();
      int spread = 3;
      p.set(entity.blockPosition().offset(RAND.nextInt(spread) - RAND.nextInt(spread), 0, RAND.nextInt(spread) - RAND.nextInt(spread)));
      int direction = Integer.compare(targetY, py);

      while (p.getY() != targetY) {
         if (level.getBlockState(p).getMapColor(level, p) != MapColor.NONE) {
            return false;
         }

         p.setY(p.getY() + direction);
      }

      return true;
   }

   public static class DepthMapData extends Simple<Optional<Integer>> {
      public DepthMapData() {
         super(Optional.empty());
      }

      @NotNull
      public Optional<Integer> getValue() {
         return (Optional<Integer>)this.value;
      }

      public void load(CompoundTag tag, Provider provider) {
         if (tag.contains("depth_lock")) {
            int anInt = tag.getInt("depth_lock");
            if (anInt != Integer.MAX_VALUE) {
               this.value = Optional.of(anInt);
            } else {
               this.value = Optional.empty();
            }
         } else {
            this.value = Optional.empty();
         }
      }

      public void save(CompoundTag tag, Provider provider) {
         ((Optional)this.value).ifPresent(integer -> tag.putInt("depth_lock", integer));
      }

      public Type<Optional<Integer>, DepthDataHandler.DepthMapData> getType() {
         return DepthDataHandler.DEPTH_DATA_KEY;
      }

      @Nullable
      public Component onItemTooltip(MapItemSavedData data, ItemStack stack) {
         return (Component)((Optional)this.value)
            .<MutableComponent>map(integer -> Component.translatable("filled_map.sliced.tooltip", new Object[]{integer}).withStyle(ChatFormatting.GRAY))
            .orElse(null);
      }

      public void set(int slice) {
         this.value = Optional.of(slice);
      }

      public SimpleDirtyCounter createDirtyCounter() {
         return new SimpleDirtyCounter();
      }
   }
}

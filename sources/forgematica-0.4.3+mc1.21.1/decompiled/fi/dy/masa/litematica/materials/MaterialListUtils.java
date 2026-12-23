package fi.dy.masa.litematica.materials;

import com.google.common.collect.UnmodifiableIterator;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.container.LitematicaBlockStateContainer;
import fi.dy.masa.malilib.util.InventoryUtils;
import fi.dy.masa.malilib.util.ItemType;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Vec3i;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class MaterialListUtils {
   public static List<MaterialListEntry> createMaterialListFor(LitematicaSchematic schematic) {
      return createMaterialListFor(schematic, schematic.getAreas().keySet());
   }

   public static List<MaterialListEntry> createMaterialListFor(LitematicaSchematic schematic, Collection<String> subRegions) {
      Object2IntOpenHashMap<BlockState> countsTotal = new Object2IntOpenHashMap();

      for (String regionName : subRegions) {
         LitematicaBlockStateContainer container = schematic.getSubRegionContainer(regionName);
         if (container != null) {
            Vec3i size = container.getSize();
            int sizeX = size.getX();
            int sizeY = size.getY();
            int sizeZ = size.getZ();

            for (int y = 0; y < sizeY; y++) {
               for (int z = 0; z < sizeZ; z++) {
                  for (int x = 0; x < sizeX; x++) {
                     BlockState state = container.get(x, y, z);
                     countsTotal.addTo(state, 1);
                  }
               }
            }
         }
      }

      Minecraft mc = Minecraft.getInstance();
      return getMaterialList(countsTotal, countsTotal, new Object2IntOpenHashMap(), mc.player);
   }

   public static List<MaterialListEntry> getMaterialList(
      Object2IntOpenHashMap<BlockState> countsTotal,
      Object2IntOpenHashMap<BlockState> countsMissing,
      Object2IntOpenHashMap<BlockState> countsMismatch,
      Player player
   ) {
      List<MaterialListEntry> list = new ArrayList<>();
      if (!countsTotal.isEmpty()) {
         MaterialCache cache = MaterialCache.getInstance();
         Object2IntOpenHashMap<ItemType> itemTypesTotal = new Object2IntOpenHashMap();
         Object2IntOpenHashMap<ItemType> itemTypesMissing = new Object2IntOpenHashMap();
         Object2IntOpenHashMap<ItemType> itemTypesMismatch = new Object2IntOpenHashMap();
         convertStatesToStacks(countsTotal, itemTypesTotal, cache);
         convertStatesToStacks(countsMissing, itemTypesMissing, cache);
         convertStatesToStacks(countsMismatch, itemTypesMismatch, cache);
         Object2IntOpenHashMap<ItemType> playerInvItems = getInventoryItemCounts(player.getInventory());
         ObjectIterator var10 = itemTypesTotal.keySet().iterator();

         while (var10.hasNext()) {
            ItemType type = (ItemType)var10.next();
            list.add(
               new MaterialListEntry(
                  type.getStack().copy(),
                  itemTypesTotal.getInt(type),
                  itemTypesMissing.getInt(type),
                  itemTypesMismatch.getInt(type),
                  playerInvItems.getInt(type)
               )
            );
         }
      }

      return list;
   }

   private static void convertStatesToStacks(Object2IntOpenHashMap<BlockState> blockStatesIn, Object2IntOpenHashMap<ItemType> itemTypesOut, MaterialCache cache) {
      ObjectIterator var3 = blockStatesIn.keySet().iterator();

      while (var3.hasNext()) {
         BlockState state = (BlockState)var3.next();
         int count = blockStatesIn.getInt(state);
         BlockState stateToConvert = isWaterloggedBlock(state) ? getBaseBlockState(state) : state;
         if (isWaterloggedBlock(state)) {
            itemTypesOut.addTo(new ItemType(new ItemStack(Items.WATER_BUCKET), false, false), count);
         }

         if (cache.requiresMultipleItems(stateToConvert)) {
            UnmodifiableIterator var9 = cache.getItems(stateToConvert).iterator();

            while (var9.hasNext()) {
               ItemStack stack = (ItemStack)var9.next();
               if (!stack.isEmpty()) {
                  itemTypesOut.addTo(new ItemType(stack, true, false), count * stack.getCount());
               }
            }
         } else {
            ItemStack stack = cache.getRequiredBuildItemForState(stateToConvert);
            if (!stack.isEmpty()) {
               itemTypesOut.addTo(new ItemType(stack, true, false), count * stack.getCount());
            }
         }
      }
   }

   public static void updateAvailableCounts(List<MaterialListEntry> list, Player player) {
      Object2IntOpenHashMap<ItemType> playerInvItems = getInventoryItemCounts(player.getInventory());

      for (MaterialListEntry entry : list) {
         ItemType type = new ItemType(entry.getStack(), true, false);
         int countAvailable = playerInvItems.getInt(type);
         entry.setCountAvailable(countAvailable);
      }
   }

   public static Object2IntOpenHashMap<ItemType> getInventoryItemCounts(Container inv) {
      Object2IntOpenHashMap<ItemType> map = new Object2IntOpenHashMap();
      int slots = inv.getContainerSize();

      for (int slot = 0; slot < slots; slot++) {
         ItemStack stack = inv.getItem(slot);
         if (!stack.isEmpty()) {
            Item item = stack.getItem();
            if (item instanceof BlockItem && ((BlockItem)stack.getItem()).getBlock() instanceof ShulkerBoxBlock && InventoryUtils.shulkerBoxHasItems(stack)) {
               Object2IntOpenHashMap<ItemType> boxCounts = getStoredItemCounts(stack);
               ObjectIterator var10 = boxCounts.keySet().iterator();

               while (var10.hasNext()) {
                  ItemType boxType = (ItemType)var10.next();
                  map.addTo(boxType, boxCounts.getInt(boxType));
               }

               boxCounts.clear();
            } else if (item instanceof BundleItem && InventoryUtils.bundleHasItems(stack)) {
               Object2IntOpenHashMap<ItemType> bundleCounts = getBundleItemCounts(stack);
               ObjectIterator var7 = bundleCounts.keySet().iterator();

               while (var7.hasNext()) {
                  ItemType bundleType = (ItemType)var7.next();
                  map.addTo(bundleType, bundleCounts.getInt(bundleType));
               }

               bundleCounts.clear();
            } else {
               map.addTo(new ItemType(stack, true, false), stack.getCount());
            }
         }
      }

      return map;
   }

   public static Object2IntOpenHashMap<ItemType> getStoredItemCounts(ItemStack stackShulkerBox) {
      Object2IntOpenHashMap<ItemType> map = new Object2IntOpenHashMap();

      for (ItemStack boxStack : InventoryUtils.getStoredItems(stackShulkerBox)) {
         if (!boxStack.isEmpty()) {
            map.addTo(new ItemType(boxStack, false, false), boxStack.getCount());
         }
      }

      return map;
   }

   public static Object2IntOpenHashMap<ItemType> getBundleItemCounts(ItemStack stackBundle) {
      Object2IntOpenHashMap<ItemType> map = new Object2IntOpenHashMap();

      for (ItemStack bundleStack : InventoryUtils.getBundleItems(stackBundle)) {
         if (!bundleStack.isEmpty()) {
            map.addTo(new ItemType(bundleStack, false, false), bundleStack.getCount());
         }
      }

      return map;
   }

   private static boolean isWaterloggedBlock(BlockState state) {
      return state.hasProperty(BlockStateProperties.WATERLOGGED) && (Boolean)state.getValue(BlockStateProperties.WATERLOGGED);
   }

   private static BlockState getBaseBlockState(BlockState state) {
      return state.hasProperty(BlockStateProperties.WATERLOGGED) ? (BlockState)state.setValue(BlockStateProperties.WATERLOGGED, false) : state;
   }
}

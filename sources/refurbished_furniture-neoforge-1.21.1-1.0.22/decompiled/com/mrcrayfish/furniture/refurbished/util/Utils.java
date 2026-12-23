package com.mrcrayfish.furniture.refurbished.util;

import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class Utils {
   public static ResourceLocation resource(String name) {
      return ResourceLocation.fromNamespaceAndPath("refurbished_furniture", name);
   }

   public static MutableComponent translation(String category, String path, Object... params) {
      return Component.translatable(String.format("%s.%s.%s", category, "refurbished_furniture", path), params);
   }

   public static String translationKey(String category, String path) {
      return String.format("%s.%s.%s", category, "refurbished_furniture", path);
   }

   public static <T> void shuffle(List<T> list, RandomSource random) {
      for (int i = list.size() - 1; i > 0; i--) {
         int randIndex = random.nextIntBetweenInclusive(0, i);
         T temp = list.get(i);
         list.set(i, list.get(randIndex));
         list.set(randIndex, temp);
      }
   }

   public static <T> List<T> concat(Collection<T> a, Collection<T> b) {
      return Stream.concat(a.stream(), b.stream()).collect(Collectors.toList());
   }

   public static double pixels(double value) {
      return value * 0.0625;
   }

   public static Map<Item, Integer> countItems(boolean skipDamaged, List<Pair<Direction, Container>> containers) {
      Map<Item, Integer> map = new Object2IntOpenCustomHashMap(ItemHash.INSTANCE);

      for (Pair<Direction, Container> pair : containers) {
         Direction direction = (Direction)pair.first();
         Container container = (Container)pair.second();
         getContainerSlots(container, direction).forEach(slot -> {
            ItemStack stack = container.getItem(slot);
            if (!stack.isEmpty() && (!skipDamaged || !stack.isDamaged())) {
               if (canTakeFromContainer(container, slot, stack, direction)) {
                  map.merge(stack.getItem(), stack.getCount(), Integer::sum);
               }
            }
         });
      }

      return map;
   }

   public static int countItem(Item item, Container container) {
      return IntStream.range(0, container.getContainerSize())
         .<ItemStack>mapToObj(container::getItem)
         .filter(stack -> stack.is(item))
         .<Integer>map(ItemStack::getCount)
         .reduce(Integer::sum)
         .orElse(0);
   }

   public static IntStream getContainerSlots(Container container, @Nullable Direction direction) {
      return direction != null && container instanceof WorldlyContainer worldly
         ? IntStream.of(worldly.getSlotsForFace(direction))
         : IntStream.range(0, container.getContainerSize());
   }

   public static boolean canTakeFromContainer(Container container, int slot, ItemStack stack, @Nullable Direction direction) {
      if (container.canTakeItem(container, slot, stack)) {
         return direction != null && container instanceof WorldlyContainer worldly ? worldly.canTakeItemThroughFace(slot, stack, direction) : true;
      } else {
         return false;
      }
   }

   public static String getItemName(Item item) {
      return BuiltInRegistries.ITEM.getKey(item).getPath();
   }
}

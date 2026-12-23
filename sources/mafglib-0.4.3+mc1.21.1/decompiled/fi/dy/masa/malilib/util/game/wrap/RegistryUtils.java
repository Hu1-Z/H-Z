package fi.dy.masa.malilib.util.game.wrap;

import fi.dy.masa.malilib.util.data.ResourceLocation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class RegistryUtils {
   public static Block getBlockByIdStr(String name) {
      try {
         return getBlockById(ResourceLocation.of(name));
      } catch (Exception e) {
         return Blocks.AIR;
      }
   }

   public static Block getBlockById(ResourceLocation id) {
      return (Block)BuiltInRegistries.BLOCK.get(id.getId());
   }

   public static Block getBlockById(net.minecraft.resources.ResourceLocation id) {
      return (Block)BuiltInRegistries.BLOCK.get(id);
   }

   @Nonnull
   public static ResourceLocation getBlockId(Block block) {
      return ResourceLocation.of(BuiltInRegistries.BLOCK.getKey(block));
   }

   @Nonnull
   public static ResourceLocation getBlockId(BlockState state) {
      return getBlockId(state.getBlock());
   }

   public static String getBlockIdStr(Block block) {
      ResourceLocation id = getBlockId(block);
      return id.toString();
   }

   public static Holder<Block> getBlockEntry(ResourceLocation id, @Nonnull RegistryAccess registry) {
      return getBlockEntry(id.getId(), registry);
   }

   public static Holder<Block> getBlockEntry(net.minecraft.resources.ResourceLocation id, @Nonnull RegistryAccess registry) {
      try {
         return (Holder<Block>)registry.registryOrThrow(BuiltInRegistries.BLOCK.key()).getHolder(id).orElseThrow();
      } catch (Exception e) {
         return null;
      }
   }

   @Nullable
   public static Holder<BlockEntityType<?>> getBlockEntityType(ResourceLocation id, @Nonnull RegistryAccess registry) {
      return getBlockEntityType(id.getId(), registry);
   }

   @Nullable
   public static Holder<BlockEntityType<?>> getBlockEntityType(net.minecraft.resources.ResourceLocation id, @Nonnull RegistryAccess registry) {
      try {
         return (Holder<BlockEntityType<?>>)registry.registryOrThrow(BuiltInRegistries.BLOCK_ENTITY_TYPE.key()).getHolder(id).orElse(null);
      } catch (Exception e) {
         return null;
      }
   }

   @Nullable
   public static Holder<EntityType<?>> getEntityType(ResourceLocation id, @Nonnull RegistryAccess registry) {
      return getEntityType(id.getId(), registry);
   }

   @Nullable
   public static Holder<EntityType<?>> getEntityType(net.minecraft.resources.ResourceLocation id, @Nonnull RegistryAccess registry) {
      try {
         return (Holder<EntityType<?>>)registry.registryOrThrow(BuiltInRegistries.ENTITY_TYPE.key()).getHolder(id).orElse(null);
      } catch (Exception e) {
         return null;
      }
   }

   public static String getBlockIdStr(BlockState state) {
      return getBlockIdStr(state.getBlock());
   }

   public static Collection<ResourceLocation> getRegisteredBlockIds() {
      return ResourceLocation.of(new ArrayList<>(BuiltInRegistries.BLOCK.keySet()));
   }

   public static List<Block> getSortedBlockList() {
      List<Block> blocks = new ArrayList<>(BuiltInRegistries.BLOCK.stream().toList());
      blocks.sort(Comparator.comparing(RegistryUtils::getBlockIdStr));
      return blocks;
   }

   public static Item getItemByIdStr(String name) {
      try {
         return getItemById(ResourceLocation.of(name));
      } catch (Exception e) {
         return Items.AIR;
      }
   }

   public static Item getItemById(ResourceLocation id) {
      return (Item)BuiltInRegistries.ITEM.get(id.getId());
   }

   public static ResourceLocation getItemId(Item item) {
      return ResourceLocation.of(BuiltInRegistries.ITEM.getKey(item));
   }

   public static String getItemIdStr(Item item) {
      ResourceLocation id = getItemId(item);
      return id.toString();
   }

   public static Collection<ResourceLocation> getRegisteredItemIds() {
      return ResourceLocation.of(new ArrayList<>(BuiltInRegistries.ITEM.keySet()));
   }

   public static List<Item> getSortedItemList() {
      List<Item> items = new ArrayList<>(BuiltInRegistries.ITEM.stream().toList());
      items.sort(Comparator.comparing(RegistryUtils::getItemIdStr));
      return items;
   }
}

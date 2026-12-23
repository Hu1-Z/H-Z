package com.github.rinorsi.cadeditor.common;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.FireworkExplosion.Shape;

public final class ColoredItemHelper {
   private ColoredItemHelper() {
   }

   public static ItemStack createColoredPotionItem(ResourceLocation potionId, int color) {
      ItemStack stack = new ItemStack(Items.POTION);
      Optional<RegistryLookup<Potion>> lookupOpt = registryAccess().lookup(Registries.POTION);
      if (lookupOpt.isPresent()) {
         RegistryLookup<Potion> lookup = lookupOpt.get();
         ResourceLocation rl = potionId == null ? ResourceLocation.parse("minecraft:empty") : potionId;
         ResourceKey<Potion> key = ResourceKey.create(Registries.POTION, rl);
         Holder<Potion> holder = (Holder<Potion>)lookup.get(key).orElse(null);
         PotionContents contents;
         if (holder != null) {
            contents = new PotionContents(Optional.of(holder), color != Integer.MIN_VALUE ? Optional.of(color) : Optional.empty(), List.of());
         } else {
            contents = new PotionContents(Optional.empty(), color != Integer.MIN_VALUE ? Optional.of(color) : Optional.empty(), List.of());
         }

         stack.set(DataComponents.POTION_CONTENTS, contents);
         return stack;
      } else {
         CompoundTag data = new CompoundTag();
         CompoundTag tag = new CompoundTag();
         tag.putString("Potion", potionId == null ? "minecraft:empty" : potionId.toString());
         if (color != Integer.MIN_VALUE) {
            tag.putInt("CustomPotionColor", color);
         }

         data.putString("id", "minecraft:potion");
         data.putInt("Count", 1);
         data.put("tag", tag);
         return ItemStack.parseOptional(registryAccess(), data);
      }
   }

   public static ItemStack createColoredArmorItem(ItemStack armorItem, int color) {
      ItemStack copy = armorItem.copy();
      if (color == Integer.MIN_VALUE) {
         copy.remove(DataComponents.DYED_COLOR);
      } else {
         copy.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
      }

      return copy;
   }

   public static ItemStack createFireworkStarItem(int color) {
      ItemStack stack = new ItemStack(Items.FIREWORK_STAR);
      if (color == Integer.MIN_VALUE) {
         stack.remove(DataComponents.FIREWORK_EXPLOSION);
         return stack;
      } else {
         IntArrayList colors = new IntArrayList();
         colors.add(color);
         FireworkExplosion explosion = new FireworkExplosion(Shape.SMALL_BALL, colors, new IntArrayList(), false, false);
         stack.set(DataComponents.FIREWORK_EXPLOSION, explosion);
         return stack;
      }
   }

   private static Provider registryAccess() {
      return ClientUtil.registryAccess();
   }
}

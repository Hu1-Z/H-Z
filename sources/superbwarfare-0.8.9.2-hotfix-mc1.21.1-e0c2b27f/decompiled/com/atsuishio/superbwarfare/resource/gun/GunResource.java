package com.atsuishio.superbwarfare.resource.gun;

import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.DefaultDataSupplier;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class GunResource implements DefaultDataSupplier<DefaultGunResource> {
   public static final LoadingCache<ItemStack, GunResource> RESOURCE_CACHE = CacheBuilder.newBuilder()
      .weakKeys()
      .weakValues()
      .build(new CacheLoader<ItemStack, GunResource>() {
         @NotNull
         public GunResource load(@NotNull ItemStack stack) {
            return new GunResource(stack);
         }
      });
   public final ItemStack stack;
   public final GunItem item;
   public final String id;
   private DefaultGunResource cache = null;

   private GunResource(ItemStack stack) {
      Item item = stack.getItem();
      GunItem gunItem = item instanceof GunItem ? (GunItem)item : null;
      boolean useEmpty = gunItem == null || stack.isEmpty();
      this.item = useEmpty ? (GunItem)ModItems.EMPTY_GUN.get() : gunItem;
      this.stack = stack;
      this.id = useEmpty ? "superbwarfare:empty_gun" : getRegistryId(stack.getItem());
   }

   public static DefaultGunResource compute(ItemStack stack) {
      return from(stack).compute();
   }

   public DefaultGunResource compute() {
      if (this.cache != null) {
         return this.cache;
      }

      DefaultGunResource defaultResource = this.getDefault().copy();
      this.cache = defaultResource;
      return defaultResource;
   }

   public void update() {
      this.cache = null;
   }

   public static DefaultGunResource getDefault(String id) {
      return CustomData.GUN_RESOURCE.getOrElseGet(id, DefaultGunResource::new);
   }

   public DefaultGunResource getDefault() {
      return CustomData.GUN_RESOURCE.getOrElseGet(this.id, DefaultGunResource::new);
   }

   public static DefaultGunResource getDefault(ItemStack stack) {
      return getDefault(stack.getItem());
   }

   public static DefaultGunResource getDefault(Item item) {
      return getDefault(getRegistryId(item));
   }

   public static GunResource create(Item item) {
      return from(new ItemStack(item));
   }

   public static GunResource from(ItemStack stack) {
      return (GunResource)RESOURCE_CACHE.getUnchecked(stack);
   }

   public static String getRegistryId(Item item) {
      String id = item.getDescriptionId();
      return id.substring(id.indexOf(".") + 1).replace('.', ':');
   }
}

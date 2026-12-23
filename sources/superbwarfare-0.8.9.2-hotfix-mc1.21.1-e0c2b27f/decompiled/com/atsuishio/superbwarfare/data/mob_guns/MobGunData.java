package com.atsuishio.superbwarfare.data.mob_guns;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.DataLoader;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.atsuishio.superbwarfare.tools.TagDataParser;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MobGunData {
   public static final LoadingCache<Mob, MobGunData> dataCache = CacheBuilder.newBuilder().weakKeys().weakValues().build(new CacheLoader<Mob, MobGunData>() {
      @NotNull
      public MobGunData load(@NotNull Mob mob) {
         return new MobGunData(mob);
      }
   });
   public final DefaultMobGunData data;
   private final Mob mob;
   private GunData gunData;
   private GunSpawnData selectedData;

   private MobGunData(Mob mob) {
      this.mob = mob;
      this.data = CustomData.MOB_GUNS.get(EntityType.getKey(mob.getType()).toString());
   }

   @Nullable
   public static MobGunData from(Mob mob) {
      String mobId = EntityType.getKey(mob.getType()).toString();
      return !CustomData.MOB_GUNS.containsKey(mobId) ? null : (MobGunData)dataCache.getUnchecked(mob);
   }

   @Nullable
   public GunData getGunData() {
      if (this.gunData != null) {
         return this.gunData;
      }

      List<GunSpawnData> guns = this.data.guns.list.stream().map(d -> d.value).toList();
      int totalWeight = guns.stream().mapToInt(g -> Math.max(0, g.weight)).sum();
      if (totalWeight <= 0) {
         return null;
      }

      int random = this.mob.level().random.nextInt(totalWeight);
      int currentWeight = 0;

      for (GunSpawnData gun : guns) {
         currentWeight += gun.weight;
         if (random < currentWeight) {
            this.selectedData = gun;
            break;
         }
      }

      if (this.selectedData == null) {
         return null;
      }

      String gunID = this.selectedData.id;
      ResourceLocation location = ResourceLocation.tryParse(gunID);
      if (location == null) {
         Mod.LOGGER.warn("invalid gun id: {}", gunID);
         return null;
      }

      Item item = (Item)BuiltInRegistries.ITEM.get(location);
      if (item != Items.AIR && item instanceof GunItem) {
         ItemStack stack = new ItemStack(item);
         if (this.selectedData.data != null) {
            NBTTool.saveTag(stack, TagDataParser.parseObject(this.selectedData.data));
         }

         GunData data = GunData.from(stack);
         if (this.selectedData.override != null) {
            data.propertyOverrideString.set(DataLoader.GSON.toJson(this.selectedData.override));
         }

         data.save();
         this.gunData = data;
         return data;
      } else {
         Mod.LOGGER.warn("invalid gun item {} for id {}", item, gunID);
         return null;
      }
   }

   public int goalWeight() {
      return this.data.goalWeight;
   }

   public double probability() {
      return Mth.clamp(this.data.probability, 0.0, 1.0);
   }

   public boolean spawnWithLoadedAmmo() {
      return this.selectedData.spawnWithLoadedAmmo;
   }

   public double shootDistance() {
      return this.selectedData.shootDistance;
   }

   public int backupAmmoCount() {
      return this.selectedData.backupAmmo;
   }

   public int aimTime() {
      return Math.max(0, this.selectedData.aimTime);
   }

   public long semiFireInterval() {
      return Math.max(0L, this.selectedData.semiFireInterval);
   }

   public boolean clearAimTimeWhenLostSight() {
      return this.selectedData.clearAimTimeWhenLostSight;
   }

   public boolean zoom() {
      return this.selectedData.zoom;
   }

   public double spread() {
      return this.selectedData.spread;
   }
}

package frontline.combat.fcp.balance;

import com.atsuishio.superbwarfare.block.entity.ChargingStationBlockEntity;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.ammo.AmmoBoxItem;
import frontline.combat.fcp.FcpWorldSettings;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public final class VehicleRearm {
   public static final int TICKS_PER_MAG = 170;
   private static final String PROGRESS = "fcp_rearm";
   private static final String LAST_TICK = "fcp_rearm_tick";
   private static final String BORN = "fcp_born";
   private static final int SMOKE_SALVOS = 2;
   private static final int FLARES = 8;

   private VehicleRearm() {
   }

   public static void service(VehicleEntity vehicle, int ticks) {
      CompoundTag data = vehicle.getPersistentData();
      long now = vehicle.level().getGameTime();
      if (data.getLong("fcp_rearm_tick") != now) {
         data.putLong("fcp_rearm_tick", now);
         recharge(vehicle, ticks);
         int progress = data.getInt("fcp_rearm") + ticks;
         if (progress >= 170) {
            progress -= 170;
            rearm(vehicle, false);
         }

         data.putInt("fcp_rearm", progress);
      }
   }

   private static void recharge(VehicleEntity vehicle, int ticks) {
      IEnergyStorage energy = (IEnergyStorage)vehicle.getCapability(EnergyStorage.ENTITY, null);
      if (energy != null && energy.canReceive()) {
         energy.receiveEnergy(ChargingStationBlockEntity.CHARGE_OTHER_SPEED * ticks, false);
      }
   }

   public static void onFirstTick(VehicleEntity vehicle) {
      if (!vehicle.level().isClientSide() && !vehicle.getPersistentData().getBoolean("fcp_born")) {
         vehicle.getPersistentData().putBoolean("fcp_born", true);
         if (FcpWorldSettings.current().fillNewVehicles()) {
            fillCombatLoad(vehicle);
         }
      }
   }

   public static void fillCombatLoad(VehicleEntity vehicle) {
      rearm(vehicle, true);
      if (vehicle.hasEnergyStorage()) {
         vehicle.setEnergy(vehicle.getMaxEnergy());
      }
   }

   private static void rearm(VehicleEntity vehicle, boolean full) {
      IItemHandler inv = (IItemHandler)vehicle.getCapability(ItemHandler.ENTITY);
      if (inv != null) {
         rearmDecoys(vehicle, inv, full);
         VehicleArmor.Profile p = VehicleArmor.profile(vehicle);
         if (p != null && !p.ammo().isEmpty()) {
            Map<String, GunData> guns = vehicle.getGunDataMap();
            Map<String, VehicleRearm.Pool> pools = new LinkedHashMap<>();

            for (Entry<String, VehicleArmor.Loadout> e : p.ammo().entrySet()) {
               String key = e.getKey();
               int hash = key.indexOf(35);
               String gun = hash < 0 ? key : key.substring(0, hash);
               int index = hash < 0 ? 0 : Integer.parseInt(key.substring(hash + 1));
               GunData data = guns.get(gun);
               if (data != null) {
                  List<AmmoConsumer> consumers = (List<AmmoConsumer>)data.get(GunProp.AMMO_CONSUMER);
                  if (consumers != null && index < consumers.size()) {
                     AmmoConsumer consumer = consumers.get(index);
                     if (consumer.getAmmo() != null) {
                        VehicleRearm.Pool pool = pools.computeIfAbsent(consumer.getAmmo(), k -> new VehicleRearm.Pool(data, consumer));
                        pool.wanted = pool.wanted + e.getValue().total();
                        if (pool.countedGuns.add(gun)) {
                           for (int j = 0; j < consumers.size(); j++) {
                              if (consumer.getAmmo().equals(consumers.get(j).getAmmo())) {
                                 pool.loaded = pool.loaded + loaded(data, consumers, j);
                              }
                           }
                        }

                        pool.step = pool.step + e.getValue().rounds();
                     }
                  }
               }
            }

            for (VehicleRearm.Pool pool : pools.values()) {
               int load = Math.max(1, pool.consumer.getLoadAmount());
               int carried = pool.consumer.count(pool.data, inv) * load;
               int missing = pool.wanted - pool.loaded - carried;
               int add = full ? missing : Math.min(pool.step, missing);
               if (add > 0) {
                  insert(inv, pool.consumer, add, load);
               }
            }

            for (GunData data : guns.values()) {
               data.cachedBackupAmmo = -1;
            }
         }
      }
   }

   private static void rearmDecoys(VehicleEntity vehicle, IItemHandler inv, boolean full) {
      if (vehicle.hasDecoy()) {
         boolean smoke = vehicle.hasSmokeDecoy();
         Item item = smoke ? (Item)ModItems.VEHICLE_SMOKE_AMMO.get() : (Item)ModItems.FLYING_FLARE_AMMO.get();
         int carried = 0;

         for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.is(item)) {
               carried += stack.getCount();
            }
         }

         int missing = (smoke ? 2 : 8) - vehicle.getDecoyCount() - carried;
         int add = !full && smoke ? Math.min(1, missing) : missing;
         if (add > 0) {
            ItemHandlerHelper.insertItemStacked(inv, new ItemStack(item, add), false);
         }
      }
   }

   private static int loaded(GunData data, List<AmmoConsumer> consumers, int index) {
      int selected = Math.min(data.selectedAmmoType.get(), consumers.size() - 1);
      if (selected == index) {
         return data.ammo.get();
      }

      String slot = consumers.get(index).getAmmoSlot();
      return selected >= 0 && slot.equals(consumers.get(selected).getAmmoSlot()) ? 0 : data.ammoSlot.getAmmo(slot);
   }

   private static void insert(IItemHandler inv, AmmoConsumer consumer, int rounds, int load) {
      Ammo type = consumer.getPlayerAmmoType();
      if (type != null) {
         rounds -= fillAmmoBoxes(inv, type, rounds);
         if (rounds > 0) {
            ItemStack box = new ItemStack((ItemLike)ModItems.AMMO_BOX.get());
            int put = Math.min(rounds, type.getAmmoBoxLimit());
            type.set(box, put);
            if (ItemHandlerHelper.insertItemStacked(inv, box, false).isEmpty()) {
               rounds -= put;
            }
         }

         if (rounds > 0) {
            consumer.withdraw(inv, rounds);
         }
      } else {
         consumer.withdraw(inv, (rounds + load - 1) / load);
      }
   }

   private static int fillAmmoBoxes(IItemHandler inv, Ammo type, int rounds) {
      int added = 0;

      for (int i = 0; i < inv.getSlots() && added < rounds; i++) {
         ItemStack stack = inv.getStackInSlot(i);
         if (stack.getItem() instanceof AmmoBoxItem && stack.getCount() == 1) {
            int room = type.getAmmoBoxLimit() - type.get(stack);
            int put = Math.min(room, rounds - added);
            if (put > 0 && type.add(stack, put)) {
               added += put;
            }
         }
      }

      return added;
   }

   private static final class Pool {
      final GunData data;
      final AmmoConsumer consumer;
      int wanted;
      int loaded;
      int step;
      final Set<String> countedGuns = new HashSet<>();

      Pool(GunData data, AmmoConsumer consumer) {
         this.data = data;
         this.consumer = consumer;
      }
   }
}

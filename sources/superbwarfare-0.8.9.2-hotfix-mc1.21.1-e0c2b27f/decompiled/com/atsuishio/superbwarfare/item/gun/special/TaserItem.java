package com.atsuishio.superbwarfare.item.gun.special;

import com.atsuishio.superbwarfare.client.renderer.gun.TaserItemRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.init.ModPerks;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class TaserItem extends GunGeoItem {
   public TaserItem() {
      super(new Properties());
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return TaserItemRenderer::new;
   }

   @Override
   public void afterShoot(@NotNull ShootParameters parameters) {
      super.afterShoot(parameters);
      GunData data = parameters.data;
      ItemStack stack = data.stack;
      int perkLevel = data.perk.getLevel(ModPerks.INSTANCE.getVOLT_OVERLOAD());
      IEnergyStorage energyStorage = (IEnergyStorage)stack.getCapability(EnergyStorage.ITEM);
      if (energyStorage != null) {
         energyStorage.extractEnergy(400 + 100 * perkLevel, false);
      }
   }

   @Override
   public boolean canShoot(GunData data, @Nullable Entity shooter) {
      int perkLevel = data.perk.getLevel(ModPerks.INSTANCE.getVOLT_OVERLOAD());
      IEnergyStorage energyStorage = (IEnergyStorage)data.stack.getCapability(EnergyStorage.ITEM);
      boolean hasEnoughEnergy = energyStorage != null && energyStorage.getEnergyStored() >= 400 + 100 * perkLevel;
      return !hasEnoughEnergy ? false : super.canShoot(data, shooter);
   }
}

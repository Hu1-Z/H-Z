package com.atsuishio.superbwarfare.item.gun.shotgun;

import com.atsuishio.superbwarfare.client.GunRendererBuilder;
import com.atsuishio.superbwarfare.client.model.item.Aa12ItemModel;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.init.ModRarities;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class Aa12Item extends GunGeoItem {
   public Aa12Item() {
      super(new Properties().rarity(ModRarities.LEGENDARY));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return GunRendererBuilder.simple(Aa12ItemModel::new);
   }

   @Override
   public boolean isOpenBolt(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasBulletInBarrel(@NotNull GunData data) {
      return true;
   }
}

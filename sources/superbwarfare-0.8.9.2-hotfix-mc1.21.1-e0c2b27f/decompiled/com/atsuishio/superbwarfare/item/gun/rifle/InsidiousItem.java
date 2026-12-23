package com.atsuishio.superbwarfare.item.gun.rifle;

import com.atsuishio.superbwarfare.client.renderer.gun.InsidiousItemRenderer;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class InsidiousItem extends GunGeoItem {
   public InsidiousItem() {
      super(new Properties().rarity(Rarity.EPIC));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return InsidiousItemRenderer::new;
   }
}

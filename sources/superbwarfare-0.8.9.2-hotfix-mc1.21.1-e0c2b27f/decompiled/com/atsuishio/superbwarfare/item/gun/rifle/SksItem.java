package com.atsuishio.superbwarfare.item.gun.rifle;

import com.atsuishio.superbwarfare.client.renderer.gun.SksItemRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class SksItem extends GunGeoItem {
   public SksItem() {
      super(new Properties().rarity(Rarity.RARE));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return SksItemRenderer::new;
   }

   @Override
   public boolean isOpenBolt(GunData data) {
      return true;
   }

   @Override
   public boolean hasBulletInBarrel(GunData data) {
      return true;
   }

   @Override
   public void whenNoAmmo(GunData data) {
      data.holdOpen.set(true);
   }

   @Override
   public void addReloadTimeBehavior(Map<Integer, Consumer<GunData>> behaviors) {
      super.addReloadTimeBehavior(behaviors);
      behaviors.put(14, data -> data.holdOpen.set(false));
   }
}

package com.raiiiden.fracturepoint.item;

import com.raiiiden.fracturepoint.client.render.GearClientExtensions;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class MeleeWeaponItem extends SwordItem {
   private final ResourceLocation model;
   private final ResourceLocation texture;

   public MeleeWeaponItem(int damage, float speed, int durability, ResourceLocation model, ResourceLocation texture) {
      super(Tiers.IRON, new Properties().stacksTo(1).durability(durability).attributes(SwordItem.createAttributes(Tiers.IRON, damage, speed)));
      this.model = model;
      this.texture = texture;
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(GearClientExtensions.geoItem(() -> this.model, () -> this.texture));
   }
}

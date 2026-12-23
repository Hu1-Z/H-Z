package com.railwayteam.railways.neoforge.datagen;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.palettes.painting.PaintPitcherItem;
import com.railwayteam.railways.registry.CRItems;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType.Builder;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.equipment.potatoCannon.AllPotatoProjectileEntityHitActions.PotionEffect;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ItemLike;

public class RailwaysPotatoProjectileTypes {
   public static void bootstrap(BootstrapContext<PotatoCannonProjectileType> ctx) {
      for (ItemEntry<? extends PaintPitcherItem> pitcher : CRItems.FILLED_PITCHERS) {
         String pitcherName = pitcher.getId().getPath();
         String projName = pitcherName.replace("_paint_pitcher", "_paint");
         register(
            ctx,
            projName,
            new Builder()
               .damage(3)
               .reloadTicks(15)
               .velocity(1.25F)
               .knockback(1.5F)
               .renderTumbling()
               .onEntityHit(new PotionEffect(MobEffects.POISON, 1, 100, false))
               .addItems(new ItemLike[]{(ItemLike)pitcher.get()})
               .build()
         );
      }
   }

   private static void register(BootstrapContext<PotatoCannonProjectileType> ctx, String name, PotatoCannonProjectileType type) {
      ctx.register(ResourceKey.create(CreateRegistries.POTATO_PROJECTILE_TYPE, Railways.asResource(name)), type);
   }
}

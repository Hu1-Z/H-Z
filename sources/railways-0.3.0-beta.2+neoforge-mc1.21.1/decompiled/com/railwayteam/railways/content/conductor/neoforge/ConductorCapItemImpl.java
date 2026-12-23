package com.railwayteam.railways.content.conductor.neoforge;

import com.railwayteam.railways.content.conductor.ConductorCapItem;
import com.railwayteam.railways.content.conductor.ConductorCapModel;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class ConductorCapItemImpl extends ConductorCapItem {
   protected ConductorCapItemImpl(Properties props, DyeColor color) {
      super(props, color);
   }

   public static ConductorCapItem create(Properties props, DyeColor color) {
      return new ConductorCapItemImpl(props, color);
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         @Nonnull
         public Model getGenericArmorModel(LivingEntity entityLiving, ItemStack itemStack, EquipmentSlot armorSlot, HumanoidModel<?> _default) {
            return ConductorCapModel.of(itemStack, _default, entityLiving);
         }

         public int getArmorLayerTintColor(ItemStack stack, LivingEntity entity, Layer layer, int layerIdx, int fallbackColor) {
            return stack.getItem() instanceof ConductorCapItem ? 0 : fallbackColor;
         }
      });
      super.initializeClient(consumer);
   }

   public boolean isEnderMask(ItemStack stack, Player player, EnderMan endermanEntity) {
      return true;
   }
}

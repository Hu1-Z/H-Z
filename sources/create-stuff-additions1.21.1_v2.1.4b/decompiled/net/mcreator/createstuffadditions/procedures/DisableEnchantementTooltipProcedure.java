package net.mcreator.createstuffadditions.procedures;

import java.util.List;
import javax.annotation.Nullable;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(Dist.CLIENT)
public class DisableEnchantementTooltipProcedure {
   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public static void onItemTooltip(ItemTooltipEvent event) {
      execute(event, event.getEntity(), event.getItemStack(), event.getToolTip());
   }

   public static void execute(Entity entity, ItemStack itemstack, List<Component> tooltip) {
      execute(null, entity, itemstack, tooltip);
   }

   private static void execute(@Nullable Event event, Entity entity, ItemStack itemstack, List<Component> tooltip) {
      if (entity != null && tooltip != null) {
         String enchant_translate = "";
         if (itemstack.isEnchanted()) {
            if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == Blocks.AIR.asItem()
               && (entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).getItem() != Blocks.AIR.asItem()) {
            }

            for (int index0 = 0; index0 < tooltip.size(); index0++) {
               if (tooltip.get(index0).getString().contains(Component.translatable("enchantment.create_sa.above_the_clouds").getString())
                  && !CreateSaModVariables.MapVariables.get(entity.level()).enableAboveCloudEnchant) {
                  enchant_translate = Component.translatable("enchantment.create_sa.above_the_clouds").getString();
               } else if (tooltip.get(index0).getString().contains(Component.translatable("enchantment.create_sa.digging").getString())
                  && !CreateSaModVariables.MapVariables.get(entity.level()).enableDiggingEnchant) {
                  enchant_translate = Component.translatable("enchantment.create_sa.digging").getString();
               } else if (tooltip.get(index0).getString().contains(Component.translatable("enchantment.create_sa.impact").getString())
                  && !CreateSaModVariables.MapVariables.get(entity.level()).enableImpactEnchant) {
                  enchant_translate = Component.translatable("enchantment.create_sa.impact").getString();
               } else if (tooltip.get(index0).getString().contains(Component.translatable("enchantment.create_sa.gravity_gun").getString())
                  && !CreateSaModVariables.MapVariables.get(entity.level()).enableGravityGunEnchant) {
                  enchant_translate = Component.translatable("enchantment.create_sa.gravity_gun").getString();
               } else if (tooltip.get(index0).getString().contains(Component.translatable("enchantment.create_sa.hellfire").getString())
                  && !CreateSaModVariables.MapVariables.get(entity.level()).enableHellfireEnchant) {
                  enchant_translate = Component.translatable("enchantment.create_sa.hellfire").getString();
               } else {
                  if (!tooltip.get(index0).getString().contains(Component.translatable("enchantment.create_sa.chunk_eater").getString())
                     || CreateSaModVariables.MapVariables.get(entity.level()).enableChunkEaterEnchant) {
                     continue;
                  }

                  enchant_translate = Component.translatable("enchantment.create_sa.chunk_eater").getString();
               }

               tooltip.remove(index0);
               tooltip.add(index0, Component.literal("§4" + enchant_translate + " " + Component.translatable("enchantment.create_sa.disabled").getString()));
            }
         }
      }
   }
}

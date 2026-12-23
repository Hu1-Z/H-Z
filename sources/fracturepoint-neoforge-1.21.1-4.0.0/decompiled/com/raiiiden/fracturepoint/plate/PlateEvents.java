package com.raiiiden.fracturepoint.plate;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.init.FPSounds;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.pack.PlateMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre;

@EventBusSubscriber(modid = "fracturepoint")
public final class PlateEvents {
   private static final ResourceLocation SPEED_MODIFIER = FracturePoint.id("plates");

   private PlateEvents() {
   }

   @SubscribeEvent
   public static void onHurt(LivingIncomingDamageEvent event) {
      LivingEntity wearer = event.getEntity();
      ItemStack chest = wearer.getItemBySlot(EquipmentSlot.CHEST);
      if (PlateCarrier.isCarrier(chest)) {
         Vec3 source = event.getSource().getSourcePosition();
         if (source != null || (Boolean)FPConfig.PLATES_FROM_ALL_DAMAGE.get()) {
            PlateCarrier.Side side = PlateCarrier.Side.FRONT;
            if (source != null) {
               Vec3 toSource = source.subtract(wearer.position()).normalize();
               if (wearer.getLookAngle().dot(toSource) <= 0.0) {
                  side = PlateCarrier.Side.BACK;
               }
            }

            PlateData plate = PlateCarrier.get(chest, side);
            if (plate != null && !plate.isBroken()) {
               float damage = event.getAmount();
               event.setAmount(damage * (1.0F - plate.reduction(damage)));
               PlateMaterial material = plate.materialDefinition();
               float wear = material == null ? 1.0F : material.wear();
               PlateData worn = plate.withDurability(plate.durability() - damage * wear);
               PlateCarrier.set(chest, side, worn);
               feedback(wearer, side, damage, worn.isBroken());
            }
         }
      }
   }

   private static void feedback(LivingEntity wearer, PlateCarrier.Side side, float damage, boolean broke) {
      float volume = 0.7F + Math.min(damage / 20.0F, 0.5F);
      float pitch = 0.9F + wearer.getRandom().nextFloat() * 0.2F;
      wearer.level()
         .playSound(
            null,
            wearer.getX(),
            wearer.getY() + wearer.getBbHeight() * 0.65,
            wearer.getZ(),
            (SoundEvent)FPSounds.PLATE_HIT.get(),
            wearer.getSoundSource(),
            volume,
            pitch
         );
      if (broke) {
         wearer.level()
            .playSound(
               null,
               wearer.getX(),
               wearer.getY() + wearer.getBbHeight() * 0.65,
               wearer.getZ(),
               (SoundEvent)FPSounds.ARMOR_BREAK.get(),
               wearer.getSoundSource(),
               1.0F,
               1.0F
            );
      }

      if (wearer instanceof ServerPlayer player) {
         FPNetwork.sendPlateHit(player, side == PlateCarrier.Side.FRONT, Math.min(1.0F, 0.3F + damage / 14.0F), broke);
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Pre event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide) {
         AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
         if (speed != null) {
            float total = 0.0F;
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (!player.isSpectator() && PlateCarrier.isCarrier(chest)) {
               for (PlateCarrier.Side side : PlateCarrier.Side.values()) {
                  PlateData plate = PlateCarrier.get(chest, side);
                  if (plate != null && !plate.isBroken() && plate.materialDefinition() != null) {
                     total += plate.materialDefinition().speedModifier();
                  }
               }
            }

            AttributeModifier current = speed.getModifier(SPEED_MODIFIER);
            if (Math.abs(total) < 0.001F) {
               if (current != null) {
                  speed.removeModifier(SPEED_MODIFIER);
               }
            } else if (current == null || Math.abs(current.amount() - total) > 0.001F) {
               if (current != null) {
                  speed.removeModifier(SPEED_MODIFIER);
               }

               speed.addTransientModifier(new AttributeModifier(SPEED_MODIFIER, total, Operation.ADD_MULTIPLIED_TOTAL));
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRightClickItem(RightClickItem event) {
      PlateActions.InsertPlate plate = PlateActions.plateOf(event.getItemStack());
      if (plate != null) {
         Component failure = PlateActions.checkInsert(event.getEntity(), plate, event.getItemStack());
         if (failure != null) {
            event.setCanceled(true);
            if (!event.getLevel().isClientSide) {
               event.getEntity().displayClientMessage(failure, true);
            }
         }
      }
   }
}

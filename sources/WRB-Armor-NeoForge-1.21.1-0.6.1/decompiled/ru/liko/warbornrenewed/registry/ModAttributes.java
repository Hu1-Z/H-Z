package ru.liko.warbornrenewed.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModAttributes {
   public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, "warbornrenewed");
   public static final DeferredHolder<Attribute, Attribute> BULLET_RESISTANCE = ATTRIBUTES.register(
      "bullet_resistance", () -> new RangedAttribute("attribute.warbornrenewed.bullet_resistance", 0.0, 0.0, 1.0).setSyncable(true)
   );
   public static final DeferredHolder<Attribute, Attribute> PROTECTION_CLASS = ATTRIBUTES.register(
      "protection_class", () -> new RangedAttribute("attribute.warbornrenewed.protection_class", 0.0, 0.0, 6.0).setSyncable(true)
   );
   public static final DeferredHolder<Attribute, Attribute> BLAST_DAMAGE_MULTIPLIER = ATTRIBUTES.register(
      "blast_damage_multiplier", () -> new RangedAttribute("attribute.warbornrenewed.blast_damage_multiplier", 1.0, 0.0, 2.0).setSyncable(true)
   );
   public static final DeferredHolder<Attribute, Attribute> ARMOR_MOVEMENT_SPEED = ATTRIBUTES.register(
      "armor_movement_speed", () -> new RangedAttribute("attribute.warbornrenewed.armor_movement_speed", 0.0, -0.5, 0.2).setSyncable(true)
   );

   public static void register(IEventBus eventBus) {
      ATTRIBUTES.register(eventBus);
   }

   public static double getBulletResistance(LivingEntity livingEntity) {
      AttributeInstance instance = livingEntity.getAttribute(BULLET_RESISTANCE);
      return instance != null ? instance.getValue() : 0.0;
   }

   public static int getProtectionClass(LivingEntity livingEntity) {
      AttributeInstance instance = livingEntity.getAttribute(PROTECTION_CLASS);
      return instance != null ? (int)instance.getValue() : 0;
   }

   public static boolean isPenetrated(int protectionClass, double bulletEnergy) {
      double[] energyThresholds = new double[]{0.0, 600.0, 800.0, 1000.0, 3500.0, 5000.0, 8000.0};
      return protectionClass >= 0 && protectionClass < energyThresholds.length ? bulletEnergy > energyThresholds[protectionClass] : true;
   }

   public static double calculateDamage(double initialDamage, double bulletResistance, boolean isPenetrated) {
      if (!isPenetrated) {
         return initialDamage * (1.0 - bulletResistance);
      }

      double damageReduction = bulletResistance * 0.5;
      return initialDamage * (1.0 - damageReduction);
   }
}

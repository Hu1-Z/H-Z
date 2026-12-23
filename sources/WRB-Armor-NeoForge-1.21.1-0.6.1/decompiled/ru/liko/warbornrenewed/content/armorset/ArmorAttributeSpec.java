package ru.liko.warbornrenewed.content.armorset;

import com.google.common.base.Preconditions;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import ru.liko.warbornrenewed.Warbornrenewed;
import ru.liko.warbornrenewed.registry.ModAttributes;

public final class ArmorAttributeSpec {
   private final Supplier<Attribute> attribute;
   private final String idSuffix;
   private final Operation operation;
   private final double baseValue;
   private final boolean scaleWithDurability;

   private ArmorAttributeSpec(Supplier<Attribute> attribute, String idSuffix, Operation operation, double baseValue, boolean scaleWithDurability) {
      this.attribute = Objects.requireNonNull(attribute, "attribute");
      this.idSuffix = Objects.requireNonNull(idSuffix, "idSuffix");
      this.operation = Objects.requireNonNull(operation, "operation");
      this.baseValue = baseValue;
      this.scaleWithDurability = scaleWithDurability;
   }

   public Attribute attribute() {
      return this.attribute.get();
   }

   public double value() {
      return this.baseValue;
   }

   public AttributeModifier createModifier(ResourceLocation id, ItemStack stack, String itemId, EquipmentSlot slot) {
      Preconditions.checkNotNull(id, "id");
      Preconditions.checkNotNull(stack, "stack");
      Preconditions.checkNotNull(itemId, "itemId");
      double amount = this.baseValue;
      if (this.scaleWithDurability && stack.isDamageableItem() && stack.getMaxDamage() > 0) {
         double ratio = 1.0 - (double)stack.getDamageValue() / stack.getMaxDamage();
         amount *= Math.max(0.0, ratio);
      }

      ResourceLocation modifierId = Warbornrenewed.id(itemId.replace(":", "_") + "/" + this.idSuffix + "/" + slot.getName());
      return new AttributeModifier(modifierId, amount, this.operation);
   }

   public static ArmorAttributeSpec bulletResistance(double value) {
      return bulletResistance(value, true);
   }

   public static ArmorAttributeSpec bulletResistance(double value, boolean scaleWithDurability) {
      return new ArmorAttributeSpec(ModAttributes.BULLET_RESISTANCE::get, "bullet_resistance", Operation.ADD_VALUE, value, scaleWithDurability);
   }

   public static ArmorAttributeSpec protectionClass(int protectionClass) {
      return new ArmorAttributeSpec(ModAttributes.PROTECTION_CLASS::get, "protection_class", Operation.ADD_VALUE, protectionClass, false);
   }

   public static ArmorAttributeSpec blastResistance(double resistance) {
      return new ArmorAttributeSpec(ModAttributes.BLAST_DAMAGE_MULTIPLIER::get, "blast_damage_multiplier", Operation.ADD_MULTIPLIED_BASE, -resistance, false);
   }

   public static ArmorAttributeSpec movementSpeed(double speedModifier) {
      return new ArmorAttributeSpec(ModAttributes.ARMOR_MOVEMENT_SPEED::get, "armor_movement_speed", Operation.ADD_VALUE, speedModifier, false);
   }

   public static ArmorAttributeSpec of(Supplier<Attribute> attribute, String idSuffix, Operation operation, double value, boolean scaleWithDurability) {
      return new ArmorAttributeSpec(attribute, idSuffix, operation, value, scaleWithDurability);
   }
}

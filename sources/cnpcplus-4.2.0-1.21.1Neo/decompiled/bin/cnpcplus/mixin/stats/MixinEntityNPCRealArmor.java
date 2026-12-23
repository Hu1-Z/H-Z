package bin.cnpcplus.mixin.stats;

import bin.cnpcplus.config.CnpcPlusConfig;
import net.minecraft.core.Holder;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class MixinEntityNPCRealArmor {
   private static final EquipmentSlot[] CNPCPLUS$ARMOR_SLOTS = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };

   @Inject(
      method = "getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F",
      at = @At("HEAD"),
      cancellable = true,
      require = 1,
      remap = false
   )
   private void cnpcplus$realArmor(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
      if ((Boolean)CnpcPlusConfig.REAL_ARMOR_ENABLED.get()) {
         if (source != null && !(damage <= 0.0F) && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            EntityNPCInterface npc = (EntityNPCInterface)this;
            if (npc.role == null || npc.role.getType() != 6 || (Boolean)CnpcPlusConfig.REAL_ARMOR_OVERRIDE_COMPANION.get()) {
               double armor = 0.0;
               double toughness = 0.0;

               for (EquipmentSlot slot : CNPCPLUS$ARMOR_SLOTS) {
                  ItemStack stack = npc.getItemBySlot(slot);
                  if (!stack.isEmpty()) {
                     armor += cnpcplus$slotAttribute(stack, slot, Attributes.ARMOR);
                     toughness += cnpcplus$slotAttribute(stack, slot, Attributes.ARMOR_TOUGHNESS);
                  }
               }

               if (!(armor <= 0.0) || npc.getArmorValue() > 0) {
                  armor = Math.max(armor, npc.getArmorValue());
                  toughness = Math.max(toughness, npc.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
                  LivingEntity entity = npc;
                  cir.setReturnValue(CombatRules.getDamageAfterAbsorb(entity, damage, source, (float)armor, (float)toughness));
               }
            }
         }
      }
   }

   @Unique
   private static double cnpcplus$slotAttribute(ItemStack stack, EquipmentSlot slot, Holder<Attribute> attribute) {
      double[] acc = new double[]{0.0, 0.0, 1.0};
      stack.forEachModifier(slot, (attr, modifier) -> {
         if (attr.value() == attribute.value()) {
            Operation op = modifier.operation();
            if (op == Operation.ADD_VALUE) {
               acc[0] += modifier.amount();
            } else if (op == Operation.ADD_MULTIPLIED_BASE) {
               acc[1] += modifier.amount();
            } else if (op == Operation.ADD_MULTIPLIED_TOTAL) {
               acc[2] *= 1.0 + modifier.amount();
            }
         }
      });
      double value = acc[0] * (1.0 + acc[1]) * acc[2];
      return Double.isFinite(value) ? Math.max(0.0, value) : 0.0;
   }
}

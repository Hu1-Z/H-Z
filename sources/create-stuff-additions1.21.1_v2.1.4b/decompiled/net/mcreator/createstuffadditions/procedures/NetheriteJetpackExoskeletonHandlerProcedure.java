package net.mcreator.createstuffadditions.procedures;

import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

@EventBusSubscriber
public final class NetheriteJetpackExoskeletonHandlerProcedure {
   public static final String NETHERITE_DIVING_BITS_KEY = "CreateStuffNetheriteDivingBits";
   public static final String FIRE_IMMUNE_KEY = "CreateStuffFireImmune";

   @SubscribeEvent
   public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event) {
      EquipmentSlot slot = event.getSlot();
      if (slot.getType() == Type.HUMANOID_ARMOR) {
         LivingEntity entity = event.getEntity();
         ItemStack to = event.getTo();
         if (slot == EquipmentSlot.HEAD) {
            if (isNetheriteDivingHelmet(to)) {
               setBit(entity, slot);
            } else {
               clearBit(entity, slot);
            }
         } else if (slot == EquipmentSlot.CHEST) {
            if (isNetheriteBacktank(to) && BacktankUtil.hasAirRemaining(to)) {
               setBit(entity, slot);
            } else if (entity.getItemBySlot(EquipmentSlot.CHEST).is(ItemTags.create(ResourceLocation.parse("create_sa:netherite_chest_substitute")))) {
               setBit(entity, slot);
            } else {
               clearBit(entity, slot);
            }
         } else if (slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET) {
            if (isNetheriteArmor(to)) {
               setBit(entity, slot);
            } else {
               clearBit(entity, slot);
            }
         }
      }
   }

   public static boolean isNetheriteDivingHelmet(ItemStack stack) {
      return stack.getItem() instanceof DivingHelmetItem && isNetheriteArmor(stack);
   }

   public static boolean isNetheriteBacktank(ItemStack stack) {
      return stack.is(AllItemTags.PRESSURIZED_AIR_SOURCES.tag) && isNetheriteArmor(stack);
   }

   public static boolean isNetheriteArmor(ItemStack stack) {
      return stack.getItem() instanceof ArmorItem && stack.has(DataComponents.FIRE_RESISTANT);
   }

   public static void setBit(LivingEntity entity, EquipmentSlot slot) {
      CompoundTag nbt = entity.getPersistentData();
      byte bits = nbt.getByte("CreateStuffNetheriteDivingBits");
      if ((bits & 15) != 15) {
         bits = (byte)(bits | 1 << slot.getIndex());
         nbt.putByte("CreateStuffNetheriteDivingBits", bits);
         if ((bits & 15) == 15) {
            setFireImmune(entity, true);
         }
      }
   }

   public static void clearBit(LivingEntity entity, EquipmentSlot slot) {
      CompoundTag nbt = entity.getPersistentData();
      if (nbt.contains("CreateStuffNetheriteDivingBits")) {
         byte bits = nbt.getByte("CreateStuffNetheriteDivingBits");
         boolean prevFullSet = (bits & 15) == 15;
         bits = (byte)(bits & ~(1 << slot.getIndex()));
         nbt.putByte("CreateStuffNetheriteDivingBits", bits);
         if (prevFullSet) {
            setFireImmune(entity, false);
         }
      }
   }

   public static void setFireImmune(LivingEntity entity, boolean fireImmune) {
      entity.getPersistentData().putBoolean("CreateStuffFireImmune", fireImmune);
   }
}

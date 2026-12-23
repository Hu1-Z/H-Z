package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.item.PatchItem;
import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class PatchSlots {
   private static final String PATCHES = "fp_patches/";
   private static final String OFFSETS = "fp_patch_offsets";
   public static final float MAX_PLACE = 24.0F;

   private PatchSlots() {
   }

   public static List<ArmorDefinition.PatchSlot> slots(ItemStack gear) {
      ArmorDefinition armor = Gear.of(gear);
      return armor != null ? armor.patchSlots() : List.of();
   }

   public static Map<String, ItemStack> patches(ItemStack gear) {
      Map<String, ItemStack> out = new LinkedHashMap<>();
      if (!hasAny(gear)) {
         return out;
      }

      for (ArmorDefinition.PatchSlot slot : slots(gear)) {
         ItemStack patch = get(gear, slot.id());
         if (!patch.isEmpty()) {
            out.put(slot.id(), patch);
         }
      }

      return out;
   }

   public static ItemStack get(ItemStack gear, String slot) {
      return StackData.fitted(gear, "fp_patches/" + slot);
   }

   public static boolean attach(ItemStack gear, ItemStack patch) {
      if (!(patch.getItem() instanceof PatchItem)) {
         return false;
      }

      for (ArmorDefinition.PatchSlot slot : slots(gear)) {
         if (get(gear, slot.id()).isEmpty()) {
            StackData.setFitted(gear, "fp_patches/" + slot.id(), patch.copyWithCount(1));
            return true;
         }
      }

      return false;
   }

   public static ItemStack detachLast(ItemStack gear) {
      List<ArmorDefinition.PatchSlot> slots = slots(gear);

      for (int i = slots.size() - 1; i >= 0; i--) {
         ItemStack patch = get(gear, slots.get(i).id());
         if (!patch.isEmpty()) {
            StackData.setFitted(gear, "fp_patches/" + slots.get(i).id(), ItemStack.EMPTY);
            return patch;
         }
      }

      return ItemStack.EMPTY;
   }

   public static boolean hasAny(ItemStack gear) {
      return StackData.hasFittedWithPrefix(gear, "fp_patches/");
   }

   public static void set(ItemStack gear, String slot, ItemStack patch) {
      StackData.setFitted(gear, "fp_patches/" + slot, patch.isEmpty() ? ItemStack.EMPTY : patch.copyWithCount(1));
   }

   public static float[] place(ItemStack gear, String slot) {
      CompoundTag tag = StackData.tag(gear);
      if (tag != null && tag.getCompound("fp_patch_offsets").contains(slot)) {
         CompoundTag offset = tag.getCompound("fp_patch_offsets").getCompound(slot);
         int face = offset.contains("face") ? offset.getInt("face") : -1;
         return new float[]{Math.max(-1, Math.min(3, face)), offset.getFloat("x"), offset.getFloat("y")};
      } else {
         return new float[]{-1.0F, 0.0F, 0.0F};
      }
   }

   public static void nudge(ItemStack gear, String slot, float dx, float dy) {
      float[] now = place(gear, slot);
      setPlace(gear, slot, (int)now[0], now[1] + dx, now[2] + dy);
   }

   public static void setPlace(ItemStack gear, String slot, int face, float x, float y) {
      face = Math.max(-1, Math.min(3, face));
      x = clamp(x);
      y = clamp(y);
      CompoundTag current = StackData.tag(gear);
      CompoundTag offsets = current == null ? new CompoundTag() : current.getCompound("fp_patch_offsets").copy();
      if (face < 0 && x == 0.0F && y == 0.0F) {
         offsets.remove(slot);
      } else {
         CompoundTag offset = new CompoundTag();
         if (face >= 0) {
            offset.putInt("face", face);
         }

         offset.putFloat("x", x);
         offset.putFloat("y", y);
         offsets.put(slot, offset);
      }

      StackData.edit(gear, tag -> {
         if (offsets.isEmpty()) {
            tag.remove("fp_patch_offsets");
         } else {
            tag.put("fp_patch_offsets", offsets);
         }
      });
   }

   private static float clamp(float value) {
      return Math.max(-24.0F, Math.min(24.0F, Math.round(value * 8.0F) / 8.0F));
   }
}

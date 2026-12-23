package net.mcreator.createstuffadditions.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public class DroneControllerRightclickedProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, ItemStack itemstack) {
      if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagAction")) {
         String _tagName = "tagAction";
         boolean _tagValue = false;
         CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagAction", false));
         if (world instanceof Level _level) {
            if (!_level.isClientSide()) {
               _level.playSound(
                  null,
                  BlockPos.containing(x, y, z),
                  (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.stone_button.click_off")),
                  SoundSource.NEUTRAL,
                  0.25F,
                  -2.0F
               );
            } else {
               _level.playLocalSound(
                  x,
                  y,
                  z,
                  (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.stone_button.click_off")),
                  SoundSource.NEUTRAL,
                  0.25F,
                  -2.0F,
                  false
               );
            }
         }
      } else {
         String _tagName = "tagPulseAction";
         boolean _tagValue = true;
         CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagPulseAction", true));
         _tagName = "tagAction";
         _tagValue = true;
         CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagAction", true));
         if (world instanceof Level _level) {
            if (!_level.isClientSide()) {
               _level.playSound(
                  null,
                  BlockPos.containing(x, y, z),
                  (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.stone_button.click_on")),
                  SoundSource.NEUTRAL,
                  0.25F,
                  -2.0F
               );
            } else {
               _level.playLocalSound(
                  x,
                  y,
                  z,
                  (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.stone_button.click_on")),
                  SoundSource.NEUTRAL,
                  0.25F,
                  -2.0F,
                  false
               );
            }
         }
      }
   }
}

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

public class BlockPickerRightclickedProcedure {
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
                  (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.beacon.deactivate")),
                  SoundSource.NEUTRAL,
                  0.1F,
                  -4.0F
               );
            } else {
               _level.playLocalSound(
                  x,
                  y,
                  z,
                  (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.beacon.deactivate")),
                  SoundSource.NEUTRAL,
                  0.1F,
                  -4.0F,
                  false
               );
            }
         }
      } else {
         String _tagName = "tagAction";
         boolean _tagValue = true;
         CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagAction", true));
         if (world instanceof Level _level) {
            if (!_level.isClientSide()) {
               _level.playSound(
                  null,
                  BlockPos.containing(x, y, z),
                  (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.beacon.activate")),
                  SoundSource.NEUTRAL,
                  0.1F,
                  -4.0F
               );
            } else {
               _level.playLocalSound(
                  x,
                  y,
                  z,
                  (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.beacon.activate")),
                  SoundSource.NEUTRAL,
                  0.1F,
                  -4.0F,
                  false
               );
            }
         }
      }
   }
}

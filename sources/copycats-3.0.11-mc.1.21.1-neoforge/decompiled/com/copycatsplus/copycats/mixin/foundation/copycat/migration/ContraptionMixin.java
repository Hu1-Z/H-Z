package com.copycatsplus.copycats.mixin.foundation.copycat.migration;

import com.copycatsplus.copycats.foundation.copycat.MigrationManager;
import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.HashMapPalette;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Contraption.class, remap = false)
public class ContraptionMixin {
   @Inject(
      method = "readStructureBlockInfo(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/world/level/chunk/HashMapPalette;)Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$StructureBlockInfo;",
      at = @At("RETURN"),
      cancellable = true
   )
   private static void readStructureBlockInfo(CompoundTag blockListEntry, HashMapPalette<BlockState> palette, CallbackInfoReturnable<StructureBlockInfo> cir) {
      cir.setReturnValue(MigrationManager.migrateStructure((StructureBlockInfo)cir.getReturnValue()));
   }

   @Inject(
      method = "legacyReadStructureBlockInfo(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderGetter;)Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$StructureBlockInfo;",
      at = @At("RETURN"),
      cancellable = true
   )
   private static void legacyReadStructureBlockInfo(
      CompoundTag blockListEntry, HolderGetter<Block> holderGetter, CallbackInfoReturnable<StructureBlockInfo> cir
   ) {
      cir.setReturnValue(MigrationManager.migrateStructure((StructureBlockInfo)cir.getReturnValue()));
   }
}

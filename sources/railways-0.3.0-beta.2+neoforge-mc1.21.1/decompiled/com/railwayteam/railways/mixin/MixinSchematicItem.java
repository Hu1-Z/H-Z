package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.base.datafixerapi.DataFixesInternals;
import com.simibubi.create.content.schematics.SchematicItem;
import java.io.DataInput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.util.datafix.DataFixTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SchematicItem.class)
public class MixinSchematicItem {
   @WrapOperation(
      method = "loadSchematic",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NbtIo;read(Ljava/io/DataInput;Lnet/minecraft/nbt/NbtAccounter;)Lnet/minecraft/nbt/CompoundTag;")
   )
   private static CompoundTag datafixSchematic(DataInput input, NbtAccounter accounter, Operation<CompoundTag> original) {
      CompoundTag tag = (CompoundTag)original.call(new Object[]{input, accounter});
      return DataFixesInternals.get().updateWithAllFixers(DataFixTypes.STRUCTURE, tag);
   }
}

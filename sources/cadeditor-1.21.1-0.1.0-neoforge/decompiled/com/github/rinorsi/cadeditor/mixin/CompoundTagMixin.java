package com.github.rinorsi.cadeditor.mixin;

import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CompoundTag.class)
public interface CompoundTagMixin {
   @Invoker("entrySet")
   Set<Entry<String, Tag>> getEntries();
}

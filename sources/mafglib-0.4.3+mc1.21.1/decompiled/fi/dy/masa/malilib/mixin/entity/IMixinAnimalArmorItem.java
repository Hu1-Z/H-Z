package fi.dy.masa.malilib.mixin.entity;

import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.AnimalArmorItem.BodyType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AnimalArmorItem.class)
public interface IMixinAnimalArmorItem {
   @Accessor("bodyType")
   BodyType malilib_getAnimalArmorType();
}

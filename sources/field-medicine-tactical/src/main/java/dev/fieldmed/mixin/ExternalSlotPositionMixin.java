package dev.fieldmed.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Move the real native slot (including mouse hitbox), not only the drawn cell. */
@Mixin(Slot.class)
public interface ExternalSlotPositionMixin {
    @Mutable @Accessor("y")
    void fieldmed$setY(int value);
}

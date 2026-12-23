package top.cnpcplus.mixin;

import noppes.npcs.constants.EnumScriptType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = EnumScriptType.class, remap = false)
public abstract class MixinScriptTypes {
}

package dev.lopyluna.dndesires.mixins;

import com.simibubi.create.content.kinetics.saw.TreeCutter.Tree;
import java.util.List;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = Tree.class, remap = false)
public interface TreeAccessor {
   @Accessor("logs")
   List<BlockPos> logs();

   @Accessor("leaves")
   List<BlockPos> leaves();

   @Accessor("attachments")
   List<BlockPos> attachments();
}

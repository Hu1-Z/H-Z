package dev.lopyluna.dndesires.compat.jei.category;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory.Info;
import com.simibubi.create.compat.jei.category.ProcessingViaFanCategory.MultiOutput;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import dev.lopyluna.dndesires.content.recipes.SandingRecipe;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

public class SandingCategory extends MultiOutput<SandingRecipe> {
   public SandingCategory(Info<SandingRecipe> info) {
      super(info);
   }

   protected void renderAttachedBlock(@NotNull GuiGraphics graphics) {
      GuiGameElement.of(Blocks.SAND.defaultBlockState()).scale(24.0).atLocal(0.0, 0.0, 2.0).lighting(AnimatedKinetics.DEFAULT_LIGHTING).render(graphics);
   }
}

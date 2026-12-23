package com.github.rinorsi.cadeditor.mixin;

import java.util.function.BiFunction;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EditBox.class)
public interface EditBoxMixin {
   @Accessor("value")
   void setRawValue(String var1);

   @Accessor("focusedTime")
   long getFocusedTime();

   @Accessor("bordered")
   boolean isBordered();

   @Accessor("canLoseFocus")
   boolean canLoseFocus();

   @Accessor("isEditable")
   boolean isEditable();

   @Accessor("displayPos")
   int getDisplayPos();

   @Accessor("displayPos")
   void setDisplayPos(int var1);

   @Accessor("cursorPos")
   int getCursorPos();

   @Accessor("highlightPos")
   int getHighlightPos();

   @Accessor("textColor")
   int getTextColor();

   @Accessor("textColorUneditable")
   int getTextColorUneditable();

   @Accessor("suggestion")
   String getSuggestion();

   @Accessor("formatter")
   BiFunction<String, Integer, FormattedCharSequence> getFormatter();

   @Invoker("getMaxLength")
   int invokeGetMaxLength();

   @Invoker("renderHighlight")
   void invokeRenderHighlight(GuiGraphics var1, int var2, int var3, int var4, int var5);
}

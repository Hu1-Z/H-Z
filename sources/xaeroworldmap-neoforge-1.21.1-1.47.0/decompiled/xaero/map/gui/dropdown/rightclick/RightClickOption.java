package xaero.map.gui.dropdown.rightclick;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import xaero.map.gui.IRightClickableElement;

public abstract class RightClickOption {
   protected final String name;
   protected final Style style;
   protected int index;
   protected boolean active;
   protected IRightClickableElement target;
   protected Object[] nameFormatArgs;

   public RightClickOption(String name, Style style, int index, IRightClickableElement target) {
      this.name = name;
      this.style = style;
      this.index = index;
      this.active = true;
      this.target = target;
      this.nameFormatArgs = new Object[0];
   }

   public RightClickOption(String name, int index, IRightClickableElement target) {
      this(name, Style.EMPTY, index, target);
   }

   public abstract void onAction(Screen var1);

   public boolean onSelected(Screen screen) {
      boolean active = this.isActive();
      if (active && this.target.isRightClickValid()) {
         this.onAction(screen);
      }

      return active;
   }

   protected String getName() {
      return this.name;
   }

   public Component getDisplayName() {
      MutableComponent displayName = Component.translatable(this.getName(), this.nameFormatArgs);
      if (!this.isActive()) {
         displayName.withStyle(ChatFormatting.DARK_GRAY);
      } else {
         displayName.withStyle(this.style);
      }

      return displayName;
   }

   public boolean isActive() {
      return this.active;
   }

   public RightClickOption setActive(boolean isActive) {
      this.active = isActive;
      return this;
   }

   public RightClickOption setNameFormatArgs(Object... nameFormatArgs) {
      this.nameFormatArgs = nameFormatArgs;
      return this;
   }
}

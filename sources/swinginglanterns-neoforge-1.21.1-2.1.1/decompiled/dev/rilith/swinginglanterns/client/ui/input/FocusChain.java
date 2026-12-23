package dev.rilith.swinginglanterns.client.ui.input;

import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.widget.Widget;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class FocusChain {
   private final ArrayList<Widget> order = new ArrayList<>();
   private final ArrayList<Widget> outerOrder = new ArrayList<>();
   private Widget focused;
   private Widget outerFocused;
   private boolean trapped;
   private boolean ringVisible;
   private FocusChain.Listener listener;

   public void setListener(FocusChain.Listener listener) {
      this.listener = listener;
   }

   public void clear() {
      this.order.clear();
   }

   public void add(Widget widget) {
      if (widget != null) {
         this.order.add(widget);
      }
   }

   public List<Widget> order() {
      return Collections.unmodifiableList(this.order);
   }

   public int size() {
      return this.order.size();
   }

   public Widget focused() {
      return this.focused;
   }

   public boolean isFocused(Widget widget) {
      return widget != null && widget == this.focused;
   }

   public boolean ringVisible() {
      return this.ringVisible && this.focused != null;
   }

   public boolean textInputFocused() {
      return this.focused != null && this.focused.wantsTextInput();
   }

   public boolean focus(Widget widget, boolean byKeyboard) {
      this.ringVisible = byKeyboard;
      if (widget == this.focused) {
         return false;
      }

      Widget previous = this.focused;
      if (previous != null) {
         previous.setFocused(false);
      }

      this.focused = widget;
      if (widget != null) {
         widget.setFocused(true);
      }

      if (this.listener != null) {
         this.listener.focusChanged(previous, widget, byKeyboard);
      }

      return true;
   }

   public void blur() {
      this.focus(null, false);
   }

   public void pointerUsed() {
      this.ringVisible = false;
   }

   public boolean next() {
      return this.move(1);
   }

   public boolean previous() {
      return this.move(-1);
   }

   public boolean handleKey(int key, int mods) {
      if (key == 258 && !UiKeys.ctrl(mods)) {
         return UiKeys.shift(mods) ? this.previous() : this.next();
      } else {
         return false;
      }
   }

   public void validate() {
      if (this.focused != null && (!this.order.contains(this.focused) || !this.focused.isFocusable())) {
         this.blur();
      }
   }

   public void trap() {
      if (this.trapped) {
         throw new IllegalStateException("focus is already trapped");
      }

      this.trapped = true;
      this.outerOrder.clear();
      this.outerOrder.addAll(this.order);
      this.order.clear();
      this.outerFocused = this.focused;
      boolean ring = this.ringVisible;
      this.focus(null, false);
      this.ringVisible = ring;
   }

   public void release() {
      if (this.trapped) {
         this.trapped = false;
         this.order.clear();
         this.order.addAll(this.outerOrder);
         this.outerOrder.clear();
         Widget restore = this.outerFocused;
         this.outerFocused = null;
         boolean ring = this.ringVisible;
         this.focus(restore != null && restore.isFocusable() ? restore : null, ring);
      }
   }

   public boolean isTrapped() {
      return this.trapped;
   }

   private boolean move(int direction) {
      int size = this.order.size();
      if (size == 0) {
         return false;
      }

      int start = this.focused == null ? -1 : this.order.indexOf(this.focused);
      if (start < 0) {
         start = direction > 0 ? -1 : size;
      }

      for (int step = 1; step <= size; step++) {
         int index = Math.floorMod(start + direction * step, size);
         Widget candidate = this.order.get(index);
         if (candidate.isFocusable()) {
            this.focus(candidate, true);
            return true;
         }
      }

      return false;
   }

   @FunctionalInterface
   public interface Listener {
      void focusChanged(Widget var1, Widget var2, boolean var3);
   }
}

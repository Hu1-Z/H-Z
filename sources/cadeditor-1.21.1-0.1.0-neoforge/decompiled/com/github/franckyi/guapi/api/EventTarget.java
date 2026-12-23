package com.github.franckyi.guapi.api;

import com.github.franckyi.guapi.api.event.KeyEvent;
import com.github.franckyi.guapi.api.event.MouseButtonEvent;
import com.github.franckyi.guapi.api.event.MouseDragEvent;
import com.github.franckyi.guapi.api.event.MouseEvent;
import com.github.franckyi.guapi.api.event.MouseScrollEvent;
import com.github.franckyi.guapi.api.event.TypeEvent;

public interface EventTarget {
   default void doTick() {
   }

   default void mouseClicked(MouseButtonEvent event) {
   }

   default void mouseReleased(MouseButtonEvent event) {
   }

   default void mouseDragged(MouseDragEvent event) {
   }

   default void mouseScrolled(MouseScrollEvent event) {
   }

   default void keyPressed(KeyEvent event) {
   }

   default void keyReleased(KeyEvent event) {
   }

   default void charTyped(TypeEvent event) {
   }

   default void mouseMoved(MouseEvent event) {
   }

   default void action(MouseButtonEvent event) {
   }
}

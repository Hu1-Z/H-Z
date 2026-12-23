package com.sk89q.worldedit.extension.platform;

import com.sk89q.worldedit.internal.cui.CUIEvent;
import com.sk89q.worldedit.session.SessionOwner;
import com.sk89q.worldedit.util.Identifiable;
import com.sk89q.worldedit.util.auth.Subject;
import com.sk89q.worldedit.util.formatting.text.Component;
import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import java.io.File;
import java.util.Locale;

public interface Actor extends Identifiable, SessionOwner, Subject {
   String getName();

   default String getDisplayName() {
      return this.getName();
   }

   @Deprecated
   void printRaw(String msg);

   @Deprecated
   void printDebug(String msg);

   @Deprecated
   void print(String msg);

   @Deprecated
   void printError(String msg);

   default void printError(Component component) {
      this.print(component.color(TextColor.RED));
   }

   default void printInfo(Component component) {
      this.print(component.color(TextColor.LIGHT_PURPLE));
   }

   default void printDebug(Component component) {
      this.print(component.color(TextColor.GRAY));
   }

   void print(Component component);

   boolean canDestroyBedrock();

   boolean isPlayer();

   File openFileOpenDialog(String[] extensions);

   File openFileSaveDialog(String[] extensions);

   void dispatchCUIEvent(CUIEvent event);

   Locale getLocale();

   default void sendAnnouncements() {
   }
}

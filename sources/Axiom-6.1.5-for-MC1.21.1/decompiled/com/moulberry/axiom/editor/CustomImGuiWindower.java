package com.moulberry.axiom.editor;

import java.util.List;
import net.minecraft.class_241;

public interface CustomImGuiWindower {
   void init(long var1);

   void newFrame();

   float getContentScale();

   MouseHandledBy getMouseHandledBy();

   void setReleaseAllKeys(boolean var1);

   boolean isGrabbed();

   void ungrab();

   void setGrabbed(boolean var1, int var2, double var3, double var5);

   double getGrabbedMouseDeltaX();

   double getGrabbedMouseDeltaY();

   List<class_241> getCapturedInterframeMousePositions();
}

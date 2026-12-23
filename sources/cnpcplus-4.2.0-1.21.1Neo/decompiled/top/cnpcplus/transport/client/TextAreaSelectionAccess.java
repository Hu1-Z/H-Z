package top.cnpcplus.transport.client;

import noppes.npcs.shared.client.gui.components.TextContainer;

public interface TextAreaSelectionAccess {
   TextContainer cnpcplus$container();

   int cnpcplus$scroll();

   void cnpcplus$scroll(int var1);

   void cnpcplus$clearSelection();

   int cnpcplus$selectionStart();

   int cnpcplus$cursor();

   void cnpcplus$highlightError(int var1, int var2);

   int cnpcplus$selectionPos(double var1, double var3);

   void cnpcplus$select(int var1, int var2, int var3);
}

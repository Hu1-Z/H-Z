package com.moulberry.axiom.annotations.data;

import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import net.minecraft.class_2338;

public interface OutlineAnnotationData extends AnnotationData {
   int getColour();

   void iteratePositions(TriIntConsumer var1);

   class_2338 start();
}

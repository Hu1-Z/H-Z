package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.marker.MarkerData;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.class_637;
import net.minecraft.class_8113;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_637.class)
public class MixinClientSuggestionProvider {
   @ModifyReturnValue(method = "method_9269", at = @At("RETURN"))
   public Collection<String> getSelectedEntities(Collection<String> returnValue) {
      class_8113 activeDisplayEntity = DisplayEntityManipulator.getActiveDisplayEntity();
      if (activeDisplayEntity != null) {
         Collection<String> newCollection = new ArrayList<>(returnValue);
         newCollection.add(activeDisplayEntity.method_5845());
         return newCollection;
      } else {
         MarkerData activeMarker = MarkerEntityManipulator.getActiveMarkerData();
         if (activeMarker != null) {
            Collection<String> newCollection = new ArrayList<>(returnValue);
            newCollection.add(activeMarker.uuid().toString());
            return newCollection;
         } else {
            return returnValue;
         }
      }
   }
}

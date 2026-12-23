package com.moulberry.axiom.datagen;

import net.minecraft.class_6862;

@FunctionalInterface
public interface AxiomTagCreator<T> {
   AxiomTagAppender<T> create(class_6862<T> var1);
}

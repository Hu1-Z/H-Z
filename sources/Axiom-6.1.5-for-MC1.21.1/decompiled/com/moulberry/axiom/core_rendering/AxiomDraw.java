package com.moulberry.axiom.core_rendering;

import net.minecraft.class_2338;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public record AxiomDraw(AxiomDrawBuffer drawBuffer, @Nullable Matrix4f modelViewMatrix, @Nullable Vector3f modelOffset, @Nullable class_2338 chunkOffset) {
}

package net.conczin.immersive_furniture.data;

import net.minecraft.core.Direction.Axis;
import org.joml.Vector3f;

public record ElementRotation(Vector3f origin, Axis axis, float angle, boolean rescale) {
}

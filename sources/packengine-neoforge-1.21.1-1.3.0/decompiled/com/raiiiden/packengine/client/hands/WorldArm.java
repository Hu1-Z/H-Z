package com.raiiiden.packengine.client.hands;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;

public record WorldArm(Vec3 at, Matrix3f basis, float length, boolean left) {
}

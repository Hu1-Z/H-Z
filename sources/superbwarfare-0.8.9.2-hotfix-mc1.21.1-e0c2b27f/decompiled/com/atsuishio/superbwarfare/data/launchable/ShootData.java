package com.atsuishio.superbwarfare.data.launchable;

import java.util.UUID;
import org.jetbrains.annotations.Nullable;

public record ShootData(@Nullable UUID shooter, double damage, double explosionDamage, double explosionRadius, double spread) {
}

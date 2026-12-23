package hz.performance.particle;

public final class CollisionGate {
    private CollisionGate() {}
    public static boolean skipRaycast(boolean enabled, boolean collisionAnimating) {
        return enabled && collisionAnimating;
    }
}

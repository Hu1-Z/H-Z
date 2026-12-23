package tailorworks.betterbloodoverlay_1_20_1;

public enum WoundType {
   BLUNT(DamageCategory.BRUISE, WoundShape.SLASH),
   SLASH(DamageCategory.BLOOD, WoundShape.SLASH),
   BITE(DamageCategory.BLOOD, WoundShape.PUNCTURE),
   BULLET(DamageCategory.BLOOD, WoundShape.PUNCTURE),
   PROJECTILE(DamageCategory.BLOOD, WoundShape.PUNCTURE),
   BURN(DamageCategory.BURN, WoundShape.SLASH),
   GENERIC(DamageCategory.BLOOD, WoundShape.SLASH);

   private final DamageCategory category;
   private final WoundShape defaultShape;

   WoundType(DamageCategory category, WoundShape defaultShape) {
      this.category = category;
      this.defaultShape = defaultShape;
   }

   public DamageCategory category() {
      return this.category;
   }

   public WoundShape defaultShape() {
      return this.defaultShape;
   }
}

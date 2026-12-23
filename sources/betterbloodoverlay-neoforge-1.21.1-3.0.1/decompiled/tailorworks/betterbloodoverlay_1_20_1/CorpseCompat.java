package tailorworks.betterbloodoverlay_1_20_1;

import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.world.entity.Entity;

final class CorpseCompat {
   static final String ENTITY_CLASS = "de.maxhenkel.corpse.entities.CorpseEntity";
   static final String DUMMY_CLASS = "de.maxhenkel.corpse.entities.DummyPlayer";
   private static volatile Method ownerGetter;

   private CorpseCompat() {
   }

   static boolean isCorpseEntity(Entity e) {
      return e != null && e.getClass().getName().equals("de.maxhenkel.corpse.entities.CorpseEntity");
   }

   static boolean isDummyPlayer(Entity e) {
      return e != null && e.getClass().getName().equals("de.maxhenkel.corpse.entities.DummyPlayer");
   }

   static UUID ownerOf(Entity corpse) {
      try {
         if (ownerGetter == null) {
            ownerGetter = corpse.getClass().getMethod("getPlayerUUID");
         }

         return ownerGetter.invoke(corpse) instanceof UUID u ? u : null;
      } catch (ReflectiveOperationException e) {
         return null;
      }
   }
}

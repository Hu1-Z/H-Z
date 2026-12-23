package bin.cnpcplus.melee;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import noppes.npcs.entity.data.DataMelee;

public final class MeleeBuffUtil {
   private MeleeBuffUtil() {
   }

   public static String nameOfNumeric(int id) {
      if (id == 666) {
         return "cnpcplus:fire";
      }

      if (id == 0) {
         return null;
      }

      MobEffect effect = (MobEffect)BuiltInRegistries.MOB_EFFECT.byId(id);
      if (effect == null) {
         return null;
      }

      ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(effect);
      return key == null ? null : key.toString();
   }

   public static Holder<MobEffect> holderOf(String name) {
      if (name != null && !name.isEmpty() && !"cnpcplus:fire".equals(name)) {
         ResourceLocation rl = ResourceLocation.tryParse(name);
         if (rl == null) {
            return null;
         }

         Optional<Reference<MobEffect>> holder = BuiltInRegistries.MOB_EFFECT.getHolder(rl);
         return holder.isPresent() ? (Holder)holder.get() : null;
      } else {
         return null;
      }
   }

   public static String descriptionIdOf(String name) {
      if ("cnpcplus:fire".equals(name)) {
         return "cnpcplus.melee.fire";
      }

      Holder<MobEffect> holder = holderOf(name);
      return holder == null ? name : ((MobEffect)holder.value()).getDescriptionId();
   }

   public static List<String> allEffectIds() {
      List<String> ids = new ArrayList<>();
      ids.add("cnpcplus:fire");

      for (ResourceLocation rl : BuiltInRegistries.MOB_EFFECT.keySet()) {
         ids.add(rl.toString());
      }

      return ids;
   }

   public static BuffTable tableFor(DataMelee melee) {
      final MeleeBuffsAccess access = (MeleeBuffsAccess)melee;
      return new BuffTable() {
         @Override
         public Map<String, int[]> get() {
            Map<String, int[]> result = new LinkedHashMap<>();

            for (MeleeBuff buff : access.cnpcplus$getMeleeBuffs()) {
               if (buff != null) {
                  result.put(buff.effectId, new int[]{buff.amp, buff.seconds});
               }
            }

            return result;
         }

         @Override
         public void put(String id, int amplifier, int seconds) {
            List<MeleeBuff> buffs = access.cnpcplus$getMeleeBuffs();

            for (int i = 0; i < buffs.size(); i++) {
               if (id.equals(buffs.get(i).effectId)) {
                  buffs.set(i, new MeleeBuff(id, amplifier, seconds));
                  return;
               }
            }

            if (buffs.size() < 32) {
               buffs.add(new MeleeBuff(id, amplifier, seconds));
            }
         }

         @Override
         public void remove(String id) {
            access.cnpcplus$getMeleeBuffs().removeIf(b -> id.equals(b.effectId));
         }

         @Override
         public void clear() {
            access.cnpcplus$getMeleeBuffs().clear();
         }
      };
   }
}

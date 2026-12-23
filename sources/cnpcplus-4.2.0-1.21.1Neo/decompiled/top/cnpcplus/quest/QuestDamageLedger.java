package top.cnpcplus.quest;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post;
import noppes.npcs.entity.EntityNPCInterface;

public final class QuestDamageLedger {
   private static final Map<LivingEntity, QuestDamageLedger.Damage> DAMAGE = new WeakHashMap<>();

   private QuestDamageLedger() {
   }

   @SubscribeEvent
   public static void record(Post event) {
      LivingEntity victim = event.getEntity();
      if (!victim.level().isClientSide && !(event.getNewDamage() <= 0.0F)) {
         QuestDamageLedger.Damage damage = DAMAGE.computeIfAbsent(victim, ignored -> new QuestDamageLedger.Damage());
         double amount = event.getNewDamage();
         DamageSource source = event.getSource();
         Player player = responsiblePlayer(source.getEntity());
         if (player == null) {
            player = responsiblePlayer(source.getDirectEntity());
         }

         if (player != null) {
            damage.players.merge(player.getUUID(), amount, Double::sum);
         }
      }
   }

   public static Player evaluate(LivingEntity victim) {
      QuestDamageLedger.Damage damage = DAMAGE.remove(victim);
      UUID credited = damage == null ? null : selectContributor(damage.players);
      return credited != null && victim.level().getServer() != null ? victim.level().getServer().getPlayerList().getPlayer(credited) : null;
   }

   static UUID selectContributor(Map<UUID, Double> contributions) {
      UUID credited = null;
      double largest = 0.0;

      for (Entry<UUID, Double> entry : contributions.entrySet()) {
         if (entry.getValue() > largest) {
            largest = entry.getValue();
            credited = entry.getKey();
         }
      }

      return credited;
   }

   private static Player responsiblePlayer(Entity source) {
      if (source instanceof Player player) {
         return player;
      } else if (source instanceof Projectile projectile && projectile.getOwner() instanceof Player player) {
         return player;
      } else if (source instanceof EntityNPCInterface npc && npc.getOwner() instanceof Player player) {
         return player;
      } else {
         return source instanceof TamableAnimal animal && animal.getOwner() instanceof Player player ? player : null;
      }
   }

   private static final class Damage {
      final Map<UUID, Double> players = new HashMap<>();
   }
}

package bincnpc.gun;

import bincnpc.gun.common.adapter.AdapterRegistry;
import bincnpc.gun.common.combat.CombatContext;
import bincnpc.gun.common.combat.CombatDecisions;
import bincnpc.gun.common.combat.CombatMovement;
import bincnpc.gun.common.combat.CombatService;
import bincnpc.gun.common.combat.LongRangeTargets;
import bincnpc.gun.common.network.GunNetwork;
import bincnpc.gun.common.npc.NpcData;
import bincnpc.gun.common.persistence.GunPersistence;
import bincnpc.gun.compat.epicfight.EpicFightCompat;
import bincnpc.gun.throwing.CollisionSnapshot;
import bincnpc.gun.throwing.ThrowFlights;
import bincnpc.gun.throwing.ThrowPlanner;
import com.mojang.logging.LogUtils;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent.Pre;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.CustomEntities;
import noppes.npcs.entity.EntityNPCInterface;
import org.slf4j.Logger;

@Mod("cnpcgun")
public final class CNPCGun {
   public static final String MOD_ID = "cnpcgun";
   public static final String VERSION = "1.3.0";
   public static final String API_VERSION = "1";
   public static final Logger LOGGER = LogUtils.getLogger();

   public CNPCGun(IEventBus modBus) {
      modBus.addListener(event -> event.enqueueWork(EpicFightCompat::register));
      modBus.addListener(GunNetwork::register);
      modBus.addListener(this::npcAttributes);
      GunPersistence.init();
      NeoForge.EVENT_BUS.addListener(this::serverStarted);
      NeoForge.EVENT_BUS.addListener(this::tick);
      NeoForge.EVENT_BUS.addListener(this::hurt);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::death);
      NeoForge.EVENT_BUS.addListener(this::serverStopping);
      NeoForge.EVENT_BUS.addListener(this::logout);
      NeoForge.EVENT_BUS.addListener(this::tracking);
      NeoForge.EVENT_BUS.addListener(this::serverTick);
      NeoForge.EVENT_BUS.addListener(this::serverTickStart);
   }

   private void npcAttributes(EntityAttributeModificationEvent event) {
      for (EntityType<? extends EntityNPCInterface> type : List.of(
         CustomEntities.entityCustomNpc,
         CustomEntities.entityNPC64x32,
         CustomEntities.entityNpcAlex,
         CustomEntities.entityNpcClassicPlayer,
         CustomEntities.entityNpcPony,
         CustomEntities.entityNpcCrystal,
         CustomEntities.entityNpcSlime,
         CustomEntities.entityNpcDragon,
         CustomEntities.entityNPCGolem
      )) {
         for (Holder<Attribute> attribute : List.of(Attributes.SWEEPING_DAMAGE_RATIO, Attributes.ATTACK_KNOCKBACK)) {
            if (!event.has(type, attribute)) {
               event.add(type, attribute);
            }
         }
      }
   }

   private void logout(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         GunNetwork.forget(player);
      }
   }

   private void tracking(StartTracking event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof EntityNPCInterface npc && CombatService.validNpc(npc)) {
         CombatContext ctx = new CombatContext(npc);
         PacketDistributor.sendToPlayer(
            player,
            new GunNetwork.Animation(npc.getId(), npc.getUUID(), ctx.runtime.domain, GunNetwork.statePose(ctx), "", 25, ctx.runtime.aiming),
            new CustomPacketPayload[0]
         );
      }
   }

   private void serverStarted(ServerStartedEvent event) {
      AdapterRegistry.initialize();
      GunNetwork.startWorker();
      CombatDecisions.start();
      LongRangeTargets.clear();
      ThrowPlanner.start();
      LOGGER.info("CNPC Gun {} initialized; adapters: {}", "1.3.0", AdapterRegistry.ids());
   }

   private void serverStopping(ServerStoppingEvent event) {
      for (ServerLevel level : event.getServer().getAllLevels()) {
         for (Entity entity : level.getAllEntities()) {
            if (entity instanceof EntityNPCInterface npc) {
               CombatService.data(npc).throwing.cancel();
               CombatMovement.release(new CombatContext(npc));
            }
         }
      }

      ThrowFlights.stop(event.getServer());
      ThrowPlanner.stop();
      CombatDecisions.stop();
      LongRangeTargets.clear();
      GunNetwork.stopWorker();
      AdapterRegistry.clear();
   }

   private void tick(Pre event) {
      if (event.getEntity() instanceof EntityNPCInterface npc && !npc.level().isClientSide) {
         CombatService.tick(npc);
         if (AdapterRegistry.ready() && CombatService.serverThread(npc) && CombatService.validNpc(npc)) {
            GunNetwork.summary(new CombatContext(npc));
         }
      }
   }

   private void serverTickStart(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre event) {
      CollisionSnapshot.beginTick();
   }

   private void serverTick(Post event) {
      ThrowFlights.tick(event.getServer());
   }

   private void hurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
      if (event.getEntity() instanceof EntityNPCInterface npc && !npc.level().isClientSide) {
         CombatService.data(npc).runtime.lastHurt = npc.level().getGameTime();
      }
   }

   private void death(LivingDeathEvent event) {
      if (!event.isCanceled() && !event.getEntity().level().isClientSide) {
         if (event.getEntity() instanceof EntityNPCInterface npc) {
            NpcData data = CombatService.data(npc);
            data.runtime.restoreSupplies = true;
            data.throwing.cancel();
            data.throwItems.died();
         }

         if (event.getSource().getEntity() instanceof EntityNPCInterface owner) {
            CombatService.rewardKill(owner, event.getEntity());
         }
      }
   }
}

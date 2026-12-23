package top.cnpcplus.shader;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import top.cnpcplus.shader.client.ClientShaders;

public final class ShaderController {
   private static final Map<UUID, ShaderController> PLAYERS = new HashMap<>();
   private static final Map<UUID, ShaderController> ENTITIES = new HashMap<>();
   private static final Map<String, ShaderController> BLOCKS = new HashMap<>();
   private static final Map<String, ShaderController> ITEMS = new HashMap<>();
   private final UUID player;
   private final Entity entity;
   private final Level level;
   private final BlockPos position;
   private final ItemStack item;
   public final String target;
   public final Map<UUID, ShaderInstance> instances = new LinkedHashMap<>();
   private final Set<UUID> dirty = new LinkedHashSet<>();
   private ShaderSkill shieldSkill;
   private ShaderSkill arcaneSkill;

   Level level() {
      return this.level;
   }

   public ShaderInstance castShield(Map<?, ?> options) {
      this.stopSkill("shield");
      this.shieldSkill = new ShaderSkill(this, this.skillCaster(), true, options);
      return this.shieldSkill.effects.get(0);
   }

   public ShaderInstance castArcane(Map<?, ?> options) {
      this.stopSkill("arcane");
      this.arcaneSkill = new ShaderSkill(this, this.skillCaster(), false, options);
      return this.arcaneSkill.effects.get(0);
   }

   private ServerPlayer skillCaster() {
      if (this.server() && this.target.equals("post")) {
         return this.level.getServer().getPlayerList().getPlayer(this.player);
      } else {
         throw new IllegalArgumentException("Skills require a server player controller");
      }
   }

   public void stopSkill(String kind) {
      if (kind.equals("shield")) {
         if (this.shieldSkill != null) {
            this.shieldSkill.stop();
         }

         this.shieldSkill = null;
      } else {
         if (!kind.equals("arcane")) {
            throw new IllegalArgumentException("Skill must be shield or arcane");
         }

         if (this.arcaneSkill != null) {
            this.arcaneSkill.stop();
         }

         this.arcaneSkill = null;
      }
   }

   private ShaderController(UUID player, Entity entity, Level level, BlockPos position, ItemStack item, String target) {
      this.player = player;
      this.entity = entity;
      this.level = level;
      this.position = position;
      this.item = item;
      this.target = target;
   }

   public static ShaderController local() {
      if (!ShaderRuntime.client()) {
         throw new IllegalStateException("Local shader controllers require the client thread");
      } else {
         return ClientShaders.CONTROLLER;
      }
   }

   public static ShaderController localController() {
      return new ShaderController(null, null, null, null, null, "post");
   }

   public static ShaderController localController(String target) {
      return new ShaderController(null, null, null, null, null, target);
   }

   public static ShaderController player(ServerPlayer player) {
      ShaderController controller = PLAYERS.get(player.getUUID());
      if (controller == null || controller.level != player.level()) {
         controller = new ShaderController(player.getUUID(), null, player.level(), null, null, "post");
         PLAYERS.put(player.getUUID(), controller);
      }

      return controller;
   }

   public static ShaderController entity(Entity entity) {
      return entity.level().isClientSide
         ? ClientShaders.objectController("entity:" + entity.getUUID())
         : ENTITIES.computeIfAbsent(entity.getUUID(), id -> new ShaderController(null, entity, entity.level(), null, null, "entity:" + id));
   }

   public static ShaderController block(Level level, BlockPos position) {
      String key = "block:" + level.dimension().location() + ":" + position.asLong();
      return level.isClientSide
         ? ClientShaders.objectController(key)
         : BLOCKS.computeIfAbsent(key, id -> new ShaderController(null, null, level, position.immutable(), null, id));
   }

   public static ShaderController item(ItemStack stack, ServerPlayer player) {
      CompoundTag tag = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
      if (!tag.hasUUID("CNPCPlusShaderItem")) {
         tag.putUUID("CNPCPlusShaderItem", UUID.randomUUID());
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      }

      UUID id = tag.getUUID("CNPCPlusShaderItem");
      return ITEMS.computeIfAbsent(player.getUUID() + ":" + id, key -> new ShaderController(player.getUUID(), null, player.level(), null, stack, "item:" + id));
   }

   public ShaderInstance play(String id) {
      return this.play(id, Map.of());
   }

   public ShaderInstance play(String id, Map<?, ?> options) {
      return this.play(id, options, true);
   }

   ShaderInstance playBuiltin(String id, Map<?, ?> options) {
      return this.play(id, options, false);
   }

   private ShaderInstance play(String id, Map<?, ?> options, boolean pack) {
      ShaderDefinition definition = this.server()
         ? (pack && this.player != null ? ShaderManager.forPlayer(this.player, id) : ShaderManager.SERVER.get(id))
         : ShaderRuntime.manager().get(id);
      if (this.server() && !definition.remote) {
         throw new IllegalArgumentException("Shader is not remotely callable: " + id);
      }

      if ((this.target.equals("post") || definition.type.equals("RENDER")) && (!this.target.equals("post") || definition.type.equals("POST"))) {
         boolean replace = !options.containsKey("replace") || Boolean.TRUE.equals(options.get("replace"));
         if (!replace && !definition.multiple) {
            throw new IllegalArgumentException("Multiple instances not supported: " + id);
         }

         if (this.instances.values().stream().filter(ShaderInstance::isActive).filter(i -> !replace || !i.getId().equals(id)).count() >= 32L) {
            throw new IllegalArgumentException("At most 32 active shader instances");
         }

         if (replace) {
            for (ShaderInstance instance : this.getInstances(id)) {
               instance.fadeOut = 0;
               instance.stop();
            }
         }

         ShaderInstance instance = new ShaderInstance(UUID.randomUUID(), definition, this.target);
         if (options.containsKey("duration")) {
            instance.setDuration(((Number)options.get("duration")).intValue());
         }

         if (options.containsKey("fadeIn")) {
            instance.setFadeIn(((Number)options.get("fadeIn")).intValue());
         }

         if (options.containsKey("fadeOut")) {
            instance.setFadeOut(((Number)options.get("fadeOut")).intValue());
         }

         if (options.containsKey("priority")) {
            instance.setPriority(((Number)options.get("priority")).intValue());
         }

         if (options.containsKey("timeScale")) {
            instance.setSpeed(((Number)options.get("timeScale")).floatValue());
         }

         instance.loop = Boolean.TRUE.equals(options.get("loop"));
         if (instance.loop && !definition.loop) {
            throw new IllegalArgumentException("Loop not supported: " + id);
         } else {
            instance.state = Boolean.FALSE.equals(options.get("startImmediately")) ? "PAUSED" : "LOADING";
            if (options.get("uniforms") instanceof Map<?, ?> uniforms && !instance.setUniforms(uniforms)) {
               throw new IllegalArgumentException(instance.error);
            } else {
               instance.controller = this;
               this.instances.put(instance.token, instance);
               this.changed(instance);
               return instance;
            }
         }
      } else {
         throw new IllegalArgumentException("Shader target/type mismatch: " + id);
      }
   }

   private boolean server() {
      return this.level != null && !this.level.isClientSide;
   }

   public void changed(ShaderInstance instance) {
      if (this.server()) {
         this.dirty.add(instance.token);
      }
   }

   private void send(ShaderInstance instance) {
      CompoundTag tag = instance.save();
      tag.putString("Dimension", this.level.dimension().location().toString());
      if (this.player != null) {
         ServerPlayer recipient = this.level.getServer().getPlayerList().getPlayer(this.player);
         if (recipient != null) {
            ShaderPacket.send(recipient, tag);
         }
      } else {
         for (ServerPlayer recipient : this.level.getServer().getPlayerList().getPlayers()) {
            if (recipient.level() == this.level) {
               ShaderPacket.send(recipient, tag);
            }
         }
      }
   }

   public boolean stop(String id) {
      boolean result = false;

      for (ShaderInstance instance : this.getInstances(id)) {
         result |= instance.stop();
      }

      return result;
   }

   public boolean stop(ShaderInstance instance) {
      return this.instances.containsKey(instance.token) && instance.stop();
   }

   public void stopAll() {
      for (ShaderInstance instance : this.instances.values()) {
         instance.stop();
      }
   }

   public void clear() {
      for (ShaderInstance instance : this.instances.values()) {
         instance.fadeOut = 0;
         instance.stop();
      }
   }

   public boolean pause(String id) {
      boolean result = false;

      for (ShaderInstance instance : this.getInstances(id)) {
         result |= instance.pause();
      }

      return result;
   }

   public boolean resume(String id) {
      boolean result = false;

      for (ShaderInstance instance : this.getInstances(id)) {
         result |= instance.resume();
      }

      return result;
   }

   public boolean isActive(String id) {
      return Arrays.stream(this.getInstances(id)).anyMatch(ShaderInstance::isActive);
   }

   public ShaderInstance getInstance(String id) {
      ShaderInstance result = null;

      for (ShaderInstance instance : this.getInstances(id)) {
         result = instance;
      }

      return result;
   }

   public ShaderInstance[] getInstances(String id) {
      return this.instances.values().stream().filter(i -> i.getId().equals(id) && i.isActive()).toArray(ShaderInstance[]::new);
   }

   public ShaderInstance[] getAllInstances() {
      return this.instances.values().stream().filter(ShaderInstance::isActive).toArray(ShaderInstance[]::new);
   }

   public String[] getAvailableShaders() {
      return this.server() && this.player != null ? ShaderManager.available(this.player) : ShaderRuntime.manager().getAll();
   }

   public void tick() {
      if (this.arcaneSkill != null) {
         boolean paused = this.arcaneSkill.effects.get(0).isPaused();

         for (ShaderInstance effect : this.arcaneSkill.effects) {
            if (paused) {
               effect.pause();
            } else if (effect.isPaused()) {
               effect.resume();
            }
         }
      }

      for (ShaderInstance instance : this.instances.values()) {
         boolean active = instance.isActive();
         instance.tick();
         if (active && !instance.isActive()) {
            this.dirty.add(instance.token);
         }
      }

      if (this.shieldSkill != null) {
         if (this.shieldSkill.running()) {
            if (!this.shieldSkill.effects.get(0).isPaused()) {
               this.shieldSkill.tick();
            }
         } else {
            this.stopSkill("shield");
         }
      }

      if (this.arcaneSkill != null) {
         if (this.arcaneSkill.running()) {
            if (!this.arcaneSkill.effects.get(0).isPaused()) {
               this.arcaneSkill.tick();
            }
         } else {
            this.stopSkill("arcane");
         }
      }

      if (this.server()) {
         for (UUID token : this.dirty) {
            ShaderInstance instance = this.instances.get(token);
            if (instance != null) {
               this.send(instance);
            }
         }
      }

      this.dirty.clear();
      this.instances.values().removeIf(i -> !i.isActive());
   }

   @SubscribeEvent
   public static void shieldDamage(LivingIncomingDamageEvent event) {
      if (!event.getEntity().level().isClientSide) {
         ShaderController controller = PLAYERS.get(event.getEntity().getUUID());
         ShaderSkill skill = controller == null ? null : controller.shieldSkill;
         if (skill != null && skill.running() && !skill.effects.get(0).isPaused()) {
            Vec3 position = event.getSource().getSourcePosition();
            if (position != null) {
               skill.impact(position);
               event.setAmount(event.getAmount() * (1.0F - skill.reduction));
            }
         }
      }
   }

   @SubscribeEvent
   public static void projectileImpact(ProjectileImpactEvent event) {
      Projectile projectile = event.getProjectile();
      if (!projectile.level().isClientSide) {
         for (ShaderController controller : PLAYERS.values()) {
            ShaderSkill skill = controller.shieldSkill;
            if (skill != null
               && skill.blockProjectiles
               && skill.running()
               && !skill.effects.get(0).isPaused()
               && skill.caster.level() == projectile.level()
               && skill.intercept(projectile, projectile.position(), event.getRayTraceResult().getLocation())) {
               event.setCanceled(true);
               return;
            }
         }
      }
   }

   public static void clearPlayer(UUID player) {
      ShaderController post = PLAYERS.remove(player);
      if (post != null) {
         post.clear();
         post.tick();
      }

      ITEMS.values().removeIf(c -> {
         if (!player.equals(c.player)) {
            return false;
         }

         c.clear();
         c.tick();
         return true;
      });
   }

   @SubscribeEvent
   public static void serverTick(Post event) {
      PLAYERS.values().forEach(ShaderController::tick);
      ENTITIES.values().removeIf(c -> {
         if (!c.entity.isRemoved() && c.entity.level() == c.level) {
            c.tick();
            return c.instances.isEmpty();
         } else {
            c.clear();
            c.tick();
            return true;
         }
      });
      BLOCKS.values().removeIf(c -> {
         if (c.level.hasChunkAt(c.position) && c.level.getBlockEntity(c.position) == null) {
            c.clear();
         }

         c.tick();
         return c.instances.isEmpty();
      });
      ITEMS.values().removeIf(c -> {
         if (c.item.isEmpty()) {
            c.clear();
         }

         c.tick();
         return c.instances.isEmpty();
      });
   }

   @SubscribeEvent
   public static void logout(PlayerLoggedOutEvent event) {
      ShaderManager.clearPack(event.getEntity().getUUID());
      clearPlayer(event.getEntity().getUUID());
   }

   @SubscribeEvent
   public static void login(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         for (ShaderController controller : ENTITIES.values()) {
            if (controller.level == player.level()) {
               for (ShaderInstance instance : controller.instances.values()) {
                  CompoundTag tag = instance.save();
                  tag.putString("Dimension", player.level().dimension().location().toString());
                  ShaderPacket.send(player, tag);
               }
            }
         }

         for (ShaderController controller : BLOCKS.values()) {
            if (controller.level == player.level()) {
               for (ShaderInstance instance : controller.instances.values()) {
                  CompoundTag tag = instance.save();
                  tag.putString("Dimension", player.level().dimension().location().toString());
                  ShaderPacket.send(player, tag);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void dimension(PlayerChangedDimensionEvent event) {
      clearPlayer(event.getEntity().getUUID());
      login(new PlayerLoggedInEvent(event.getEntity()));
   }

   @SubscribeEvent
   public static void respawn(PlayerRespawnEvent event) {
      clearPlayer(event.getEntity().getUUID());
      login(new PlayerLoggedInEvent(event.getEntity()));
   }

   @SubscribeEvent
   public static void stopServer(ServerStoppedEvent event) {
      PLAYERS.clear();
      ENTITIES.clear();
      BLOCKS.clear();
      ITEMS.clear();
      ShaderManager.clearPacks();
   }

   @SubscribeEvent
   public static void reload(AddReloadListenerEvent event) {
      event.addListener((ResourceManagerReloadListener)resources -> {
         PLAYERS.values().forEach(ShaderController::clear);
         ENTITIES.values().forEach(ShaderController::clear);
         BLOCKS.values().forEach(ShaderController::clear);
         ITEMS.values().forEach(ShaderController::clear);
         ShaderManager.SERVER.reloadDefinitions(resources);
      });
   }
}

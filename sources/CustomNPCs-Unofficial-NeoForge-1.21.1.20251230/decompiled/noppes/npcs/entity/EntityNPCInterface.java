package noppes.npcs.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction;
import net.neoforged.neoforge.common.util.FakePlayer;
import noppes.npcs.CustomItems;
import noppes.npcs.CustomNpcs;
import noppes.npcs.EventHooks;
import noppes.npcs.IChatMessages;
import noppes.npcs.NBTTags;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.NpcDamageSource;
import noppes.npcs.VersionCompatibility;
import noppes.npcs.ai.CombatHandler;
import noppes.npcs.ai.EntityAIAnimation;
import noppes.npcs.ai.EntityAIAttackTarget;
import noppes.npcs.ai.EntityAIAvoidTarget;
import noppes.npcs.ai.EntityAIBustDoor;
import noppes.npcs.ai.EntityAIFindShade;
import noppes.npcs.ai.EntityAIFollow;
import noppes.npcs.ai.EntityAIJob;
import noppes.npcs.ai.EntityAILook;
import noppes.npcs.ai.EntityAIMoveIndoors;
import noppes.npcs.ai.EntityAIMovingPath;
import noppes.npcs.ai.EntityAIPanic;
import noppes.npcs.ai.EntityAIPounceTarget;
import noppes.npcs.ai.EntityAIRangedAttack;
import noppes.npcs.ai.EntityAIReturn;
import noppes.npcs.ai.EntityAIRole;
import noppes.npcs.ai.EntityAISprintToTarget;
import noppes.npcs.ai.EntityAITransform;
import noppes.npcs.ai.EntityAIWander;
import noppes.npcs.ai.EntityAIWatchClosest;
import noppes.npcs.ai.EntityAIWaterNav;
import noppes.npcs.ai.EntityAIWorldLines;
import noppes.npcs.ai.FlyingMoveHelper;
import noppes.npcs.ai.NpcGroundPathNavigator;
import noppes.npcs.ai.selector.NPCAttackSelector;
import noppes.npcs.ai.target.EntityAIClearTarget;
import noppes.npcs.ai.target.EntityAIOwnerHurtByTarget;
import noppes.npcs.ai.target.EntityAIOwnerHurtTarget;
import noppes.npcs.ai.target.NpcNearestAttackableTargetGoal;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.constants.PotionEffectType;
import noppes.npcs.api.entity.ICustomNpc;
import noppes.npcs.api.entity.IProjectile;
import noppes.npcs.api.event.NpcEvent;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.wrapper.ItemStackWrapper;
import noppes.npcs.api.wrapper.NPCWrapper;
import noppes.npcs.client.EntityUtil;
import noppes.npcs.client.ISynchedEntityData;
import noppes.npcs.controllers.FactionController;
import noppes.npcs.controllers.LinkedNpcController;
import noppes.npcs.controllers.VisibilityController;
import noppes.npcs.controllers.data.DataTransform;
import noppes.npcs.controllers.data.Dialog;
import noppes.npcs.controllers.data.DialogOption;
import noppes.npcs.controllers.data.Faction;
import noppes.npcs.controllers.data.Line;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.QuestData;
import noppes.npcs.entity.data.DataAI;
import noppes.npcs.entity.data.DataAbilities;
import noppes.npcs.entity.data.DataAdvanced;
import noppes.npcs.entity.data.DataDisplay;
import noppes.npcs.entity.data.DataInventory;
import noppes.npcs.entity.data.DataScript;
import noppes.npcs.entity.data.DataStats;
import noppes.npcs.entity.data.DataTimers;
import noppes.npcs.items.ItemDataComponents;
import noppes.npcs.items.ItemSoulstoneFilled;
import noppes.npcs.mixin.EntityIMixin;
import noppes.npcs.mixin.GoalSelectorMixin;
import noppes.npcs.mixinintf.IMixinClientboundAddEntityPacket;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.client.PacketChatBubble;
import noppes.npcs.packets.client.PacketNpcUpdate;
import noppes.npcs.packets.client.PacketNpcVisibleFalse;
import noppes.npcs.packets.client.PacketNpcVisibleTrue;
import noppes.npcs.packets.client.PacketPlaySound;
import noppes.npcs.packets.client.PacketQuestCompletion;
import noppes.npcs.packets.client.PacketUpdatePhysics;
import noppes.npcs.roles.JobBard;
import noppes.npcs.roles.JobFollower;
import noppes.npcs.roles.JobInterface;
import noppes.npcs.roles.RoleCompanion;
import noppes.npcs.roles.RoleFollower;
import noppes.npcs.roles.RoleInterface;
import noppes.npcs.util.GameProfileAlt;

public abstract class EntityNPCInterface extends PathfinderMob implements RangedAttackMob {
   public static final EntityDataAccessor<Boolean> Attacking = SynchedEntityData.defineId(EntityNPCInterface.class, EntityDataSerializers.BOOLEAN);
   protected static final EntityDataAccessor<Integer> Animation = SynchedEntityData.defineId(EntityNPCInterface.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<String> RoleData = SynchedEntityData.defineId(EntityNPCInterface.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<String> JobData = SynchedEntityData.defineId(EntityNPCInterface.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> FactionData = SynchedEntityData.defineId(EntityNPCInterface.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> Walking = SynchedEntityData.defineId(EntityNPCInterface.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> Interacting = SynchedEntityData.defineId(EntityNPCInterface.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IsDead = SynchedEntityData.defineId(EntityNPCInterface.class, EntityDataSerializers.BOOLEAN);
   public static final GameProfileAlt CommandProfile = new GameProfileAlt();
   public static final GameProfileAlt ChatEventProfile = new GameProfileAlt();
   public static final GameProfileAlt GenericProfile = new GameProfileAlt();
   public static FakePlayer ChatEventPlayer;
   public static FakePlayer CommandPlayer;
   public static FakePlayer GenericPlayer;
   public ICustomNpc wrappedNPC;
   public final DataAbilities abilities = new DataAbilities(this);
   public DataDisplay display = new DataDisplay(this);
   public DataStats stats = new DataStats(this);
   public DataInventory inventory = new DataInventory(this);
   public final DataAI ais = new DataAI(this);
   public final DataAdvanced advanced = new DataAdvanced(this);
   public final DataScript script = new DataScript(this);
   public final DataTransform transform = new DataTransform(this);
   public final DataTimers timers = new DataTimers(this);
   public CombatHandler combatHandler = new CombatHandler(this);
   public String linkedName = "";
   public long linkedLast = 0L;
   public LinkedNpcController.LinkedData linkedData;
   public EntityDimensions baseSize = EntityDimensions.scalable(0.6F, 1.8F);
   private static final EntityDimensions sizeSleep = EntityDimensions.scalable(0.8F, 0.4F);
   public float scaleX;
   public float scaleY;
   public float scaleZ;
   private boolean wasKilled = false;
   public RoleInterface role = RoleInterface.NONE;
   public JobInterface job = JobInterface.NONE;
   public HashMap<Integer, DialogOption> dialogs;
   public boolean hasDied = false;
   public long killedtime = 0L;
   public long totalTicksAlive = 0L;
   private int taskCount = 1;
   public int lastInteract = 0;
   public Faction faction;
   private EntityAIRangedAttack aiRange;
   private Goal aiAttackTarget;
   public EntityAILook lookAi;
   public EntityAIAnimation animateAi;
   public List<LivingEntity> interactingEntities = new ArrayList<>();
   public ResourceLocation textureLocation = null;
   public ResourceLocation textureGlowLocation = null;
   public ResourceLocation textureCloakLocation = null;
   public int currentAnimation = 0;
   public int animationStart = 0;
   public int npcVersion = VersionCompatibility.ModRev;
   public IChatMessages messages;
   public boolean updateClient = false;
   public boolean updateAI = false;
   public final ServerBossEvent bossInfo;
   public final HashSet<Integer> tracking = new HashSet<>();
   public double prevChasingPosX;
   public double prevChasingPosY;
   public double prevChasingPosZ;
   public double chasingPosX;
   public double chasingPosY;
   public double chasingPosZ;
   private double startYPos = -6666.0;

   public EntityNPCInterface(EntityType<? extends PathfinderMob> type, Level world) {
      super(type, world);
      if (!this.isClientSide()) {
         this.wrappedNPC = new NPCWrapper<>(this);
      }

      this.registerBaseAttributes();
      this.dialogs = new HashMap<>();
      if (!CustomNpcs.DefaultInteractLine.isEmpty()) {
         this.advanced.interactLines.lines.put(0, new Line(CustomNpcs.DefaultInteractLine));
      }

      this.xpReward = 0;
      this.scaleX = this.scaleY = this.scaleZ = 0.9375F;
      this.faction = this.getFaction();
      this.setFaction(this.faction.id);
      this.updateAI = true;
      this.bossInfo = new ServerBossEvent(this.getDisplayName(), BossBarColor.PURPLE, BossBarOverlay.PROGRESS);
      this.bossInfo.setVisible(false);
   }

   public boolean isSensitiveToWater() {
      return false;
   }

   public boolean isPushedByFluid() {
      return this.ais.movementType != 2;
   }

   public LivingEntity getControllingPassenger() {
      return !this.getPassengers().isEmpty() && this.getPassengers().get(0) instanceof LivingEntity && this.ais.mountControl
         ? (LivingEntity)this.getPassengers().get(0)
         : null;
   }

   private void registerBaseAttributes() {
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.stats.maxHealth);
      this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(CustomNpcs.NpcNavRange);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.getSpeed());
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(this.stats.melee.getStrength());
      this.getAttribute(Attributes.FLYING_SPEED).setBaseValue(this.getSpeed() * 2.0F);
   }

   public static Builder createMobAttributes() {
      return LivingEntity.createLivingAttributes().add(Attributes.ATTACK_DAMAGE).add(Attributes.FLYING_SPEED).add(Attributes.FOLLOW_RANGE);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(RoleData, String.valueOf(""));
      builder.define(JobData, String.valueOf(""));
      builder.define(FactionData, 0);
      builder.define(Animation, 0);
      builder.define(Walking, false);
      builder.define(Interacting, false);
      builder.define(IsDead, false);
      builder.define(Attacking, false);
   }

   public boolean isAlive() {
      return super.isAlive() && !this.isKilled();
   }

   public void tick() {
      super.tick();
      if (this.tickCount % 10 == 0) {
         this.startYPos = this.calculateStartYPos(this.ais.startPos()) + 1.0;
         if (this.startYPos < this.level().getMinBuildHeight() && !this.isClientSide()) {
            this.discard();
         }

         EventHooks.onNPCTick(this);
      }

      this.timers.update();
      if (this.level().isClientSide && this.wasKilled != this.isKilled() && this.wasKilled) {
         this.deathTime = 0;
         this.refreshDimensions();
      }

      this.wasKilled = this.isKilled();
      if (this.currentAnimation == 14) {
         this.deathTime = 19;
      }
   }

   public boolean doHurtTarget(Entity par1Entity) {
      float f = this.stats.melee.getStrength();
      if (this.stats.melee.getDelay() < 10) {
         par1Entity.invulnerableTime = 0;
      }

      if (par1Entity instanceof LivingEntity) {
         NpcEvent.MeleeAttackEvent event = new NpcEvent.MeleeAttackEvent(this.wrappedNPC, (LivingEntity)par1Entity, f);
         if (EventHooks.onNPCAttacksMelee(this, event)) {
            return false;
         }

         f = event.damage;
      }

      Holder<DamageType> damageTypeHolder = this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(NpcDamageSource.NPC);
      boolean var4 = par1Entity.hurt(new DamageSource(damageTypeHolder, this), f);
      if (var4) {
         if (this.getOwner() instanceof Player) {
            EntityUtil.setRecentlyHit((LivingEntity)par1Entity);
         }

         if (this.stats.melee.getKnockback() > 0) {
            par1Entity.push(
               -Mth.sin(this.getYRot() * (float) Math.PI / 180.0F) * this.stats.melee.getKnockback() * 0.5F,
               0.1,
               Mth.cos(this.getYRot() * (float) Math.PI / 180.0F) * this.stats.melee.getKnockback() * 0.5F
            );
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
         }

         if (this.role.getType() == 6) {
            ((RoleCompanion)this.role).attackedEntity(par1Entity);
         }
      }

      if (this.stats.melee.getEffectType() != 0) {
         if (this.stats.melee.getEffectType() != 666) {
            ((LivingEntity)par1Entity)
               .addEffect(
                  new MobEffectInstance(
                     (Holder)PotionEffectType.getHolder(this.stats.melee.getEffectType()).get(),
                     this.stats.melee.getEffectTime() * 20,
                     this.stats.melee.getEffectStrength()
                  )
               );
         } else {
            par1Entity.setRemainingFireTicks(this.stats.melee.getEffectTime() * 20);
         }
      }

      return var4;
   }

   public void aiStep() {
      if (!CustomNpcs.FreezeNPCs) {
         if (this.isNoAi()) {
            super.aiStep();
         } else {
            this.totalTicksAlive++;
            this.updateSwingTime();
            if (this.tickCount % 20 == 0) {
               this.faction = this.getFaction();
            }

            if (!this.level().isClientSide) {
               if (!this.isKilled() && this.tickCount % 20 == 0) {
                  this.advanced.scenes.update();
                  if (this.getHealth() < this.getMaxHealth()) {
                     if (this.stats.healthRegen > 0 && !this.isAttacking()) {
                        this.heal(this.stats.healthRegen);
                     }

                     if (this.stats.combatRegen > 0 && this.isAttacking()) {
                        this.heal(this.stats.combatRegen);
                     }
                  }

                  if (this.faction.getsAttacked && !this.isAttacking()) {
                     for (Monster mob : this.level().getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(16.0, 16.0, 16.0))) {
                        if (mob.getTarget() == null && this.canNpcSee(mob)) {
                           mob.setTarget(this);
                        }
                     }
                  }

                  if (this.linkedData != null && this.linkedData.time > this.linkedLast) {
                     LinkedNpcController.Instance.loadNpcData(this);
                  }

                  if (this.updateClient) {
                     this.updateClient();
                  }

                  if (this.updateAI) {
                     this.updateTasks();
                     this.updateAI = false;
                  }
               }

               if (this.getHealth() <= 0.0F && !this.isKilled()) {
                  this.removeAllEffects();
                  this.entityData.set(IsDead, true);
                  this.updateTasks();
                  this.refreshDimensions();
               }

               if (this.display.getBossbar() == 2) {
                  this.bossInfo.setVisible(this.getTarget() != null);
               }

               this.entityData.set(Walking, !this.getNavigation().isDone());
               this.entityData.set(Interacting, this.isInteracting());
               this.combatHandler.update();
               this.onCollide();
            }

            if (this.wasKilled != this.isKilled() && this.wasKilled) {
               this.reset();
            }

            if (this.level().isDay() && !this.level().isClientSide && this.stats.burnInSun) {
               float f = this.getLightLevelDependentMagicValue();
               if (f > 0.5F && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && this.level().canSeeSky(this.blockPosition())) {
                  this.setRemainingFireTicks(160);
               }
            }

            super.aiStep();
            if (this.level().isClientSide) {
               this.role.clientUpdate();
               if (this.textureCloakLocation != null) {
                  this.cloakUpdate();
               }

               if (this.currentAnimation != (Integer)this.entityData.get(Animation)) {
                  this.currentAnimation = (Integer)this.entityData.get(Animation);
                  this.animationStart = this.tickCount;
                  this.refreshDimensions();
               }

               if (this.job.getType() == 1) {
                  ((JobBard)this.job).aiStep();
               }
            }

            if (this.display.getBossbar() > 0) {
               this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
            }
         }
      }
   }

   public void updateClient() {
      Packets.sendNearby(this, new PacketNpcUpdate(this.getId(), this.writeSpawnData()));
      this.updateClient = false;
   }

   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.level().isClientSide) {
         return this.isAttacking() ? InteractionResult.FAIL : InteractionResult.PASS;
      }

      if (hand != InteractionHand.MAIN_HAND) {
         return InteractionResult.PASS;
      }

      ItemStack stack = player.getItemInHand(hand);
      if (stack != null) {
         Item item = stack.getItem();
         if (item == CustomItems.cloner || item == CustomItems.wand || item == CustomItems.mount || item == CustomItems.scripter) {
            this.setTarget(null);
            this.setLastHurtByMob(null);
            return InteractionResult.SUCCESS;
         }

         if (item == CustomItems.moving) {
            this.setTarget(null);
            stack.set(ItemDataComponents.NPCID, this.getId());
            player.sendSystemMessage(Component.translatable("message.pather.register", new Object[]{this.getName()}));
            return InteractionResult.SUCCESS;
         }
      }

      if (EventHooks.onNPCInteract(this, player)) {
         return InteractionResult.FAIL;
      }

      if (!this.getFaction().isAggressiveToPlayer(player) && !this.isAttacking()) {
         this.addInteract(player);
         Dialog dialog = this.getDialog(player);
         QuestData data = PlayerData.get(player).questData.getQuestCompletion(player, this);
         if (data != null) {
            Packets.send((ServerPlayer)player, new PacketQuestCompletion(data.quest.id));
         } else if (dialog != null) {
            NoppesUtilServer.openDialog(player, this, dialog);
         } else if (this.role.getType() != 0) {
            this.role.interact(player);
         } else {
            this.say(player, this.advanced.getInteractLine());
         }

         return InteractionResult.PASS;
      } else {
         return InteractionResult.FAIL;
      }
   }

   public void addInteract(LivingEntity entity) {
      if (this.ais.stopAndInteract && !this.isAttacking() && entity.isAlive() && !this.isNoAi()) {
         if (this.tickCount - this.lastInteract < 180) {
            this.interactingEntities.clear();
         }

         this.getNavigation().stop();
         this.lastInteract = this.tickCount;
         if (!this.interactingEntities.contains(entity)) {
            this.interactingEntities.add(entity);
         }
      }
   }

   public boolean isInteracting() {
      return this.tickCount - this.lastInteract >= 40 && (!this.isClientSide() || !this.entityData.get(Interacting))
         ? this.ais.stopAndInteract && !this.interactingEntities.isEmpty() && this.tickCount - this.lastInteract < 180
         : true;
   }

   private Dialog getDialog(Player player) {
      for (DialogOption option : this.dialogs.values()) {
         if (option != null && option.hasDialog()) {
            Dialog dialog = option.getDialog();
            if (dialog.availability.isAvailable(player)) {
               return dialog;
            }
         }
      }

      return null;
   }

   public boolean hurt(DamageSource damagesource, float i) {
      if (!this.level().isClientSide && !CustomNpcs.FreezeNPCs && !damagesource.getMsgId().equals("inWall")) {
         if (damagesource.getMsgId().equals("outOfLevel") && this.isKilled()) {
            this.reset();
         }

         i = this.stats.resistances.applyResistance(damagesource, i);
         if (this.invulnerableTime > 20.0F / 2.0F && i <= this.lastHurt) {
            return false;
         }

         Entity entity = NoppesUtilServer.GetDamageSourcee(damagesource);
         LivingEntity attackingEntity = null;
         if (entity instanceof LivingEntity) {
            attackingEntity = (LivingEntity)entity;
         }

         if (attackingEntity != null && attackingEntity == this.getOwner()) {
            return false;
         }

         if (attackingEntity instanceof EntityNPCInterface npc) {
            if (npc.faction.id == this.faction.id) {
               return false;
            }

            if (npc.getOwner() instanceof Player) {
               this.hurtTime = 100;
            }
         } else if (attackingEntity instanceof Player && this.faction.isFriendlyToPlayer((Player)attackingEntity)) {
            return false;
         }

         NpcEvent.DamagedEvent event = new NpcEvent.DamagedEvent(this.wrappedNPC, entity, i, damagesource);
         if (EventHooks.onNPCDamaged(this, event)) {
            return false;
         }

         i = event.damage;
         if (this.isKilled()) {
            return false;
         }

         if (attackingEntity == null) {
            return super.hurt(damagesource, i);
         }

         try {
            if (this.isAttacking()) {
               if (this.getTarget() != null && this.distanceToSqr(this.getTarget()) > this.distanceToSqr(attackingEntity)) {
                  this.setTarget(attackingEntity);
               }

               return super.hurt(damagesource, i);
            } else {
               if (i > 0.0F) {
                  for (EntityNPCInterface npc : this.level().getEntitiesOfClass(EntityNPCInterface.class, this.getBoundingBox().inflate(32.0, 16.0, 32.0))) {
                     if (!npc.isKilled()
                        && npc.advanced.defendFaction
                        && npc.faction.id == this.faction.id
                        && (npc.canNpcSee(this) || npc.ais.directLOS || npc.canNpcSee(attackingEntity))) {
                        npc.onAttack(attackingEntity);
                     }
                  }

                  this.setTarget(attackingEntity);
               }

               return super.hurt(damagesource, i);
            }
         } finally {
            if (event.clearTarget) {
               this.setTarget(null);
               this.setLastHurtByMob(null);
            }
         }
      } else {
         return false;
      }
   }

   protected void actuallyHurt(DamageSource damageSrc, float damageAmount) {
      super.actuallyHurt(damageSrc, damageAmount);
      this.combatHandler.damage(damageSrc, damageAmount);
   }

   public void onAttack(LivingEntity entity) {
      if (entity != null && entity != this && !this.isAttacking() && this.ais.onAttack != 3 && entity != this.getOwner()) {
         super.setTarget(entity);
      }
   }

   public void setTarget(LivingEntity entity) {
      if ((!(entity instanceof Player) || !((Player)entity).getAbilities().invulnerable)
         && (entity == null || entity != this.getOwner())
         && this.getTarget() != entity) {
         if (entity != null) {
            NpcEvent.TargetEvent event = new NpcEvent.TargetEvent(this.wrappedNPC, entity);
            if (EventHooks.onNPCTarget(this, event)) {
               return;
            }

            if (event.entity == null) {
               entity = null;
            } else {
               entity = event.entity.getMCEntity();
            }
         } else {
            for (WrappedGoal en : this.targetSelector.getAvailableGoals()) {
               en.stop();
            }

            if (EventHooks.onNPCTargetLost(this, this.getTarget())) {
               return;
            }
         }

         if (entity != null && entity != this && this.ais.onAttack != 3 && !this.isAttacking() && !this.isClientSide()) {
            Line line = this.advanced.getAttackLine();
            if (line != null) {
               this.saySurrounding(Line.formatTarget(line, entity));
            }
         }

         super.setTarget(entity);
      }
   }

   public void performRangedAttack(LivingEntity entity, float f) {
      ItemStack proj = ItemStackWrapper.MCItem(this.inventory.getProjectile());
      if (proj == null) {
         this.updateAI = true;
      } else {
         NpcEvent.RangedLaunchedEvent event = new NpcEvent.RangedLaunchedEvent(this.wrappedNPC, entity, this.stats.ranged.getStrength());

         for (int i = 0; i < this.stats.ranged.getShotCount(); i++) {
            EntityProjectile projectile = this.shoot(entity, this.stats.ranged.getAccuracy(), proj, f == 1.0F);
            projectile.damage = event.damage;
            projectile.callback = (projectile1, pos, entity1) -> {
               if (proj.getItem() == CustomItems.soulstoneFull) {
                  Entity e = ItemSoulstoneFilled.Spawn(null, proj, this.level(), pos);
                  if (e instanceof LivingEntity && entity1 instanceof LivingEntity) {
                     if (e instanceof Mob) {
                        ((Mob)e).setTarget((LivingEntity)entity1);
                     } else {
                        ((LivingEntity)e).setLastHurtByMob((LivingEntity)entity1);
                     }
                  }
               }

               SoundEvent soundx = this.stats.ranged.getSoundEvent(entity1 != null ? 1 : 2);
               if (soundx != null) {
                  projectile1.playSound(soundx, 1.0F, 1.2F / (this.getRandom().nextFloat() * 0.2F + 0.9F));
               }

               return false;
            };
            SoundEvent sound = this.stats.ranged.getSoundEvent(0);
            if (sound != null) {
               this.playSound(sound, 2.0F, 1.0F);
            }

            event.projectiles.add((IProjectile)NpcAPI.Instance().getIEntity(projectile));
         }

         EventHooks.onNPCRangedLaunched(this, event);
      }
   }

   public EntityProjectile shoot(LivingEntity entity, int accuracy, ItemStack proj, boolean indirect) {
      return this.shoot(entity.getX(), entity.getBoundingBox().minY + entity.getBbHeight() / 2.0F, entity.getZ(), accuracy, proj, indirect);
   }

   public EntityProjectile shoot(double x, double y, double z, int accuracy, ItemStack proj, boolean indirect) {
      EntityProjectile projectile = new EntityProjectile(this.level(), this, proj.copy(), true);
      double varX = x - this.getX();
      double varY = y - (this.getY() + this.getEyeHeight());
      double varZ = z - this.getZ();
      float varF = projectile.hasGravity() ? (float)Math.sqrt(varX * varX + varZ * varZ) : 0.0F;
      float angle = projectile.getAngleForXYZ(varX, varY, varZ, varF, indirect);
      float acc = 20.0F - Mth.floor(accuracy / 5.0F);
      projectile.shoot(varX, varY, varZ, angle, acc);
      this.level().addFreshEntity(projectile);
      return projectile;
   }

   private void clearTasks(GoalSelector tasks) {
      for (WrappedGoal entityaitaskentry : new ArrayList(tasks.getAvailableGoals())) {
         tasks.removeGoal(entityaitaskentry);
      }

      tasks.getAvailableGoals().clear();
      ((GoalSelectorMixin)tasks).lockedFlags().clear();
      ((GoalSelectorMixin)tasks).disabledFlags().clear();
   }

   private void updateTasks() {
      if (this.level() != null && !this.level().isClientSide && this.level() instanceof ServerLevel) {
         ServerLevel sLevel = (ServerLevel)this.level();
         this.clearTasks(this.goalSelector);
         this.clearTasks(this.targetSelector);
         if (!this.isKilled()) {
            this.targetSelector.addGoal(0, new EntityAIClearTarget(this));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
            this.targetSelector
               .addGoal(
                  2, new NpcNearestAttackableTargetGoal<LivingEntity>(this, LivingEntity.class, 4, this.ais.directLOS, false, new NPCAttackSelector(this))
               );
            this.targetSelector.addGoal(3, new EntityAIOwnerHurtByTarget(this));
            this.targetSelector.addGoal(4, new EntityAIOwnerHurtTarget(this));
            if (this.ais.movementType == 1) {
               this.moveControl = new FlyingMoveHelper(this);
               if (!(this.navigation instanceof FlyingPathNavigation)) {
                  this.navigation = new FlyingPathNavigation(this, this.level()) {
                     public boolean isStableDestination(BlockPos p_26439_) {
                        return true;
                     }
                  };
               }
            } else if (this.ais.movementType == 2) {
               this.moveControl = new FlyingMoveHelper(this);
               if (!(this.navigation instanceof WaterBoundPathNavigation)) {
                  this.navigation = new WaterBoundPathNavigation(this, this.level());
               }
            } else {
               this.moveControl = new MoveControl(this);
               if (!(this.navigation instanceof GroundPathNavigation)) {
                  this.navigation = new NpcGroundPathNavigator(this, this.level());
               }

               this.goalSelector.addGoal(0, new EntityAIWaterNav(this));
            }

            this.taskCount = 1;
            this.addRegularEntries();
            this.doorInteractType();
            this.seekShelter();
            this.setResponse();
            this.setMoveType();
         }
      }
   }

   protected PathNavigation createNavigation(Level p_21480_) {
      return new NpcGroundPathNavigator(this, p_21480_);
   }

   private void setResponse() {
      this.aiAttackTarget = this.aiRange = null;
      if (this.ais.canSprint) {
         this.goalSelector.addGoal(this.taskCount++, new EntityAISprintToTarget(this));
      }

      if (this.ais.onAttack == 1) {
         this.goalSelector.addGoal(this.taskCount++, new EntityAIPanic(this, 1.2F));
      } else if (this.ais.onAttack == 2) {
         this.goalSelector.addGoal(this.taskCount++, new EntityAIAvoidTarget(this));
      } else if (this.ais.onAttack == 0) {
         if (this.ais.canLeap) {
            this.goalSelector.addGoal(this.taskCount++, new EntityAIPounceTarget(this));
         }

         this.goalSelector.addGoal(this.taskCount, this.aiAttackTarget = new EntityAIAttackTarget(this));
         if (this.inventory.getProjectile() != null) {
            this.goalSelector.addGoal(this.taskCount++, this.aiRange = new EntityAIRangedAttack(this));
         }
      } else if (this.ais.onAttack == 3) {
      }
   }

   public boolean canFly() {
      return this.navigation instanceof FlyingPathNavigation;
   }

   public void setMoveType() {
      if (this.ais.getMovingType() == 1) {
         this.goalSelector.addGoal(this.taskCount++, new EntityAIWander(this));
      }

      if (this.ais.getMovingType() == 2) {
         this.goalSelector.addGoal(this.taskCount++, new EntityAIMovingPath(this));
      }
   }

   public void doorInteractType() {
      if (this.navigation instanceof GroundPathNavigation) {
         Goal aiDoor = null;
         if (this.ais.doorInteract == 1) {
            this.goalSelector.addGoal(this.taskCount++, aiDoor = new OpenDoorGoal(this, true));
         } else if (this.ais.doorInteract == 0) {
            this.goalSelector.addGoal(this.taskCount++, aiDoor = new EntityAIBustDoor(this));
         }

         ((GroundPathNavigation)this.navigation).setCanOpenDoors(aiDoor != null);
      }
   }

   public void seekShelter() {
      if (this.ais.findShelter == 0) {
         this.goalSelector.addGoal(this.taskCount++, new EntityAIMoveIndoors(this));
      } else if (this.ais.findShelter == 1) {
         if (!this.canFly()) {
            this.goalSelector.addGoal(this.taskCount++, new RestrictSunGoal(this));
         }

         this.goalSelector.addGoal(this.taskCount++, new EntityAIFindShade(this));
      }
   }

   public void addRegularEntries() {
      this.goalSelector.addGoal(this.taskCount++, new EntityAIReturn(this));
      this.goalSelector.addGoal(this.taskCount++, new EntityAIFollow(this));
      if (this.ais.getStandingType() != 1 && this.ais.getStandingType() != 3) {
         this.goalSelector.addGoal(this.taskCount++, new EntityAIWatchClosest(this, LivingEntity.class, 5.0F));
      }

      this.goalSelector.addGoal(this.taskCount++, this.lookAi = new EntityAILook(this));
      this.goalSelector.addGoal(this.taskCount++, new EntityAIWorldLines(this));
      this.goalSelector.addGoal(this.taskCount++, new EntityAIJob(this));
      this.goalSelector.addGoal(this.taskCount++, new EntityAIRole(this));
      this.goalSelector.addGoal(this.taskCount++, this.animateAi = new EntityAIAnimation(this));
      if (this.transform.isValid()) {
         this.goalSelector.addGoal(this.taskCount++, new EntityAITransform(this));
      }
   }

   public float getSpeed() {
      return this.ais.getWalkingSpeed() / 20.0F;
   }

   protected float getWaterSlowDown() {
      return this.ais.movementType == 2 ? 0.95F : 0.8F;
   }

   public float getWalkTargetValue(BlockPos pos) {
      if (this.ais.movementType == 2) {
         return this.isInWater() ? 10.0F : 0.0F;
      }

      float weight = this.level().getLightEmission(pos) - 0.5F;
      if (this.level().getBlockState(pos).isSolidRender(this.level(), pos)) {
         weight += 10.0F;
      }

      return weight;
   }

   protected int decreaseAirSupply(int par1) {
      return !this.stats.canDrown ? par1 : super.decreaseAirSupply(par1);
   }

   public Set<String> getTags() {
      return super.getTags();
   }

   public TagKey<EntityType<?>> getMobType() {
      return this.stats == null ? null : this.stats.creatureType;
   }

   public int getAmbientSoundInterval() {
      return 160;
   }

   public void playAmbientSound() {
      if (this.isAlive()) {
         this.advanced.playSound(this.getTarget() != null ? 1 : 0, this.getSoundVolume(), this.getVoicePitch());
      }
   }

   protected void playHurtSound(DamageSource source) {
      this.advanced.playSound(2, this.getSoundVolume(), this.getVoicePitch());
   }

   public SoundEvent getDeathSound() {
      return null;
   }

   public float getVoicePitch() {
      return this.advanced.disablePitch ? 1.0F : super.getVoicePitch();
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      if (this.advanced.getSound(4) != null) {
         this.advanced.playSound(4, 0.15F, 1.0F);
      } else {
         super.playStepSound(pos, state);
      }
   }

   public ServerPlayer getFakeChatPlayer() {
      if (this.level().isClientSide) {
         return null;
      }

      EntityUtil.Copy(this, ChatEventPlayer);
      ChatEventProfile.npc = this;
      ((EntityIMixin)ChatEventPlayer).setLevel((ServerLevel)this.level());
      ChatEventPlayer.setPos(this.getX(), this.getY(), this.getZ());
      return ChatEventPlayer;
   }

   public void saySurrounding(Line line) {
      if (line != null) {
         if (line.getShowText() && !line.getText().isEmpty()) {
         }

         for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(20.0, 20.0, 20.0))) {
            this.say(player, line);
         }
      }
   }

   public void say(Player player, Line line) {
      if (line != null && this.canNpcSee(player)) {
         if (!line.getSound().isEmpty()) {
            BlockPos pos = this.blockPosition();
            Packets.send((ServerPlayer)player, new PacketPlaySound(line.getSound(), pos, this.getSoundVolume(), this.getVoicePitch()));
         }

         if (!line.getText().isEmpty()) {
            Packets.send((ServerPlayer)player, new PacketChatBubble(this.getId(), Component.translatable(line.getText()), line.getShowText()));
         }
      }
   }

   public boolean shouldShowName() {
      return true;
   }

   public void push(double d, double d1, double d2) {
      if (this.isWalking() && !this.isKilled()) {
         super.push(d, d1, d2);
      }
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.npcVersion = compound.getInt("ModRev");
      VersionCompatibility.CheckNpcCompatibility(this, compound);
      this.display.readToNBT(compound);
      this.stats.readToNBT(compound);
      this.ais.readToNBT(compound);
      this.script.load(compound);
      this.timers.load(compound);
      this.advanced.readToNBT(compound);
      this.role.load(compound);
      this.job.load(compound);
      this.inventory.load(compound);
      this.transform.readToNBT(compound);
      this.killedtime = compound.getLong("KilledTime");
      this.totalTicksAlive = compound.getLong("TotalTicksAlive");
      this.linkedName = compound.getString("LinkedNpcName");
      if (!this.isClientSide()) {
         LinkedNpcController.Instance.loadNpcData(this);
      }

      this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(CustomNpcs.NpcNavRange);
      this.updateAI = true;
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      this.display.save(compound);
      this.stats.save(compound);
      this.ais.save(compound);
      this.script.save(compound);
      this.timers.save(compound);
      this.advanced.save(compound);
      this.role.save(compound);
      this.job.save(compound);
      this.inventory.save(compound);
      this.transform.save(compound);
      compound.putLong("KilledTime", this.killedtime);
      compound.putLong("TotalTicksAlive", this.totalTicksAlive);
      compound.putInt("ModRev", this.npcVersion);
      compound.putString("LinkedNpcName", this.linkedName);
   }

   public EntityDimensions getDimensions(Pose poseIn) {
      EntityDimensions size = this.baseSize;
      if (this.currentAnimation == 2 || this.currentAnimation == 7 || this.deathTime > 0) {
         size = sizeSleep;
      } else if (this.isPassenger() || this.currentAnimation == 1) {
         size = this.baseSize.scale(1.0F, 0.77F);
      }

      size = size.scale(this.display.getSize() * 0.2F);
      if (this.display.getHitboxState() == 1 || this.isKilled() && this.stats.hideKilledBody) {
         size = EntityDimensions.scalable(1.0E-5F, size.height());
      }

      return size;
   }

   public void tickDeath() {
      if (this.stats.spawnCycle != 3 && this.stats.spawnCycle != 4) {
         this.deathTime++;
         if (!this.level().isClientSide) {
            if (!this.hasDied) {
               this.remove(RemovalReason.KILLED);
            }

            if (this.killedtime < System.currentTimeMillis()
               && (this.stats.spawnCycle == 0 || this.level().isDay() && this.stats.spawnCycle == 1 || !this.level().isDay() && this.stats.spawnCycle == 2)) {
               this.reset();
            }
         }
      } else {
         super.tickDeath();
      }
   }

   public void reset() {
      boolean needsSync = this.hasDied;
      this.hasDied = false;
      this.unsetRemoved();
      this.dead = false;
      this.wasKilled = false;
      this.setSprinting(false);
      this.setHealth(this.getMaxHealth());
      this.entityData.set(Animation, 0);
      this.entityData.set(Walking, false);
      this.entityData.set(IsDead, false);
      this.entityData.set(Interacting, false);
      this.interactingEntities.clear();
      this.combatHandler.reset();
      this.setTarget(null);
      this.setLastHurtByMob(null);
      this.deathTime = 0;
      if (this.ais.returnToStart && !this.hasOwner() && !this.isClientSide() && !this.isPassenger()) {
         this.moveTo(this.getStartXPos(), this.getStartYPos(), this.getStartZPos(), this.getYRot(), this.getXRot());
      }

      this.killedtime = 0L;
      this.clearFire();
      this.removeAllEffects();
      this.travel(Vec3.ZERO);
      this.walkDistO = this.walkDist = 0.0F;
      this.getNavigation().stop();
      this.currentAnimation = 0;
      this.refreshDimensions();
      this.updateAI = true;
      this.ais.movingPos = 0;
      if (this.getOwner() != null) {
         this.getOwner().setLastHurtMob(null);
      }

      this.bossInfo.setVisible(this.display.getBossbar() == 1);
      this.job.reset();
      EventHooks.onNPCInit(this);
      if (needsSync) {
         List<DataValue<?>> data = this.getEntityData().getNonDefaultValues();

         for (ServerPlayer player : this.level().getServer().getPlayerList().getPlayers()) {
            if (this.display.isVisibleTo(player) || player.isSpectator() || player.getMainHandItem().getItem() == CustomItems.wand) {
               Packets.send(player, new PacketUpdatePhysics(this));
               if (data != null) {
                  player.connection.send(new ClientboundSetEntityDataPacket(this.getId(), data));
               }

               Packets.send(player, new PacketNpcUpdate(this.getId(), this.writeSpawnData()));
            }
         }
      }
   }

   public void onCollide() {
      if (this.isAlive() && this.tickCount % 4 == 0 && !this.level().isClientSide) {
         AABB axisalignedbb = null;
         if (this.getVehicle() != null && this.getVehicle().isAlive()) {
            axisalignedbb = this.getBoundingBox().minmax(this.getVehicle().getBoundingBox()).inflate(1.0, 0.0, 1.0);
         } else {
            axisalignedbb = this.getBoundingBox().inflate(1.0, 0.5, 1.0);
         }

         List list = this.level().getEntitiesOfClass(LivingEntity.class, axisalignedbb);
         if (list != null) {
            for (int i = 0; i < list.size(); i++) {
               Entity entity = (Entity)list.get(i);
               if (entity != this && entity.isAlive()) {
                  EventHooks.onNPCCollide(this, entity);
               }
            }
         }
      }
   }

   public void cloakUpdate() {
      this.prevChasingPosX = this.chasingPosX;
      this.prevChasingPosY = this.chasingPosY;
      this.prevChasingPosZ = this.chasingPosZ;
      double d0 = this.getX() - this.chasingPosX;
      double d1 = this.getY() - this.chasingPosY;
      double d2 = this.getZ() - this.chasingPosZ;
      double d3 = 10.0;
      if (d0 > 10.0) {
         this.chasingPosX = this.getX();
         this.prevChasingPosX = this.chasingPosX;
      }

      if (d2 > 10.0) {
         this.chasingPosZ = this.getZ();
         this.prevChasingPosZ = this.chasingPosZ;
      }

      if (d1 > 10.0) {
         this.chasingPosY = this.getY();
         this.prevChasingPosY = this.chasingPosY;
      }

      if (d0 < -10.0) {
         this.chasingPosX = this.getX();
         this.prevChasingPosX = this.chasingPosX;
      }

      if (d2 < -10.0) {
         this.chasingPosZ = this.getZ();
         this.prevChasingPosZ = this.chasingPosZ;
      }

      if (d1 < -10.0) {
         this.chasingPosY = this.getY();
         this.prevChasingPosY = this.chasingPosY;
      }

      this.chasingPosX += d0 * 0.25;
      this.chasingPosZ += d2 * 0.25;
      this.chasingPosY += d1 * 0.25;
   }

   public boolean removeWhenFarAway(double distanceToPlayer) {
      return this.stats != null && this.stats.spawnCycle == 4;
   }

   public ItemStack getMainHandItem() {
      IItemStack item = null;
      if (this.isAttacking()) {
         item = this.inventory.getRightHand();
      } else if (this.role.getType() == 6) {
         item = ((RoleCompanion)this.role).getItemInHand();
      } else if (this.job.overrideMainHand) {
         item = this.job.getMainhand();
      } else {
         item = this.inventory.getRightHand();
      }

      return ItemStackWrapper.MCItem(item);
   }

   public ItemStack getOffhandItem() {
      IItemStack item = null;
      if (this.isAttacking()) {
         item = this.inventory.getLeftHand();
      } else if (this.job.overrideOffHand) {
         item = this.job.getOffhand();
      } else {
         item = this.inventory.getLeftHand();
      }

      return ItemStackWrapper.MCItem(item);
   }

   public ItemStack getItemBySlot(EquipmentSlot slot) {
      if (slot == EquipmentSlot.MAINHAND) {
         return this.getMainHandItem();
      } else {
         return slot == EquipmentSlot.OFFHAND ? this.getOffhandItem() : ItemStackWrapper.MCItem(this.inventory.getArmor(3 - slot.getIndex()));
      }
   }

   public void setItemSlot(EquipmentSlot slot, ItemStack item) {
      if (slot == EquipmentSlot.MAINHAND) {
         this.inventory.weapons.put(0, NpcAPI.Instance().getIItemStack(item));
      } else if (slot == EquipmentSlot.OFFHAND) {
         this.inventory.weapons.put(2, NpcAPI.Instance().getIItemStack(item));
      } else {
         this.inventory.armor.put(3 - slot.getIndex(), NpcAPI.Instance().getIItemStack(item));
      }
   }

   public Iterable<ItemStack> getArmorSlots() {
      ArrayList<ItemStack> list = new ArrayList<>();

      for (int i = 0; i < 4; i++) {
         list.add(ItemStackWrapper.MCItem(this.inventory.armor.get(3 - i)));
      }

      return list;
   }

   public Iterable<ItemStack> getAllSlots() {
      ArrayList list = new ArrayList();
      list.add(ItemStackWrapper.MCItem(this.inventory.weapons.get(0)));
      list.add(ItemStackWrapper.MCItem(this.inventory.weapons.get(2)));
      return list;
   }

   protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
   }

   protected void dropFromLootTable(DamageSource damageSourceIn, boolean attackedRecently) {
   }

   public void die(DamageSource damagesource) {
      this.setSprinting(false);
      this.getNavigation().stop();
      this.clearFire();
      this.removeAllEffects();
      if (!this.isClientSide()) {
         this.advanced.playSound(3, this.getSoundVolume(), this.getVoicePitch());
         Entity attackingEntity = NoppesUtilServer.GetDamageSourcee(damagesource);
         NpcEvent.DiedEvent event = new NpcEvent.DiedEvent(this.wrappedNPC, damagesource, attackingEntity);
         event.droppedItems = this.inventory.getItemsRNG();
         event.expDropped = this.inventory.getExpRNG();
         event.line = this.advanced.getKilledLine();
         EventHooks.onNPCDied(this, event);
         this.bossInfo.setVisible(false);
         this.inventory.dropStuff(event, attackingEntity, damagesource);
         if (event.line != null) {
            this.saySurrounding(Line.formatTarget((Line)event.line, attackingEntity instanceof LivingEntity ? (LivingEntity)attackingEntity : null));
         }
      }

      super.die(damagesource);
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossInfo.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossInfo.removePlayer(player);
   }

   public void remove(RemovalReason reason) {
      if (reason != RemovalReason.KILLED) {
         super.remove(reason);
      } else {
         this.hasDied = true;
         this.ejectPassengers();
         this.stopRiding();
         if (!this.level().isClientSide && this.stats.spawnCycle != 3 && this.stats.spawnCycle != 4) {
            this.setHealth(-1.0F);
            this.setSprinting(false);
            this.getNavigation().stop();
            this.setCurrentAnimation(2);
            this.refreshDimensions();
            if (this.killedtime <= 0L) {
               this.killedtime = this.stats.respawnTime * 1000 + System.currentTimeMillis();
            }

            this.role.killed();
            this.job.killed();
         } else {
            this.delete();
         }
      }
   }

   public void delete() {
      VisibilityController.instance.remove(this);
      this.role.delete();
      this.job.delete();
      super.remove(RemovalReason.DISCARDED);
   }

   public float getStartXPos() {
      return this.ais.startPos().getX() + this.ais.bodyOffsetX / 10.0F;
   }

   public float getStartZPos() {
      return this.ais.startPos().getZ() + this.ais.bodyOffsetZ / 10.0F;
   }

   public boolean isVeryNearAssignedPlace() {
      double xx = this.getX() - this.getStartXPos();
      double zz = this.getZ() - this.getStartZPos();
      return !(xx < -0.2) && !(xx > 0.2) ? !(zz < -0.2) && !(zz > 0.2) : false;
   }

   public double getStartYPos() {
      return this.startYPos < this.level().getMinBuildHeight() ? this.calculateStartYPos(this.ais.startPos()) : this.startYPos;
   }

   private double calculateStartYPos(BlockPos pos) {
      BlockPos startPos = this.ais.startPos();

      while (pos.getY() > this.level().getMinBuildHeight()) {
         BlockState state = this.level().getBlockState(pos);
         VoxelShape shape = state.getShape(this.level(), pos);
         if (!shape.isEmpty()) {
            AABB bb = shape.bounds().move(pos);
            if (this.ais.movementType != 2 || startPos.getY() > pos.getY() || !state.is(Blocks.WATER)) {
               return bb.maxY;
            }

            pos = pos.below();
         } else {
            pos = pos.below();
         }
      }

      return this.level().getMinBuildHeight();
   }

   private BlockPos calculateTopPos(BlockPos pos) {
      for (BlockPos check = pos; check.getY() > this.level().getMinBuildHeight(); check = check.below()) {
         BlockState state = this.level().getBlockState(pos);
         VoxelShape shape = state.getShape(this.level(), pos);
         if (!shape.isEmpty()) {
            AABB bb = shape.bounds().move(pos);
            if (bb != null) {
               return check;
            }
         }
      }

      return pos;
   }

   public boolean isInRange(Entity entity, double range) {
      return this.isInRange(entity.getX(), entity.getY(), entity.getZ(), range);
   }

   public boolean isInRange(double posX, double posY, double posZ, double range) {
      double y = Math.abs(this.getY() - posY);
      if (posY >= this.level().getMinBuildHeight() && y > range) {
         return false;
      }

      double x = Math.abs(this.getX() - posX);
      double z = Math.abs(this.getZ() - posZ);
      return x <= range && z <= range;
   }

   public void givePlayerItem(Player player, ItemStack item) {
      if (!this.level().isClientSide) {
         item = item.copy();
         float f = 0.7F;
         double d = (double)(this.level().random.nextFloat() * f) + (1.0F - f);
         double d1 = (double)(this.level().random.nextFloat() * f) + (1.0F - f);
         double d2 = (double)(this.level().random.nextFloat() * f) + (1.0F - f);
         ItemEntity entityitem = new ItemEntity(this.level(), this.getX() + d, this.getY() + d1, this.getZ() + d2, item);
         entityitem.setPickUpDelay(2);
         this.level().addFreshEntity(entityitem);
         int i = item.getCount();
         if (player.getInventory().add(item)) {
            this.level()
               .playSound(
                  null,
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  SoundEvents.ITEM_PICKUP,
                  SoundSource.PLAYERS,
                  0.2F,
                  ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F
               );
            player.take(entityitem, i);
            if (item.getCount() <= 0) {
               entityitem.discard();
            }
         }
      }
   }

   public boolean isSleeping() {
      return this.currentAnimation == 2 && !this.isAttacking();
   }

   public boolean isWalking() {
      return this.ais.getMovingType() != 0 || this.isAttacking() || this.isFollower() || (Boolean)this.entityData.get(Walking);
   }

   public boolean isCrouching() {
      return this.currentAnimation == 4;
   }

   public void knockback(double strength, double ratioX, double ratioZ) {
      super.knockback(strength * (2.0F - this.stats.resistances.knockback), ratioX, ratioZ);
   }

   public Faction getFaction() {
      Faction fac = FactionController.instance.getFaction((Integer)this.entityData.get(FactionData));
      return fac == null ? FactionController.instance.getFaction(FactionController.instance.getFirstFactionId()) : fac;
   }

   public boolean isClientSide() {
      return this.level() == null || this.level().isClientSide;
   }

   public void setFaction(int id) {
      if (id >= 0 && !this.isClientSide()) {
         this.entityData.set(FactionData, id);
      }
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      if (this.stats.potionImmune) {
         return false;
      } else {
         return this.getMobType() == EntityTypeTags.ARTHROPOD && effect.getEffect() == MobEffects.POISON ? false : super.canBeAffected(effect);
      }
   }

   public boolean isAttacking() {
      return (Boolean)this.entityData.get(Attacking);
   }

   public boolean isKilled() {
      return this.isRemoved() || (Boolean)this.entityData.get(IsDead);
   }

   public void writeSpawnData(FriendlyByteBuf buffer) {
      buffer.writeNbt(this.writeSpawnData());
   }

   public CompoundTag writeSpawnData() {
      CompoundTag compound = new CompoundTag();
      this.display.save(compound);
      compound.putInt("MaxHealth", this.stats.maxHealth);
      compound.put("Armor", NBTTags.nbtIItemStackMap(this.registryAccess(), this.inventory.armor));
      compound.put("Weapons", NBTTags.nbtIItemStackMap(this.registryAccess(), this.inventory.weapons));
      compound.putInt("Speed", this.ais.getWalkingSpeed());
      compound.putBoolean("MountControl", this.ais.mountControl);
      compound.putBoolean("DeadBody", this.stats.hideKilledBody);
      compound.putInt("StandingState", this.ais.getStandingType());
      compound.putInt("MovingState", this.ais.getMovingType());
      compound.putInt("Orientation", this.ais.orientation);
      compound.putFloat("PositionXOffset", this.ais.bodyOffsetX);
      compound.putFloat("PositionYOffset", this.ais.bodyOffsetY);
      compound.putFloat("PositionZOffset", this.ais.bodyOffsetZ);
      compound.putInt("Role", this.role.getType());
      compound.putInt("Job", this.job.getType());
      if (this.job.getType() == 1) {
         CompoundTag bard = new CompoundTag();
         this.job.save(bard);
         compound.put("Bard", bard);
      }

      if (this.job.getType() == 9) {
         CompoundTag bard = new CompoundTag();
         this.job.save(bard);
         compound.put("Puppet", bard);
      }

      if (this.role.getType() == 6) {
         CompoundTag bard = new CompoundTag();
         this.role.save(bard);
         compound.put("Companion", bard);
      }

      if (this instanceof EntityCustomNpc) {
         compound.put("ModelData", ((EntityCustomNpc)this).modelData.save());
      }

      return compound;
   }

   public void readSpawnData(FriendlyByteBuf buf) {
      this.readSpawnData(buf.readNbt());
   }

   public void readSpawnData(CompoundTag compound) {
      this.stats.setMaxHealth(compound.getInt("MaxHealth"));
      this.ais.setWalkingSpeed(compound.getInt("Speed"));
      this.stats.hideKilledBody = compound.getBoolean("DeadBody");
      this.ais.setStandingType(compound.getInt("StandingState"));
      this.ais.mountControl = compound.getBoolean("MountControl");
      this.ais.setMovingType(compound.getInt("MovingState"));
      this.ais.orientation = compound.getInt("Orientation");
      this.ais.bodyOffsetX = compound.getFloat("PositionXOffset");
      this.ais.bodyOffsetY = compound.getFloat("PositionYOffset");
      this.ais.bodyOffsetZ = compound.getFloat("PositionZOffset");
      this.inventory.armor = NBTTags.getIItemStackMap(this.registryAccess(), compound.getList("Armor", 10));
      this.inventory.weapons = NBTTags.getIItemStackMap(this.registryAccess(), compound.getList("Weapons", 10));
      this.advanced.setRole(compound.getInt("Role"));
      this.advanced.setJob(compound.getInt("Job"));
      if (this.job.getType() == 1) {
         CompoundTag bard = compound.getCompound("Bard");
         this.job.load(bard);
      }

      if (this.job.getType() == 9) {
         CompoundTag puppet = compound.getCompound("Puppet");
         this.job.load(puppet);
      }

      if (this.role.getType() == 6) {
         CompoundTag puppet = compound.getCompound("Companion");
         this.role.load(puppet);
      }

      if (this instanceof EntityCustomNpc) {
         ((EntityCustomNpc)this).modelData.load(compound.getCompound("ModelData"));
      }

      this.display.readToNBT(compound);
      this.refreshDimensions();
   }

   public CommandSourceStack createCommandSourceStack() {
      if (this.level().isClientSide) {
         return super.createCommandSourceStack();
      }

      EntityUtil.Copy(this, CommandPlayer);
      ((EntityIMixin)CommandPlayer).setLevel((ServerLevel)this.level());
      CommandPlayer.setPos(this.getX(), this.getY(), this.getZ());
      return new CommandSourceStack(
         this,
         this.position(),
         this.getRotationVector(),
         this.level() instanceof ServerLevel ? (ServerLevel)this.level() : null,
         this.getPermissionLevel(),
         this.getName().getString(),
         this.getDisplayName(),
         this.level().getServer(),
         this
      );
   }

   public Component getName() {
      return Component.translatable(this.display.getName());
   }

   public void setImmuneToFire(boolean immuneToFire) {
      this.stats.immuneToFire = immuneToFire;
   }

   public boolean fireImmune() {
      return this.stats.immuneToFire;
   }

   public boolean causeFallDamage(float distance, float modifier, DamageSource source) {
      return !this.stats.noFallDamage ? super.causeFallDamage(distance, modifier, source) : false;
   }

   public void makeStuckInBlock(BlockState state, Vec3 motionMultiplierIn) {
      if (state != null && !state.is(Blocks.COBWEB) || !this.stats.ignoreCobweb) {
         super.makeStuckInBlock(state, motionMultiplierIn);
      }
   }

   public boolean canBeCollidedWith() {
      return !this.isKilled() && this.display.getHitboxState() == 2;
   }

   protected void pushEntities() {
      if (this.display.getHitboxState() == 0) {
         super.pushEntities();
      }
   }

   public boolean isPushable() {
      return this.isWalking() && !this.isKilled();
   }

   public PushReaction getPistonPushReaction() {
      return this.display.getHitboxState() == 0 ? super.getPistonPushReaction() : PushReaction.IGNORE;
   }

   public EntityAIRangedAttack getRangedTask() {
      return this.aiRange;
   }

   public String getRoleData() {
      return (String)this.entityData.get(RoleData);
   }

   public void setRoleData(String s) {
      this.entityData.set(RoleData, s);
   }

   public String getJobData() {
      return (String)this.entityData.get(RoleData);
   }

   public void setJobData(String s) {
      this.entityData.set(RoleData, s);
   }

   public Level getCommandSenderWorld() {
      return this.level();
   }

   public boolean isInvisibleTo(Player player) {
      return this.display.getVisible() == 1 && player.getMainHandItem().getItem() != CustomItems.wand && !this.display.availability.hasOptions();
   }

   public boolean isInvisible() {
      return this.display.getVisible() != 0 && !this.display.availability.hasOptions();
   }

   public void setInvisible(ServerPlayer playerMP) {
      if (this.tracking.contains(playerMP.getId())) {
         this.tracking.remove(playerMP.getId());
         Packets.send(playerMP, new PacketNpcVisibleFalse(this.getId()));
      }
   }

   public void setVisible(ServerPlayer playerMP) {
      if (!this.tracking.contains(playerMP.getId())) {
         this.tracking.add(playerMP.getId());
         Packets.send(playerMP, new PacketNpcVisibleTrue(this));
         List<DataValue<?>> data = this.getEntityData().getNonDefaultValues();
         if (data != null) {
            playerMP.connection.send(new ClientboundSetEntityDataPacket(this.getId(), data));
         }
      }

      Packets.send(playerMP, new PacketNpcUpdate(this.getId(), this.writeSpawnData()));
   }

   public void setCurrentAnimation(int animation) {
      this.currentAnimation = animation;
      this.entityData.set(Animation, animation);
   }

   public boolean canNpcSee(Entity entity) {
      return this.getSensing().hasLineOfSight(entity);
   }

   public boolean isFollower() {
      return this.advanced.scenes.getOwner() != null ? true : this.role.isFollowing() || this.job.isFollowing();
   }

   public LivingEntity getOwner() {
      if (this.advanced.scenes.getOwner() != null) {
         return this.advanced.scenes.getOwner();
      } else if (this.role.getType() == 2 && this.role instanceof RoleFollower) {
         return ((RoleFollower)this.role).owner;
      } else if (this.role.getType() == 6 && this.role instanceof RoleCompanion) {
         return ((RoleCompanion)this.role).owner;
      } else {
         return this.job.getType() == 5 && this.job instanceof JobFollower ? ((JobFollower)this.job).following : null;
      }
   }

   public boolean hasOwner() {
      return this.advanced.scenes.getOwner() != null
         ? true
         : this.role.getType() == 2 && ((RoleFollower)this.role).hasOwner()
            || this.role.getType() == 6 && ((RoleCompanion)this.role).hasOwner()
            || this.job.getType() == 5 && ((JobFollower)this.job).hasOwner();
   }

   public int followRange() {
      if (this.advanced.scenes.getOwner() != null) {
         return 4;
      } else if (this.role.getType() == 2 && this.role.isFollowing()) {
         return 6;
      } else if (this.role.getType() == 6 && this.role.isFollowing()) {
         return 4;
      } else {
         return this.job.getType() == 5 && this.job.isFollowing() ? 4 : 15;
      }
   }

   protected float getDamageAfterArmorAbsorb(DamageSource source, float damage) {
      if (this.role.getType() == 6) {
         damage = ((RoleCompanion)this.role).getDamageAfterArmorAbsorb(source, damage);
      }

      return damage;
   }

   public boolean isAlliedTo(Entity entity) {
      if (!this.isClientSide()) {
         if (entity instanceof Player && this.getFaction().isFriendlyToPlayer((Player)entity)) {
            return true;
         }

         if (entity == this.getOwner()) {
            return true;
         }

         if (entity instanceof EntityNPCInterface && ((EntityNPCInterface)entity).faction.id == this.faction.id) {
            return true;
         }
      }

      return super.isAlliedTo(entity);
   }

   public void setDataWatcher(SynchedEntityData entityData) {
      List<DataValue<?>> list = new ArrayList<>();

      for (DataItem<?> entry : ((ISynchedEntityData)entityData).getAll()) {
         if (entry.getValue() instanceof DataValue) {
            list.add((DataValue<?>)entry.getValue());
         }
      }

      this.entityData.assignValues(list);
   }

   public void travel(Vec3 travelVector) {
      BlockPos pos = this.blockPosition();
      if (this.isAlive() && this.isVehicle() && this.ais.mountControl && this.getControllingPassenger() != null) {
         LivingEntity livingentity = this.getControllingPassenger();
         this.setYRot(livingentity.getYRot());
         this.yRotO = this.getYRot();
         this.setXRot(livingentity.getXRot() * 0.5F);
         this.setRot(this.getYRot(), this.getXRot());
         this.yBodyRot = this.getYRot();
         this.yHeadRot = this.yBodyRot;
         float f = livingentity.xxa * 0.5F;
         float f1 = livingentity.zza;
         if (f1 <= 0.0F) {
            f1 *= 0.25F;
         }

         this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.1F);
         super.travel(new Vec3(f, travelVector.y, f1));
      } else {
         this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(0.5);
         super.travel(travelVector);
      }

      if (this.role.getType() == 6 && !this.isClientSide()) {
         BlockPos delta = this.blockPosition().subtract(pos);
         ((RoleCompanion)this.role).addMovementStat(delta.getX(), delta.getY(), delta.getZ());
      }
   }

   public boolean canBeLeashed() {
      return false;
   }

   public boolean isLeashed() {
      return false;
   }

   public boolean nearPosition(BlockPos pos) {
      BlockPos npcpos = this.blockPosition();
      float x = npcpos.getX() - pos.getX();
      float z = npcpos.getZ() - pos.getZ();
      float y = npcpos.getY() - pos.getY();
      float height = Mth.ceil(this.getBbHeight() + 1.0F) * Mth.ceil(this.getBbHeight() + 1.0F);
      return x * x + z * z < 2.5 && y * y < height + 2.5;
   }

   public void tpTo(LivingEntity owner) {
      if (owner != null) {
         Direction facing = owner.getDirection().getOpposite();
         BlockPos pos = new BlockPos((int)owner.getX(), (int)owner.getBoundingBox().minY, (int)owner.getZ());
         pos = pos.offset(facing.getStepX(), 0, facing.getStepZ());
         pos = this.calculateTopPos(pos);

         for (int i = -1; i < 2; i++) {
            for (int j = 0; j < 3; j++) {
               BlockPos check;
               if (facing.getStepX() == 0) {
                  check = pos.offset(i, 0, j * facing.getStepZ());
               } else {
                  check = pos.offset(j * facing.getStepX(), 0, i);
               }

               check = this.calculateTopPos(check);
               if (!this.level().getBlockState(check).isSolidRender(this.level(), check)
                  && !this.level().getBlockState(check.above()).isSolidRender(this.level(), check.above())) {
                  this.moveTo(check.getX() + 0.5F, check.getY(), check.getZ() + 0.5F, this.getYRot(), this.getXRot());
                  this.getNavigation().stop();
                  break;
               }
            }
         }
      }
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> para) {
      super.onSyncedDataUpdated(para);
      if (Animation.equals(para)) {
         this.refreshDimensions();
      }
   }

   protected void updateControlFlags() {
      boolean flag1 = !(this.getVehicle() instanceof Boat);
      this.goalSelector.setControlFlag(Flag.MOVE, true);
      this.goalSelector.setControlFlag(Flag.JUMP, flag1);
      this.goalSelector.setControlFlag(Flag.LOOK, true);
   }

   public void checkDespawn() {
      super.checkDespawn();
      if (this.getNoActionTime() != 0 && this.level() != null) {
         Entity entity = this.level().getNearestPlayer(this, -1.0);
         if (entity != null) {
            double d0 = entity.distanceToSqr(this);
            double range = (double)this.ais.activeRange * this.ais.activeRange;
            if (d0 < range) {
               this.noActionTime = 0;
            }
         }
      }
   }

   public void recreateFromPacket(ClientboundAddEntityPacket packet) {
      super.recreateFromPacket(packet);
      if (((IMixinClientboundAddEntityPacket)packet).getBuf().isReadable()) {
         this.readSpawnData(((IMixinClientboundAddEntityPacket)packet).getBuf());
      }
   }

   protected float getDamageAfterMagicAbsorb(DamageSource damageSource, float damageAmount) {
      if (damageSource.is(DamageTypeTags.BYPASSES_EFFECTS)) {
         return damageAmount;
      }

      if (this.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !damageSource.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
         int i = (this.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() + 1) * 5;
         int j = 25 - i;
         float f = damageAmount * j;
         float f1 = damageAmount;
         damageAmount = Math.max(f / 25.0F, 0.0F);
         float f2 = f1 - damageAmount;
         if (f2 > 0.0F && f2 < 3.4028235E37F) {
            ((DamageContainer)this.damageContainers.peek()).setReduction(Reduction.MOB_EFFECTS, f2);
            if (damageSource.getEntity() instanceof ServerPlayer) {
               ((ServerPlayer)damageSource.getEntity()).awardStat(Stats.DAMAGE_DEALT_RESISTED, Math.round(f2 * 10.0F));
            }
         }
      }

      return Math.max(damageAmount, 0.0F);
   }
}

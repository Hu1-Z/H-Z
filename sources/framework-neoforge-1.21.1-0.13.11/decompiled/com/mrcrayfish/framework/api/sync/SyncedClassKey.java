package com.mrcrayfish.framework.api.sync;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.ShoulderRidingEntity;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.MinecartCommandBlock;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.entity.vehicle.MinecartHopper;
import net.minecraft.world.entity.vehicle.MinecartSpawner;
import net.minecraft.world.entity.vehicle.MinecartTNT;

public record SyncedClassKey<E extends Entity>(Class<E> entityClass, ResourceLocation id) {
   public static final SyncedClassKey<AbstractArrow> ABSTRACT_ARROW = new SyncedClassKey(
      (Class<E>)AbstractArrow.class, ResourceLocation.withDefaultNamespace("abstract_arrow")
   );
   public static final SyncedClassKey<AbstractChestedHorse> ABSTRACT_CHESTED_HORSE = new SyncedClassKey(
      (Class<E>)AbstractChestedHorse.class, ResourceLocation.withDefaultNamespace("abstract_chested_horse")
   );
   public static final SyncedClassKey<AbstractFish> ABSTRACT_FISH = new SyncedClassKey(
      (Class<E>)AbstractFish.class, ResourceLocation.withDefaultNamespace("abstract_fish")
   );
   public static final SyncedClassKey<AbstractGolem> ABSTRACT_GOLEM = new SyncedClassKey(
      (Class<E>)AbstractGolem.class, ResourceLocation.withDefaultNamespace("abstract_golem")
   );
   public static final SyncedClassKey<AbstractHorse> ABSTRACT_HORSE = new SyncedClassKey(
      (Class<E>)AbstractHorse.class, ResourceLocation.withDefaultNamespace("abstract_horse")
   );
   public static final SyncedClassKey<AbstractHurtingProjectile> ABSTRACT_HURTING_PROJECTILE = new SyncedClassKey(
      (Class<E>)AbstractHurtingProjectile.class, ResourceLocation.withDefaultNamespace("abstract_hurting_projectile")
   );
   public static final SyncedClassKey<AbstractIllager> ABSTRACT_ILLAGER = new SyncedClassKey(
      (Class<E>)AbstractIllager.class, ResourceLocation.withDefaultNamespace("abstract_illager")
   );
   public static final SyncedClassKey<AbstractMinecart> ABSTRACT_MINECART = new SyncedClassKey(
      (Class<E>)AbstractMinecart.class, ResourceLocation.withDefaultNamespace("abstract_minecart")
   );
   public static final SyncedClassKey<AbstractMinecartContainer> ABSTRACT_MINECART_CONTAINER = new SyncedClassKey(
      (Class<E>)AbstractMinecartContainer.class, ResourceLocation.withDefaultNamespace("abstract_minecart_container")
   );
   public static final SyncedClassKey<AbstractPiglin> ABSTRACT_PIGLIN = new SyncedClassKey(
      (Class<E>)AbstractPiglin.class, ResourceLocation.withDefaultNamespace("abstract_piglin")
   );
   public static final SyncedClassKey<AbstractSchoolingFish> ABSTRACT_SCHOOLING_FISH = new SyncedClassKey(
      (Class<E>)AbstractSchoolingFish.class, ResourceLocation.withDefaultNamespace("abstract_schooling_fish")
   );
   public static final SyncedClassKey<AbstractSkeleton> ABSTRACT_SKELETON = new SyncedClassKey(
      (Class<E>)AbstractSkeleton.class, ResourceLocation.withDefaultNamespace("abstract_skeleton")
   );
   public static final SyncedClassKey<AbstractVillager> ABSTRACT_VILLAGER = new SyncedClassKey(
      (Class<E>)AbstractVillager.class, ResourceLocation.withDefaultNamespace("abstract_villager")
   );
   public static final SyncedClassKey<AgeableMob> AGEABLE_MOB = new SyncedClassKey(
      (Class<E>)AgeableMob.class, ResourceLocation.withDefaultNamespace("ageable_mob")
   );
   public static final SyncedClassKey<Allay> ALLAY = new SyncedClassKey((Class<E>)Allay.class, ResourceLocation.withDefaultNamespace("allay"));
   public static final SyncedClassKey<AmbientCreature> AMBIENT_CREATURE = new SyncedClassKey(
      (Class<E>)AmbientCreature.class, ResourceLocation.withDefaultNamespace("ambient_creature")
   );
   public static final SyncedClassKey<Animal> ANIMAL = new SyncedClassKey((Class<E>)Animal.class, ResourceLocation.withDefaultNamespace("animal"));
   public static final SyncedClassKey<AreaEffectCloud> AREA_EFFECT_CLOUD = new SyncedClassKey(
      (Class<E>)AreaEffectCloud.class, ResourceLocation.withDefaultNamespace("area_effect_cloud")
   );
   public static final SyncedClassKey<Armadillo> ARMADILLO = new SyncedClassKey((Class<E>)Armadillo.class, ResourceLocation.withDefaultNamespace("armadillo"));
   public static final SyncedClassKey<ArmorStand> ARMOR_STAND = new SyncedClassKey(
      (Class<E>)ArmorStand.class, ResourceLocation.withDefaultNamespace("armor_stand")
   );
   public static final SyncedClassKey<Arrow> ARROW = new SyncedClassKey((Class<E>)Arrow.class, ResourceLocation.withDefaultNamespace("arrow"));
   public static final SyncedClassKey<Axolotl> AXOLOTL = new SyncedClassKey((Class<E>)Axolotl.class, ResourceLocation.withDefaultNamespace("axolotl"));
   public static final SyncedClassKey<Bat> BAT = new SyncedClassKey((Class<E>)Bat.class, ResourceLocation.withDefaultNamespace("bat"));
   public static final SyncedClassKey<Bee> BEE = new SyncedClassKey((Class<E>)Bee.class, ResourceLocation.withDefaultNamespace("bee"));
   public static final SyncedClassKey<Blaze> BLAZE = new SyncedClassKey((Class<E>)Blaze.class, ResourceLocation.withDefaultNamespace("blaze"));
   public static final SyncedClassKey<BlockDisplay> BLOCK_DISPLAY = new SyncedClassKey(
      (Class<E>)BlockDisplay.class, ResourceLocation.withDefaultNamespace("block_display")
   );
   public static final SyncedClassKey<Boat> BOAT = new SyncedClassKey((Class<E>)Boat.class, ResourceLocation.withDefaultNamespace("boat"));
   public static final SyncedClassKey<Bogged> BOGGED = new SyncedClassKey((Class<E>)Bogged.class, ResourceLocation.withDefaultNamespace("bogged"));
   public static final SyncedClassKey<Breeze> BREEZE = new SyncedClassKey((Class<E>)Breeze.class, ResourceLocation.withDefaultNamespace("breeze"));
   public static final SyncedClassKey<BreezeWindCharge> BREEZE_WIND_CHARGE = new SyncedClassKey(
      (Class<E>)BreezeWindCharge.class, ResourceLocation.withDefaultNamespace("breeze_wind_charge")
   );
   public static final SyncedClassKey<Camel> CAMEL = new SyncedClassKey((Class<E>)Camel.class, ResourceLocation.withDefaultNamespace("camel"));
   public static final SyncedClassKey<Cat> CAT = new SyncedClassKey((Class<E>)Cat.class, ResourceLocation.withDefaultNamespace("cat"));
   public static final SyncedClassKey<CaveSpider> CAVE_SPIDER = new SyncedClassKey(
      (Class<E>)CaveSpider.class, ResourceLocation.withDefaultNamespace("cave_spider")
   );
   public static final SyncedClassKey<ChestBoat> CHEST_BOAT = new SyncedClassKey((Class<E>)ChestBoat.class, ResourceLocation.withDefaultNamespace("chest_boat"));
   public static final SyncedClassKey<Chicken> CHICKEN = new SyncedClassKey((Class<E>)Chicken.class, ResourceLocation.withDefaultNamespace("chicken"));
   public static final SyncedClassKey<Cod> COD = new SyncedClassKey((Class<E>)Cod.class, ResourceLocation.withDefaultNamespace("cod"));
   public static final SyncedClassKey<Cow> COW = new SyncedClassKey((Class<E>)Cow.class, ResourceLocation.withDefaultNamespace("cow"));
   public static final SyncedClassKey<Creeper> CREEPER = new SyncedClassKey((Class<E>)Creeper.class, ResourceLocation.withDefaultNamespace("creeper"));
   public static final SyncedClassKey<Dolphin> DOLPHIN = new SyncedClassKey((Class<E>)Dolphin.class, ResourceLocation.withDefaultNamespace("dolphin"));
   public static final SyncedClassKey<Donkey> DONKEY = new SyncedClassKey((Class<E>)Donkey.class, ResourceLocation.withDefaultNamespace("donkey"));
   public static final SyncedClassKey<DragonFireball> DRAGON_FIREBALL = new SyncedClassKey(
      (Class<E>)DragonFireball.class, ResourceLocation.withDefaultNamespace("dragon_fireball")
   );
   public static final SyncedClassKey<Drowned> DROWNED = new SyncedClassKey((Class<E>)Drowned.class, ResourceLocation.withDefaultNamespace("drowned"));
   public static final SyncedClassKey<ElderGuardian> ELDER_GUARDIAN = new SyncedClassKey(
      (Class<E>)ElderGuardian.class, ResourceLocation.withDefaultNamespace("elder_guardian")
   );
   public static final SyncedClassKey<EndCrystal> END_CRYSTAL = new SyncedClassKey(
      (Class<E>)EndCrystal.class, ResourceLocation.withDefaultNamespace("end_crystal")
   );
   public static final SyncedClassKey<EnderDragon> ENDER_DRAGON = new SyncedClassKey(
      (Class<E>)EnderDragon.class, ResourceLocation.withDefaultNamespace("ender_dragon")
   );
   public static final SyncedClassKey<EnderMan> ENDERMAN = new SyncedClassKey((Class<E>)EnderMan.class, ResourceLocation.withDefaultNamespace("enderman"));
   public static final SyncedClassKey<Endermite> ENDERMITE = new SyncedClassKey((Class<E>)Endermite.class, ResourceLocation.withDefaultNamespace("endermite"));
   public static final SyncedClassKey<Evoker> EVOKER = new SyncedClassKey((Class<E>)Evoker.class, ResourceLocation.withDefaultNamespace("evoker"));
   public static final SyncedClassKey<EvokerFangs> EVOKER_FANGS = new SyncedClassKey(
      (Class<E>)EvokerFangs.class, ResourceLocation.withDefaultNamespace("evoker_fangs")
   );
   public static final SyncedClassKey<ExperienceOrb> EXPERIENCE_ORB = new SyncedClassKey(
      (Class<E>)ExperienceOrb.class, ResourceLocation.withDefaultNamespace("experience_orb")
   );
   public static final SyncedClassKey<EyeOfEnder> EYE_OF_ENDER = new SyncedClassKey(
      (Class<E>)EyeOfEnder.class, ResourceLocation.withDefaultNamespace("eye_of_ender")
   );
   public static final SyncedClassKey<FallingBlockEntity> FALLING_BLOCK = new SyncedClassKey(
      (Class<E>)FallingBlockEntity.class, ResourceLocation.withDefaultNamespace("falling_block_entity")
   );
   public static final SyncedClassKey<Fireball> FIREBALL = new SyncedClassKey((Class<E>)Fireball.class, ResourceLocation.withDefaultNamespace("fireball"));
   public static final SyncedClassKey<FireworkRocketEntity> FIREWORK_ROCKET = new SyncedClassKey(
      (Class<E>)FireworkRocketEntity.class, ResourceLocation.withDefaultNamespace("firework_rocket_entity")
   );
   public static final SyncedClassKey<FishingHook> FISHING_HOOK = new SyncedClassKey(
      (Class<E>)FishingHook.class, ResourceLocation.withDefaultNamespace("fishing_hook")
   );
   public static final SyncedClassKey<FlyingMob> FLYING_MOB = new SyncedClassKey((Class<E>)FlyingMob.class, ResourceLocation.withDefaultNamespace("flying_mob"));
   public static final SyncedClassKey<Fox> FOX = new SyncedClassKey((Class<E>)Fox.class, ResourceLocation.withDefaultNamespace("fox"));
   public static final SyncedClassKey<Frog> FROG = new SyncedClassKey((Class<E>)Frog.class, ResourceLocation.withDefaultNamespace("frog"));
   public static final SyncedClassKey<Ghast> GHAST = new SyncedClassKey((Class<E>)Ghast.class, ResourceLocation.withDefaultNamespace("ghast"));
   public static final SyncedClassKey<Giant> GIANT = new SyncedClassKey((Class<E>)Giant.class, ResourceLocation.withDefaultNamespace("giant"));
   public static final SyncedClassKey<GlowItemFrame> GLOW_ITEM_FRAME = new SyncedClassKey(
      (Class<E>)GlowItemFrame.class, ResourceLocation.withDefaultNamespace("glow_item_frame")
   );
   public static final SyncedClassKey<GlowSquid> GLOW_SQUID = new SyncedClassKey((Class<E>)GlowSquid.class, ResourceLocation.withDefaultNamespace("glow_squid"));
   public static final SyncedClassKey<Goat> GOAT = new SyncedClassKey((Class<E>)Goat.class, ResourceLocation.withDefaultNamespace("goat"));
   public static final SyncedClassKey<Guardian> GUARDIAN = new SyncedClassKey((Class<E>)Guardian.class, ResourceLocation.withDefaultNamespace("guardian"));
   public static final SyncedClassKey<HangingEntity> HANGING_ENTITY = new SyncedClassKey(
      (Class<E>)HangingEntity.class, ResourceLocation.withDefaultNamespace("hanging_entity")
   );
   public static final SyncedClassKey<Hoglin> HOGLIN = new SyncedClassKey((Class<E>)Hoglin.class, ResourceLocation.withDefaultNamespace("hoglin"));
   public static final SyncedClassKey<Horse> HORSE = new SyncedClassKey((Class<E>)Horse.class, ResourceLocation.withDefaultNamespace("horse"));
   public static final SyncedClassKey<Husk> HUSK = new SyncedClassKey((Class<E>)Husk.class, ResourceLocation.withDefaultNamespace("husk"));
   public static final SyncedClassKey<Illusioner> ILLUSIONER = new SyncedClassKey(
      (Class<E>)Illusioner.class, ResourceLocation.withDefaultNamespace("illusioner")
   );
   public static final SyncedClassKey<Interaction> INTERACTION = new SyncedClassKey(
      (Class<E>)Interaction.class, ResourceLocation.withDefaultNamespace("interaction")
   );
   public static final SyncedClassKey<IronGolem> IRON_GOLEM = new SyncedClassKey((Class<E>)IronGolem.class, ResourceLocation.withDefaultNamespace("iron_golem"));
   public static final SyncedClassKey<ItemEntity> ITEM = new SyncedClassKey((Class<E>)ItemEntity.class, ResourceLocation.withDefaultNamespace("item"));
   public static final SyncedClassKey<ItemDisplay> ITEM_DISPLAY = new SyncedClassKey(
      (Class<E>)ItemDisplay.class, ResourceLocation.withDefaultNamespace("item_display")
   );
   public static final SyncedClassKey<ItemFrame> ITEM_FRAME = new SyncedClassKey((Class<E>)ItemFrame.class, ResourceLocation.withDefaultNamespace("item_frame"));
   public static final SyncedClassKey<LargeFireball> LARGE_FIREBALL = new SyncedClassKey(
      (Class<E>)LargeFireball.class, ResourceLocation.withDefaultNamespace("large_fireball")
   );
   public static final SyncedClassKey<LeashFenceKnotEntity> LEASH_FENCE_KNOT = new SyncedClassKey(
      (Class<E>)LeashFenceKnotEntity.class, ResourceLocation.withDefaultNamespace("leash_fence_knot_entity")
   );
   public static final SyncedClassKey<LightningBolt> LIGHTNING_BOLT = new SyncedClassKey(
      (Class<E>)LightningBolt.class, ResourceLocation.withDefaultNamespace("lightning_bolt")
   );
   public static final SyncedClassKey<LivingEntity> LIVING_ENTITY = new SyncedClassKey(
      (Class<E>)LivingEntity.class, ResourceLocation.withDefaultNamespace("living_entity")
   );
   public static final SyncedClassKey<Llama> LLAMA = new SyncedClassKey((Class<E>)Llama.class, ResourceLocation.withDefaultNamespace("llama"));
   public static final SyncedClassKey<LlamaSpit> LLAMA_SPIT = new SyncedClassKey((Class<E>)LlamaSpit.class, ResourceLocation.withDefaultNamespace("llama_spit"));
   public static final SyncedClassKey<MagmaCube> MAGMA_CUBE = new SyncedClassKey((Class<E>)MagmaCube.class, ResourceLocation.withDefaultNamespace("magma_cube"));
   public static final SyncedClassKey<Marker> MARKER = new SyncedClassKey((Class<E>)Marker.class, ResourceLocation.withDefaultNamespace("marker"));
   public static final SyncedClassKey<Minecart> MINECART = new SyncedClassKey((Class<E>)Minecart.class, ResourceLocation.withDefaultNamespace("minecart"));
   public static final SyncedClassKey<MinecartChest> MINECART_CHEST = new SyncedClassKey(
      (Class<E>)MinecartChest.class, ResourceLocation.withDefaultNamespace("minecart_chest")
   );
   public static final SyncedClassKey<MinecartCommandBlock> MINECART_COMMAND_BLOCK = new SyncedClassKey(
      (Class<E>)MinecartCommandBlock.class, ResourceLocation.withDefaultNamespace("minecart_command_block")
   );
   public static final SyncedClassKey<MinecartFurnace> MINECART_FURNACE = new SyncedClassKey(
      (Class<E>)MinecartFurnace.class, ResourceLocation.withDefaultNamespace("minecart_furnace")
   );
   public static final SyncedClassKey<MinecartHopper> MINECART_HOPPER = new SyncedClassKey(
      (Class<E>)MinecartHopper.class, ResourceLocation.withDefaultNamespace("minecart_hopper")
   );
   public static final SyncedClassKey<MinecartSpawner> MINECART_SPAWNER = new SyncedClassKey(
      (Class<E>)MinecartSpawner.class, ResourceLocation.withDefaultNamespace("minecart_spawner")
   );
   public static final SyncedClassKey<MinecartTNT> MINECART_TNT = new SyncedClassKey(
      (Class<E>)MinecartTNT.class, ResourceLocation.withDefaultNamespace("minecart_tnt")
   );
   public static final SyncedClassKey<Mob> MOB = new SyncedClassKey((Class<E>)Mob.class, ResourceLocation.withDefaultNamespace("mob"));
   public static final SyncedClassKey<Monster> MONSTER = new SyncedClassKey((Class<E>)Monster.class, ResourceLocation.withDefaultNamespace("monster"));
   public static final SyncedClassKey<Mule> MULE = new SyncedClassKey((Class<E>)Mule.class, ResourceLocation.withDefaultNamespace("mule"));
   public static final SyncedClassKey<MushroomCow> MUSHROOM_COW = new SyncedClassKey(
      (Class<E>)MushroomCow.class, ResourceLocation.withDefaultNamespace("mushroom_cow")
   );
   public static final SyncedClassKey<Ocelot> OCELOT = new SyncedClassKey((Class<E>)Ocelot.class, ResourceLocation.withDefaultNamespace("ocelot"));
   public static final SyncedClassKey<OminousItemSpawner> OMINOUS_ITEM_SPAWNER = new SyncedClassKey(
      (Class<E>)OminousItemSpawner.class, ResourceLocation.withDefaultNamespace("ominous_item_spawner")
   );
   public static final SyncedClassKey<Painting> PAINTING = new SyncedClassKey((Class<E>)Painting.class, ResourceLocation.withDefaultNamespace("painting"));
   public static final SyncedClassKey<Panda> PANDA = new SyncedClassKey((Class<E>)Panda.class, ResourceLocation.withDefaultNamespace("panda"));
   public static final SyncedClassKey<Parrot> PARROT = new SyncedClassKey((Class<E>)Parrot.class, ResourceLocation.withDefaultNamespace("parrot"));
   public static final SyncedClassKey<PathfinderMob> PATHFINDER_MOB = new SyncedClassKey(
      (Class<E>)PathfinderMob.class, ResourceLocation.withDefaultNamespace("pathfinder_mob")
   );
   public static final SyncedClassKey<PatrollingMonster> PATROLLING_MONSTER = new SyncedClassKey(
      (Class<E>)PatrollingMonster.class, ResourceLocation.withDefaultNamespace("patrolling_monster")
   );
   public static final SyncedClassKey<Phantom> PHANTOM = new SyncedClassKey((Class<E>)Phantom.class, ResourceLocation.withDefaultNamespace("phantom"));
   public static final SyncedClassKey<Pig> PIG = new SyncedClassKey((Class<E>)Pig.class, ResourceLocation.withDefaultNamespace("pig"));
   public static final SyncedClassKey<Piglin> PIGLIN = new SyncedClassKey((Class<E>)Piglin.class, ResourceLocation.withDefaultNamespace("piglin"));
   public static final SyncedClassKey<PiglinBrute> PIGLIN_BRUTE = new SyncedClassKey(
      (Class<E>)PiglinBrute.class, ResourceLocation.withDefaultNamespace("piglin_brute")
   );
   public static final SyncedClassKey<Pillager> PILLAGER = new SyncedClassKey((Class<E>)Pillager.class, ResourceLocation.withDefaultNamespace("pillager"));
   public static final SyncedClassKey<Player> PLAYER = new SyncedClassKey((Class<E>)Player.class, ResourceLocation.withDefaultNamespace("player"));
   public static final SyncedClassKey<PolarBear> POLAR_BEAR = new SyncedClassKey((Class<E>)PolarBear.class, ResourceLocation.withDefaultNamespace("polar_bear"));
   public static final SyncedClassKey<PrimedTnt> PRIMED_TNT = new SyncedClassKey((Class<E>)PrimedTnt.class, ResourceLocation.withDefaultNamespace("primed_tnt"));
   public static final SyncedClassKey<Projectile> PROJECTILE = new SyncedClassKey(
      (Class<E>)Projectile.class, ResourceLocation.withDefaultNamespace("projectile")
   );
   public static final SyncedClassKey<Pufferfish> PUFFERFISH = new SyncedClassKey(
      (Class<E>)Pufferfish.class, ResourceLocation.withDefaultNamespace("puffer_fish")
   );
   public static final SyncedClassKey<Rabbit> RABBIT = new SyncedClassKey((Class<E>)Rabbit.class, ResourceLocation.withDefaultNamespace("rabbit"));
   public static final SyncedClassKey<Raider> RAIDER = new SyncedClassKey((Class<E>)Raider.class, ResourceLocation.withDefaultNamespace("raider"));
   public static final SyncedClassKey<Ravager> RAVAGER = new SyncedClassKey((Class<E>)Ravager.class, ResourceLocation.withDefaultNamespace("ravager"));
   public static final SyncedClassKey<Salmon> SALMON = new SyncedClassKey((Class<E>)Salmon.class, ResourceLocation.withDefaultNamespace("salmon"));
   public static final SyncedClassKey<Sheep> SHEEP = new SyncedClassKey((Class<E>)Sheep.class, ResourceLocation.withDefaultNamespace("sheep"));
   public static final SyncedClassKey<ShoulderRidingEntity> SHOULDER_RIDING_ENTITY = new SyncedClassKey(
      (Class<E>)ShoulderRidingEntity.class, ResourceLocation.withDefaultNamespace("shoulder_riding_entity")
   );
   public static final SyncedClassKey<Shulker> SHULKER = new SyncedClassKey((Class<E>)Shulker.class, ResourceLocation.withDefaultNamespace("shulker"));
   public static final SyncedClassKey<ShulkerBullet> SHULKER_BULLET = new SyncedClassKey(
      (Class<E>)ShulkerBullet.class, ResourceLocation.withDefaultNamespace("shulker_bullet")
   );
   public static final SyncedClassKey<Silverfish> SILVERFISH = new SyncedClassKey(
      (Class<E>)Silverfish.class, ResourceLocation.withDefaultNamespace("silverfish")
   );
   public static final SyncedClassKey<Skeleton> SKELETON = new SyncedClassKey((Class<E>)Skeleton.class, ResourceLocation.withDefaultNamespace("skeleton"));
   public static final SyncedClassKey<SkeletonHorse> SKELETON_HORSE = new SyncedClassKey(
      (Class<E>)SkeletonHorse.class, ResourceLocation.withDefaultNamespace("skeleton_horse")
   );
   public static final SyncedClassKey<Slime> SLIME = new SyncedClassKey((Class<E>)Slime.class, ResourceLocation.withDefaultNamespace("slime"));
   public static final SyncedClassKey<SmallFireball> SMALL_FIREBALL = new SyncedClassKey(
      (Class<E>)SmallFireball.class, ResourceLocation.withDefaultNamespace("small_fireball")
   );
   public static final SyncedClassKey<Sniffer> SNIFFER = new SyncedClassKey((Class<E>)Sniffer.class, ResourceLocation.withDefaultNamespace("sniffer"));
   public static final SyncedClassKey<SnowGolem> SNOW_GOLEM = new SyncedClassKey((Class<E>)SnowGolem.class, ResourceLocation.withDefaultNamespace("snow_golem"));
   public static final SyncedClassKey<Snowball> SNOWBALL = new SyncedClassKey((Class<E>)Snowball.class, ResourceLocation.withDefaultNamespace("snowball"));
   public static final SyncedClassKey<SpectralArrow> SPECTRAL_ARROW = new SyncedClassKey(
      (Class<E>)SpectralArrow.class, ResourceLocation.withDefaultNamespace("spectral_arrow")
   );
   public static final SyncedClassKey<SpellcasterIllager> SPELLCASTER_ILLAGER = new SyncedClassKey(
      (Class<E>)SpellcasterIllager.class, ResourceLocation.withDefaultNamespace("spellcaster_illager")
   );
   public static final SyncedClassKey<Spider> SPIDER = new SyncedClassKey((Class<E>)Spider.class, ResourceLocation.withDefaultNamespace("spider"));
   public static final SyncedClassKey<Squid> SQUID = new SyncedClassKey((Class<E>)Squid.class, ResourceLocation.withDefaultNamespace("squid"));
   public static final SyncedClassKey<Stray> STRAY = new SyncedClassKey((Class<E>)Stray.class, ResourceLocation.withDefaultNamespace("stray"));
   public static final SyncedClassKey<Strider> STRIDER = new SyncedClassKey((Class<E>)Strider.class, ResourceLocation.withDefaultNamespace("strider"));
   public static final SyncedClassKey<TamableAnimal> TAMABLE_ANIMAL = new SyncedClassKey(
      (Class<E>)TamableAnimal.class, ResourceLocation.withDefaultNamespace("tamable_animal")
   );
   public static final SyncedClassKey<Tadpole> TADPOLE = new SyncedClassKey((Class<E>)Tadpole.class, ResourceLocation.withDefaultNamespace("tadpole"));
   public static final SyncedClassKey<TextDisplay> TEXT_DISPLAY = new SyncedClassKey(
      (Class<E>)TextDisplay.class, ResourceLocation.withDefaultNamespace("text_display")
   );
   public static final SyncedClassKey<ThrowableItemProjectile> THROWABLE_ITEM_PROJECTILE = new SyncedClassKey(
      (Class<E>)ThrowableItemProjectile.class, ResourceLocation.withDefaultNamespace("throwable_item_projectile")
   );
   public static final SyncedClassKey<ThrowableProjectile> THROWABLE_PROJECTILE = new SyncedClassKey(
      (Class<E>)ThrowableProjectile.class, ResourceLocation.withDefaultNamespace("throwable_projectile")
   );
   public static final SyncedClassKey<ThrownEgg> THROWN_EGG = new SyncedClassKey((Class<E>)ThrownEgg.class, ResourceLocation.withDefaultNamespace("thrown_egg"));
   public static final SyncedClassKey<ThrownEnderpearl> THROWN_ENDERPEARL = new SyncedClassKey(
      (Class<E>)ThrownEnderpearl.class, ResourceLocation.withDefaultNamespace("thrown_enderpearl")
   );
   public static final SyncedClassKey<ThrownExperienceBottle> THROWN_EXPERIENCE_BOTTLE = new SyncedClassKey(
      (Class<E>)ThrownExperienceBottle.class, ResourceLocation.withDefaultNamespace("thrown_experience_bottle")
   );
   public static final SyncedClassKey<ThrownPotion> THROWN_POTION = new SyncedClassKey(
      (Class<E>)ThrownPotion.class, ResourceLocation.withDefaultNamespace("thrown_potion")
   );
   public static final SyncedClassKey<ThrownTrident> THROWN_TRIDENT = new SyncedClassKey(
      (Class<E>)ThrownTrident.class, ResourceLocation.withDefaultNamespace("thrown_trident")
   );
   public static final SyncedClassKey<TraderLlama> TRADER_LLAMA = new SyncedClassKey(
      (Class<E>)TraderLlama.class, ResourceLocation.withDefaultNamespace("trader_llama")
   );
   public static final SyncedClassKey<TropicalFish> TROPICAL_FISH = new SyncedClassKey(
      (Class<E>)TropicalFish.class, ResourceLocation.withDefaultNamespace("tropical_fish")
   );
   public static final SyncedClassKey<Turtle> TURTLE = new SyncedClassKey((Class<E>)Turtle.class, ResourceLocation.withDefaultNamespace("turtle"));
   public static final SyncedClassKey<Vex> VEX = new SyncedClassKey((Class<E>)Vex.class, ResourceLocation.withDefaultNamespace("vex"));
   public static final SyncedClassKey<Villager> VILLAGER = new SyncedClassKey((Class<E>)Villager.class, ResourceLocation.withDefaultNamespace("villager"));
   public static final SyncedClassKey<Vindicator> VINDICATOR = new SyncedClassKey(
      (Class<E>)Vindicator.class, ResourceLocation.withDefaultNamespace("vindicator")
   );
   public static final SyncedClassKey<WanderingTrader> WANDERING_TRADER = new SyncedClassKey(
      (Class<E>)WanderingTrader.class, ResourceLocation.withDefaultNamespace("wandering_trader")
   );
   public static final SyncedClassKey<WaterAnimal> WATER_ANIMAL = new SyncedClassKey(
      (Class<E>)WaterAnimal.class, ResourceLocation.withDefaultNamespace("water_animal")
   );
   public static final SyncedClassKey<Warden> WARDEN = new SyncedClassKey((Class<E>)Warden.class, ResourceLocation.withDefaultNamespace("warden"));
   public static final SyncedClassKey<Witch> WITCH = new SyncedClassKey((Class<E>)Witch.class, ResourceLocation.withDefaultNamespace("witch"));
   public static final SyncedClassKey<WitherBoss> WITHER_BOSS = new SyncedClassKey(
      (Class<E>)WitherBoss.class, ResourceLocation.withDefaultNamespace("wither_boss")
   );
   public static final SyncedClassKey<WitherSkeleton> WITHER_SKELETON = new SyncedClassKey(
      (Class<E>)WitherSkeleton.class, ResourceLocation.withDefaultNamespace("wither_skeleton")
   );
   public static final SyncedClassKey<WitherSkull> WITHER_SKULL = new SyncedClassKey(
      (Class<E>)WitherSkull.class, ResourceLocation.withDefaultNamespace("wither_skull")
   );
   public static final SyncedClassKey<Wolf> WOLF = new SyncedClassKey((Class<E>)Wolf.class, ResourceLocation.withDefaultNamespace("wolf"));
   public static final SyncedClassKey<Zoglin> ZOGLIN = new SyncedClassKey((Class<E>)Zoglin.class, ResourceLocation.withDefaultNamespace("zoglin"));
   public static final SyncedClassKey<Zombie> ZOMBIE = new SyncedClassKey((Class<E>)Zombie.class, ResourceLocation.withDefaultNamespace("zombie"));
   public static final SyncedClassKey<ZombieHorse> ZOMBIE_HORSE = new SyncedClassKey(
      (Class<E>)ZombieHorse.class, ResourceLocation.withDefaultNamespace("zombie_horse")
   );
   public static final SyncedClassKey<ZombieVillager> ZOMBIE_VILLAGER = new SyncedClassKey(
      (Class<E>)ZombieVillager.class, ResourceLocation.withDefaultNamespace("zombie_villager")
   );
   public static final SyncedClassKey<ZombifiedPiglin> ZOMBIFIED_PIGLIN = new SyncedClassKey(
      (Class<E>)ZombifiedPiglin.class, ResourceLocation.withDefaultNamespace("zombified_piglin")
   );

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         SyncedClassKey<?> that = (SyncedClassKey<?>)o;
         return this.entityClass.getName().equals(that.entityClass.getName());
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.entityClass.getName().hashCode();
   }
}

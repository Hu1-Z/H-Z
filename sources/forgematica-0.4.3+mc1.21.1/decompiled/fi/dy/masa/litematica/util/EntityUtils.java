package fi.dy.masa.litematica.util;

import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.mixin.entity.IMixinEntity;
import fi.dy.masa.litematica.mixin.world.IMixinWorld;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.ApiStatus.Experimental;

public class EntityUtils {
   public static final Predicate<Entity> NOT_PLAYER = entity -> !(entity instanceof Player);
   private static boolean entityDebugRandom;
   private static boolean entityDebugRandom2;

   public static boolean isCreativeMode(Player player) {
      return player.getAbilities().instabuild;
   }

   public static boolean hasToolItem(LivingEntity entity) {
      return hasToolItemInHand(entity, InteractionHand.MAIN_HAND) || hasToolItemInHand(entity, InteractionHand.OFF_HAND);
   }

   public static boolean hasToolItemInHand(LivingEntity entity, InteractionHand hand) {
      if (DataManager.getInstance().hasToolItemComponents()) {
         ItemStack toolItem = DataManager.getInstance().getToolItemComponents();
         ItemStack stackHand = entity.getItemInHand(hand);
         return toolItem != null ? fi.dy.masa.malilib.util.InventoryUtils.areStacksAndNbtEqual(toolItem, stackHand) : false;
      }

      ItemStack toolItem = DataManager.getToolItem();
      if (toolItem.isEmpty()) {
         return entity.getMainHandItem().isEmpty();
      }

      ItemStack stackHand = entity.getItemInHand(hand);
      return fi.dy.masa.malilib.util.InventoryUtils.areStacksEqualIgnoreNbt(toolItem, stackHand);
   }

   @Nullable
   public static InteractionHand getUsedHandForItem(Player player, ItemStack stack) {
      InteractionHand hand = null;
      if (fi.dy.masa.malilib.util.InventoryUtils.areStacksEqualIgnoreNbt(player.getMainHandItem(), stack)) {
         hand = InteractionHand.MAIN_HAND;
      } else if (player.getMainHandItem().isEmpty() && fi.dy.masa.malilib.util.InventoryUtils.areStacksEqualIgnoreNbt(player.getOffhandItem(), stack)) {
         hand = InteractionHand.OFF_HAND;
      }

      return hand;
   }

   public static boolean areStacksEqualIgnoreDurability(ItemStack stack1, ItemStack stack2) {
      return fi.dy.masa.malilib.util.InventoryUtils.areStacksEqualIgnoreDurability(stack1, stack2);
   }

   public static Direction getHorizontalLookingDirection(Entity entity) {
      return Direction.fromYRot(entity.getYRot());
   }

   public static Direction getVerticalLookingDirection(Entity entity) {
      return entity.getXRot() > 0.0F ? Direction.DOWN : Direction.UP;
   }

   public static Direction getClosestLookingDirection(Entity entity) {
      if (entity.getXRot() > 60.0F) {
         return Direction.DOWN;
      } else {
         return -entity.getXRot() > 60.0F ? Direction.UP : getHorizontalLookingDirection(entity);
      }
   }

   @Nullable
   public static <T extends Entity> T findEntityByUUID(List<T> list, UUID uuid) {
      if (uuid == null) {
         return null;
      }

      for (T entity : list) {
         if (entity.getUUID().equals(uuid)) {
            return entity;
         }
      }

      return null;
   }

   public static void initEntityUtils() {
      RandomSource rand = RandomSource.create();
      entityDebugRandom = rand.nextBoolean();
      entityDebugRandom2 = rand.nextBoolean();
   }

   public static Pair<String, String> getEntityDebug() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && entityDebugRandom) {
         String name = mc.player.getGameProfile().getName().toLowerCase();
         switch (name) {
            case "sakuraryoko":
               return Pair.of("Sakuramatica", "The Sakura Goddess Herself.");
            case "docm77":
               return Pair.of("Goatmatica", "Grind. Optimize. Automate. Thrive.");
            case "xisuma":
            case "xisumavoid":
               return entityDebugRandom2
                  ? Pair.of("Xisumatica", "Chief architect & humble leader.")
                  : Pair.of("Xisumatica", "Check out Soulside Eclipse on Spotify.");
            case "renthedog":
            case "rendog":
               return entityDebugRandom2 ? Pair.of("Dogmatica", "Gigacorps' most famous employee.") : Pair.of("Renmatica", "Docm77's single ladies' favorite.");
            case "geminitay":
               return entityDebugRandom2 ? Pair.of("Slaymatica", "God's favorite Princess.") : Pair.of("Slaymatica", "Hermitcraft's chief remover of heads.");
            case "pearlescentmoon":
               return entityDebugRandom2 ? Pair.of("Pearlmatica", "The queen of aussie ping.") : Pair.of("", "");
            case "falsesymmetry":
               return entityDebugRandom2 ? Pair.of("Queenmatica", "The Queen of Hearts, Heads, and Body Parts.") : Pair.of("", "");
            case "tango":
               return entityDebugRandom2 ? Pair.of("Tangomatica", "The Dungeon Master.") : Pair.of("Tangomatica", "Master of the thingificator.");
            case "etho":
            case "ethoslab":
               return entityDebugRandom2 ? Pair.of("Slabmatica", "The Canadian legend.") : Pair.of("", "");
            case "ijevin":
               return entityDebugRandom2 ? Pair.of("iJevinatica", "iJevin's favorite mod suite (thank you!)") : Pair.of("", "");
            case "cubfan135":
               return entityDebugRandom2 ? Pair.of("Cubmatica", "Ladies and gentlemen; Beautiful, absolutely beautiful.") : Pair.of("", "");
            case "smajor1995":
               return entityDebugRandom2 ? Pair.of("Scottmatica", "The most friendly and soothing voice in the game.") : Pair.of("", "");
            case "shubbleyt":
               return entityDebugRandom2 ? Pair.of("Starmatica", "Red Mushroom blocks are soo underrated.") : Pair.of("", "");
            case "goodtimewithscar":
               return entityDebugRandom2 ? Pair.of("Scarmatica", "The Ore Snatcher.") : Pair.of("Scarmatica", "Architect of the whimsy.");
            case "joehillssays":
            case "joehillstsd":
               return entityDebugRandom2 ? Pair.of("Joematica", "One of the True Hermits.") : Pair.of("Hillsmatica", "Howdy y'all from Nashville, TN!");
            default:
               return Pair.of("", "");
         }
      } else {
         return Pair.of("", "");
      }
   }

   @Nullable
   public static String getEntityId(Entity entity) {
      EntityType<?> entitytype = entity.getType();
      ResourceLocation resourcelocation = EntityType.getKey(entitytype);
      return entitytype.canSerialize() && resourcelocation != null ? resourcelocation.toString() : null;
   }

   @Nullable
   private static Entity createEntityFromNBTSingle(CompoundTag nbt, Level world) {
      try {
         Optional<Entity> optional = EntityType.create(nbt, world);
         if (optional.isPresent()) {
            Entity entity = optional.get();
            entity.setUUID(UUID.randomUUID());
            return entity;
         }
      } catch (Exception err) {
         Litematica.LOGGER.error("createEntityFromNBTSingle: Exception; {}", err.getLocalizedMessage());
      }

      return null;
   }

   @Nullable
   public static Entity createEntityAndPassengersFromNBT(CompoundTag nbt, Level world) {
      Entity entity = createEntityFromNBTSingle(nbt, world);
      if (entity == null) {
         return null;
      }

      if (nbt.contains("Passengers", 9)) {
         ListTag taglist = nbt.getList("Passengers", 10);

         for (int i = 0; i < taglist.size(); i++) {
            Entity passenger = createEntityAndPassengersFromNBT(taglist.getCompound(i), world);
            if (passenger != null) {
               passenger.startRiding(entity, true);
            }
         }
      }

      return entity;
   }

   public static void spawnEntityAndPassengersInWorld(Entity entity, Level world) {
      if (world.addFreshEntity(entity) && entity.isVehicle()) {
         for (Entity passenger : entity.getPassengers()) {
            Vec3 adjPos = entity.getPassengerRidingPosition(passenger);
            passenger.moveTo(adjPos.x(), adjPos.y(), adjPos.z(), passenger.getYRot(), passenger.getXRot());
            setEntityRotations(passenger, passenger.getYRot(), passenger.getXRot());
            spawnEntityAndPassengersInWorld(passenger, world);
            entity.positionRider(passenger);
         }
      }
   }

   public static void setEntityRotations(Entity entity, float yaw, float pitch) {
      entity.setYRot(yaw);
      entity.yRotO = yaw;
      entity.setXRot(pitch);
      entity.xRotO = pitch;
      if (entity instanceof LivingEntity livingBase) {
         livingBase.yHeadRot = yaw;
         livingBase.yBodyRot = yaw;
         livingBase.yHeadRotO = yaw;
         livingBase.yBodyRotO = yaw;
      }
   }

   public static List<Entity> getEntitiesWithinSubRegion(
      Level world, BlockPos origin, BlockPos regionPos, BlockPos regionSize, SchematicPlacement schematicPlacement, SubRegionPlacement placement
   ) {
      BlockPos regionPosRelTransformed = PositionUtils.getTransformedBlockPos(regionPos, schematicPlacement.getMirror(), schematicPlacement.getRotation());
      BlockPos posEndAbs = PositionUtils.getTransformedPlacementPosition(regionSize.offset(-1, -1, -1), schematicPlacement, placement)
         .offset(regionPosRelTransformed)
         .offset(origin);
      BlockPos regionPosAbs = regionPosRelTransformed.offset(origin);
      AABB bb = PositionUtils.createEnclosingAABB(regionPosAbs, posEndAbs);
      return world.getEntities(null, bb, NOT_PLAYER);
   }

   public static boolean shouldPickBlock(Player player) {
      return Configs.Generic.PICK_BLOCK_ENABLED.getBooleanValue()
         && (!Configs.Generic.TOOL_ITEM_ENABLED.getBooleanValue() || !hasToolItem(player))
         && Configs.Visuals.ENABLE_RENDERING.getBooleanValue()
         && Configs.Visuals.ENABLE_SCHEMATIC_RENDERING.getBooleanValue();
   }

   @Deprecated
   public static void loadNbtIntoEntity(Entity entity, CompoundTag nbt) {
      entity.fallDistance = nbt.getFloat("FallDistance");
      entity.setRemainingFireTicks(nbt.getShort("Fire"));
      if (nbt.contains("Air")) {
         entity.setAirSupply(nbt.getShort("Air"));
      }

      entity.setOnGround(nbt.getBoolean("OnGround"));
      entity.setInvulnerable(nbt.getBoolean("Invulnerable"));
      entity.setPortalCooldown(nbt.getInt("PortalCooldown"));
      if (nbt.hasUUID("UUID")) {
         entity.setUUID(nbt.getUUID("UUID"));
      }

      if (nbt.contains("CustomName", 8)) {
         String string = nbt.getString("CustomName");
         entity.setCustomName(Serializer.fromJson(string, entity.registryAccess()));
      }

      entity.setCustomNameVisible(nbt.getBoolean("CustomNameVisible"));
      entity.setSilent(nbt.getBoolean("Silent"));
      entity.setNoGravity(nbt.getBoolean("NoGravity"));
      entity.setGlowingTag(nbt.getBoolean("Glowing"));
      entity.setTicksFrozen(nbt.getInt("TicksFrozen"));
      if (nbt.contains("Tags", 9)) {
         entity.getTags().clear();
         ListTag nbtList4 = nbt.getList("Tags", 8);
         int max = Math.min(nbtList4.size(), 1024);

         for (int i = 0; i < max; i++) {
            entity.getTags().add(nbtList4.getString(i));
         }
      }

      if (entity instanceof Leashable) {
         readLeashableEntityCustomData(entity, nbt);
      } else {
         ((IMixinEntity)entity).litematica_readCustomDataFromNbt(nbt);
      }
   }

   @Deprecated
   private static void readLeashableEntityCustomData(Entity entity, CompoundTag nbt) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         assert entity instanceof Leashable;
         Leashable leashable = (Leashable)entity;
         ((IMixinEntity)entity).litematica_readCustomDataFromNbt(nbt);
         if (leashable.getLeashData() != null && leashable.getLeashData().delayedLeashInfo != null) {
            leashable.getLeashData()
               .delayedLeashInfo
               .ifLeft(uuid -> leashable.setLeashedTo((Entity)((IMixinWorld)mc.level).litematica_getEntityLookup().get(uuid), false))
               .ifRight(pos -> leashable.setLeashedTo(LeashFenceKnotEntity.getOrCreateKnot(mc.level, pos), false));
         }
      }
   }

   @Experimental
   public static boolean setFakedSneakingState(boolean sneaking) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && player.isShiftKeyDown() != sneaking) {
         player.setShiftKeyDown(sneaking);
         return true;
      } else {
         return false;
      }
   }

   @Nullable
   @Experimental
   public static InteractionHand getUsedHandForItem(LivingEntity entity, ItemStack stack, boolean lenient) {
      InteractionHand hand = null;
      InteractionHand tmpHand = entity.getMainHandItem().isEmpty() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
      ItemStack handStack = entity.getItemInHand(tmpHand);
      if (lenient && fi.dy.masa.malilib.util.InventoryUtils.areStacksEqualIgnoreDurability(handStack, stack)
         || !lenient && fi.dy.masa.malilib.util.InventoryUtils.areStacksEqual(handStack, stack)) {
         hand = tmpHand;
      }

      return hand;
   }

   public static ListTag updatePassengersToRelativeRegionPos(ListTag passengers, BlockPos relPos) {
      ListTag newList = new ListTag();

      for (int i = 0; i < passengers.size(); i++) {
         CompoundTag entry = passengers.getCompound(i);
         if (!entry.isEmpty()) {
            if (entry.contains("Pos")) {
               Vec3 pos = fi.dy.masa.malilib.util.nbt.NbtUtils.readVec3dFromListTag(entry);
               Vec3 adjPos = new Vec3(pos.x() - relPos.getX(), pos.y() - relPos.getY(), pos.z() - relPos.getZ());
               fi.dy.masa.malilib.util.nbt.NbtUtils.writeVec3dToListTag(adjPos, entry);
               newList.add(entry);
            } else {
               newList.add(entry);
            }
         }
      }

      return newList;
   }
}

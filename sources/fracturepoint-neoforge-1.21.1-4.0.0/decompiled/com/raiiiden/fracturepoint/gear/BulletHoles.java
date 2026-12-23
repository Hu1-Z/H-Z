package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.GearCategory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid = "fracturepoint")
public final class BulletHoles {
   public static final String KEY = "fp_bullet_holes";
   public static final int MAX = 24;
   private static final float PLAYER_SCALE = 0.9375F;
   private static final double CROUCH_DROP = 0.125;
   private static final Map<LivingEntity, Integer> LAST = new WeakHashMap<>();

   private BulletHoles() {
   }

   public static List<BulletHoles.Hit> read(ItemStack stack) {
      CompoundTag tag = StackData.tag(stack);
      if (tag != null && tag.contains("fp_bullet_holes", 9)) {
         ListTag list = tag.getList("fp_bullet_holes", 10);
         List<BulletHoles.Hit> out = new ArrayList<>(list.size());

         for (int i = 0; i < list.size(); i++) {
            CompoundTag h = list.getCompound(i);
            byte flags = h.getByte("f");
            out.add(
               new BulletHoles.Hit(
                  h.getFloat("x"),
                  h.getFloat("y"),
                  h.getFloat("z"),
                  h.getFloat("dx"),
                  h.getFloat("dy"),
                  h.getFloat("dz"),
                  h.getFloat("hy"),
                  h.getFloat("hp"),
                  (flags & 1) != 0,
                  (flags & 2) != 0,
                  (flags & 4) != 0,
                  h.getInt("s")
               )
            );
         }

         return out;
      } else {
         return List.of();
      }
   }

   public static Object key(ItemStack stack) {
      CompoundTag tag = StackData.tag(stack);
      return tag != null && tag.contains("fp_bullet_holes", 9) ? tag.getList("fp_bullet_holes", 10) : null;
   }

   public static void add(ItemStack stack, BulletHoles.Hit hit) {
      StackData.edit(stack, tag -> {
         ListTag list = tag.getList("fp_bullet_holes", 10);
         CompoundTag h = new CompoundTag();
         h.putFloat("x", hit.x());
         h.putFloat("y", hit.y());
         h.putFloat("z", hit.z());
         h.putFloat("dx", hit.dx());
         h.putFloat("dy", hit.dy());
         h.putFloat("dz", hit.dz());
         h.putFloat("hy", hit.headYaw());
         h.putFloat("hp", hit.headPitch());
         h.putByte("f", (byte)((hit.crouching() ? 1 : 0) | (hit.visorOpen() ? 2 : 0) | (hit.stand() ? 4 : 0)));
         h.putInt("s", hit.seed());
         list.add(h);

         while (list.size() > 24) {
            list.remove(0);
         }

         tag.put("fp_bullet_holes", list);
      });
   }

   public static void clear(ItemStack stack) {
      if (StackData.tag(stack) != null) {
         StackData.edit(stack, tag -> tag.remove("fp_bullet_holes"));
      }
   }

   public static boolean isBullet(DamageSource source) {
      Entity direct = source.getDirectEntity();
      if (direct != null && !source.is(DamageTypeTags.IS_EXPLOSION)) {
         ResourceLocation type = BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType());
         return type != null && "tacz".equals(type.getNamespace());
      } else {
         return false;
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onHurt(LivingIncomingDamageEvent event) {
      if (!event.isCanceled()) {
         struck(event.getEntity(), event.getSource());
      }
   }

   public static boolean shieldHit(LivingEntity victim, ItemStack shield, Vec3 from, Vec3 velocity) {
      float[] at = ShieldGuard.strike(victim, from, velocity);
      if (at == null) {
         return false;
      }

      Vec3 dir = velocity.normalize();
      Vec3 forward = ShieldGuard.forward(victim);
      Vec3 d = new Vec3(Math.max(0.3, -dir.dot(forward)), dir.y, dir.dot(ShieldGuard.left(forward))).normalize();
      add(
         shield,
         new BulletHoles.Hit(
            (float)(-d.x),
            (float)(at[0] / 16.0F - d.y),
            (float)(at[1] / 16.0F - d.z),
            (float)d.x,
            (float)d.y,
            (float)d.z,
            0.0F,
            0.0F,
            false,
            false,
            false,
            victim.getRandom().nextInt()
         )
      );
      return true;
   }

   public static void onArmorStandHurt(ArmorStand stand, DamageSource source) {
      if (!stand.isRemoved() && !stand.isMarker() && !stand.isInvisible() && !stand.isInvulnerableTo(source)) {
         struck(stand, source);
      }
   }

   private static void struck(LivingEntity victim, DamageSource source) {
      if (!victim.level().isClientSide() && isBullet(source)) {
         Entity bullet = source.getDirectEntity();
         Integer last = LAST.put(victim, bullet.getId());
         if (last == null || last != bullet.getId()) {
            shoot(victim, bullet.position(), bullet.getDeltaMovement());
         }
      }
   }

   public static void shoot(LivingEntity victim, Vec3 from, Vec3 velocity) {
      List<ItemStack> struck = new ArrayList<>();
      ItemStack vest = victim.getItemBySlot(EquipmentSlot.CHEST);
      if (Gear.is(vest)) {
         struck.add(vest);
      }

      ItemStack helmet = victim.getItemBySlot(EquipmentSlot.HEAD);
      if (Gear.is(helmet)) {
         struck.add(helmet);
      }

      CuriosApi.getCuriosInventory(victim).ifPresent(inventory -> inventory.getCurios().values().forEach(handler -> {
         for (int i = 0; i < handler.getStacks().getSlots(); i++) {
            ItemStack stackx = handler.getStacks().getStackInSlot(i);
            ArmorDefinition gear = Gear.of(stackx);
            if (gear != null && gear.category() == GearCategory.SHOULDERPADS) {
               struck.add(stackx);
            }
         }
      }));
      if (!struck.isEmpty()) {
         BulletHoles.Hit hit = hit(victim, from, velocity);

         for (ItemStack stack : struck) {
            add(stack, hit);
         }
      }
   }

   public static Vec3 toWorld(LivingEntity wearer, float x, float y, float z) {
      Vec3 offset = new Vec3(x, y, z).scale(scale(wearer)).yRot(-turn(wearer));
      if (wearer.isCrouching() && wearer instanceof Player) {
         offset = offset.subtract(0.0, 0.125 * wearer.getScale(), 0.0);
      }

      return wearer.position().add(offset);
   }

   public static Vec3 toWorldDirection(LivingEntity wearer, float x, float y, float z) {
      return new Vec3(x, y, z).yRot(-turn(wearer));
   }

   private static float turn(LivingEntity wearer) {
      return (wearer.yBodyRot - 180.0F) * (float) (Math.PI / 180.0);
   }

   private static float scale(LivingEntity wearer) {
      return (wearer instanceof Player ? 0.9375F : 1.0F) * wearer.getScale();
   }

   private static BulletHoles.Hit hit(LivingEntity victim, Vec3 from, Vec3 velocity) {
      Vec3 centre = victim.getBoundingBox().getCenter();
      Vec3 dir = velocity.lengthSqr() > 1.0E-6 ? velocity.normalize() : centre.subtract(from).normalize();
      if (dir.lengthSqr() < 1.0E-6) {
         dir = victim.getLookAngle().scale(-1.0);
      }

      Vec3 nearest = from.add(dir.scale(centre.subtract(from).dot(dir)));
      Vec3 origin = nearest.subtract(dir.scale(2.0));
      boolean crouching = victim.isCrouching();
      Vec3 offset = origin.subtract(victim.position());
      if (crouching && victim instanceof Player) {
         offset = offset.add(0.0, 0.125 * victim.getScale(), 0.0);
      }

      float turn = turn(victim);
      float scale = scale(victim);
      Vec3 p = offset.yRot(turn).scale(1.0F / scale);
      Vec3 d = dir.yRot(turn);
      float headYaw;
      float headPitch;
      if (victim instanceof ArmorStand stand) {
         headYaw = stand.getHeadPose().getY() * (float) (Math.PI / 180.0);
         headPitch = stand.getHeadPose().getX() * (float) (Math.PI / 180.0);
      } else {
         headYaw = Mth.wrapDegrees(victim.yHeadRot - victim.yBodyRot) * (float) (Math.PI / 180.0);
         headPitch = victim.getXRot() * (float) (Math.PI / 180.0);
      }

      ItemStack helmet = victim.getItemBySlot(EquipmentSlot.HEAD);
      boolean open = !helmet.isEmpty() && Visor.isOpen(helmet);
      return new BulletHoles.Hit(
         (float)p.x,
         (float)p.y,
         (float)p.z,
         (float)d.x,
         (float)d.y,
         (float)d.z,
         headYaw,
         headPitch,
         crouching,
         open,
         victim instanceof ArmorStand,
         victim.getRandom().nextInt()
      );
   }

   public record Hit(
      float x, float y, float z, float dx, float dy, float dz, float headYaw, float headPitch, boolean crouching, boolean visorOpen, boolean stand, int seed
   ) {
   }
}

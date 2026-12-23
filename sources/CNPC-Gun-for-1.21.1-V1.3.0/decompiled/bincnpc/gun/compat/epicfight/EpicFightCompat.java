package bincnpc.gun.compat.epicfight;

import bincnpc.gun.common.adapter.AdapterRegistry;
import bincnpc.gun.throwing.ThrowFlights;
import java.util.Set;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import noppes.npcs.entity.EntityNPCInterface;
import top.bincnpcef.api.CombatStatus;
import top.bincnpcef.api.ControlResult;
import top.bincnpcef.api.NpcCombatApi;

public final class EpicFightCompat {
   private static final Set<String> WEAPONS = Set.of("tacz", "scguns", "superbwarfare", "irons_artifice", "lrtactical", "slashblade");

   private EpicFightCompat() {
   }

   public static void register() {
      if (ModList.get().isLoaded("cnpcef")) {
         EpicFightCompat.Installed.register();
      }
   }

   public static boolean externalWeapon(ItemStack stack) {
      return AdapterRegistry.find(stack) != null || ModList.get().isLoaded("slashblade") && EpicFightCompat.Blade.matches(stack);
   }

   public static boolean beforeEquip(EntityNPCInterface npc, ItemStack stack) {
      return !externalWeapon(stack) || beginExternal(npc);
   }

   public static boolean beginExternal(EntityNPCInterface npc) {
      return !ModList.get().isLoaded("cnpcef") || EpicFightCompat.Installed.acquire(npc);
   }

   public static boolean owns(EntityNPCInterface npc) {
      return ModList.get().isLoaded("cnpcef") && EpicFightCompat.Installed.owns(npc);
   }

   public static EpicFightCompat.Mode mode(EntityNPCInterface npc) {
      return ModList.get().isLoaded("cnpcef") ? EpicFightCompat.Installed.mode(npc) : EpicFightCompat.Mode.NATIVE;
   }

   public static EpicFightCompat.Mode release(EntityNPCInterface npc) {
      return ModList.get().isLoaded("cnpcef") ? EpicFightCompat.Installed.release(npc) : EpicFightCompat.Mode.NATIVE;
   }

   public static boolean externalDamage(DamageSource source) {
      if (source.typeHolder().unwrapKey().map(key -> WEAPONS.contains(key.location().getNamespace())).orElse(false)) {
         return true;
      }

      Entity direct = source.getDirectEntity();
      return direct != null
         && direct != source.getEntity()
         && (WEAPONS.contains(BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType()).getNamespace()) || ThrowFlights.owned(direct, source.getEntity()));
   }

   private static final class Blade {
      static boolean matches(ItemStack stack) {
         return stack.getItem() instanceof ItemSlashBlade;
      }
   }

   private static final class Installed {
      private static final ResourceLocation OWNER = ResourceLocation.fromNamespaceAndPath("cnpcgun", "combat");

      static void register() {
         NpcCombatApi.registerExternalDamageClassifier(ResourceLocation.fromNamespaceAndPath("cnpcgun", "damage"), EpicFightCompat::externalDamage);
      }

      static boolean acquire(EntityNPCInterface npc) {
         return switch (NpcCombatApi.acquireExternalControl(npc, OWNER)) {
            case APPLIED, UNCHANGED, NOT_CONFIGURED -> true;
            case NOT_READY, OWNER_MISMATCH, INVALID_NPC -> false;
            default -> throw new MatchException(null, null);
         };
      }

      static boolean owns(EntityNPCInterface npc) {
         return OWNER.equals(NpcCombatApi.getStatus(npc).externalController());
      }

      static EpicFightCompat.Mode mode(EntityNPCInterface npc) {
         CombatStatus status = NpcCombatApi.getStatus(npc);
         if (status.externalController() != null && !OWNER.equals(status.externalController())) {
            return EpicFightCompat.Mode.BLOCKED;
         } else {
            return status.epicFightActive() ? EpicFightCompat.Mode.EPIC_FIGHT : EpicFightCompat.Mode.NATIVE;
         }
      }

      static EpicFightCompat.Mode release(EntityNPCInterface npc) {
         ControlResult result = NpcCombatApi.releaseExternalControl(npc, OWNER);

         return switch (result) {
            case OWNER_MISMATCH, INVALID_NPC -> EpicFightCompat.Mode.BLOCKED;
            default -> mode(npc);
         };
      }
   }

   public enum Mode {
      NATIVE,
      EPIC_FIGHT,
      BLOCKED;
   }
}

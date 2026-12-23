package net.geforcemods.securitycraft.blockentities;

import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.ProtectoBlock;
import net.geforcemods.securitycraft.entity.sentry.Sentry;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class ProtectoBlockEntity extends DisguisableBlockEntity implements ITickingBlockEntity {
   private static final int ATTACK_RANGE = 10;
   private static final int SLOW_SPEED = 200;
   private static final int FAST_SPEED = 100;
   private int cooldown = 0;
   private int ticksBetweenAttacks = this.isModuleEnabled(ModuleType.SPEED) ? 100 : 200;
   private Option.DisabledOption disabled = new Option.DisabledOption(false);
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private Option.RespectInvisibilityOption respectInvisibility = new Option.RespectInvisibilityOption();

   public ProtectoBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.PROTECTO_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (level.isRaining() && level.canSeeSkyFromBelowWater(pos)) {
         if (this.isDisabled() || this.cooldown++ < this.ticksBetweenAttacks) {
            return;
         }

         List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(10.0));
         if (!(Boolean)state.getValue(ProtectoBlock.ACTIVATED)) {
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(ProtectoBlock.ACTIVATED, true));
         }

         if (!entities.isEmpty()) {
            boolean shouldDeactivate = false;

            for (LivingEntity entity : entities) {
               if (!(entity instanceof Sentry)
                  && !(entity instanceof ArmorStand)
                  && !this.respectInvisibility.isConsideredInvisible(entity)
                  && !(
                     entity instanceof Player player
                        && (player.isCreative() || !player.canBeSeenByAnyone() || this.isOwnedBy(player) && this.ignoresOwner() || this.isAllowed(entity))
                  )
                  && !(entity instanceof OwnableEntity ownableEntity && this.allowsOwnableEntity(ownableEntity))) {
                  if (!level.isClientSide) {
                     level.addFreshEntity(LevelUtils.createLightning(level, entity.position(), false));
                  }

                  shouldDeactivate = true;
               }
            }

            if (shouldDeactivate) {
               level.setBlockAndUpdate(pos, (BlockState)state.setValue(ProtectoBlock.ACTIVATED, false));
               this.cooldown = 0;
            }
         }
      } else if ((Boolean)state.getValue(ProtectoBlock.ACTIVATED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(ProtectoBlock.ACTIVATED, false));
      }
   }

   @Override
   public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleInserted(stack, module, toggled);
      if (module == ModuleType.SPEED) {
         this.ticksBetweenAttacks = 100;
      }
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleRemoved(stack, module, toggled);
      if (module == ModuleType.SPEED) {
         this.ticksBetweenAttacks = 200;
      }
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.ALLOWLIST, ModuleType.SPEED, ModuleType.DISGUISE};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.disabled, this.ignoreOwner, this.respectInvisibility};
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }
}

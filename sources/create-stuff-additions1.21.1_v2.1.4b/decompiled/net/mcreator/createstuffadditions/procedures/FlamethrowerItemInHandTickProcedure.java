package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.entity.FlamethrowerPr2Entity;
import net.mcreator.createstuffadditions.entity.FlamethrowerPrEntity;
import net.mcreator.createstuffadditions.init.CreateSaModEntities;
import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class FlamethrowerItemInHandTickProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagActivated")) {
            if (((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0) {
               if (itemstack.getEnchantmentLevel(
                     world.registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT)
                        .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:hellfire")))
                  )
                  != 0) {
                  Entity _shootFrom = entity;
                  Level projectileLevel = _shootFrom.level();
                  if (!projectileLevel.isClientSide()) {
                     Projectile _entityToSpawn = (new Object() {
                        public Projectile getArrow(Level level, Entity shooter, float damage, final int knockback, final byte piercing) {
                           AbstractArrow entityToSpawn = new FlamethrowerPr2Entity((EntityType)CreateSaModEntities.FLAMETHROWER_PR_2.get(), level) {
                              public byte getPierceLevel() {
                                 return piercing;
                              }

                              @Override
                              protected void doKnockback(LivingEntity livingEntity, DamageSource damageSource) {
                                 if (knockback > 0) {
                                    double d1 = Math.max(0.0, 1.0 - livingEntity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                                    Vec3 vec3 = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(knockback * 0.6 * d1);
                                    if (vec3.lengthSqr() > 0.0) {
                                       livingEntity.push(vec3.x, 0.1, vec3.z);
                                    }
                                 }
                              }
                           };
                           entityToSpawn.setOwner(shooter);
                           entityToSpawn.setBaseDamage(damage);
                           entityToSpawn.setSilent(true);
                           return entityToSpawn;
                        }
                     }).getArrow(projectileLevel, entity, 4.0F, 0, (byte)2);
                     _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                     _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 1.2F, 4.0F);
                     projectileLevel.addFreshEntity(_entityToSpawn);
                  }

                  CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 100), false);
               } else {
                  Entity _shootFrom = entity;
                  Level projectileLevel = _shootFrom.level();
                  if (!projectileLevel.isClientSide()) {
                     Projectile _entityToSpawn = (new Object() {
                        public Projectile getArrow(Level level, Entity shooter, float damage, final int knockback, final byte piercing) {
                           AbstractArrow entityToSpawn = new FlamethrowerPrEntity((EntityType)CreateSaModEntities.FLAMETHROWER_PR.get(), level) {
                              public byte getPierceLevel() {
                                 return piercing;
                              }

                              @Override
                              protected void doKnockback(LivingEntity livingEntity, DamageSource damageSource) {
                                 if (knockback > 0) {
                                    double d1 = Math.max(0.0, 1.0 - livingEntity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                                    Vec3 vec3 = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(knockback * 0.6 * d1);
                                    if (vec3.lengthSqr() > 0.0) {
                                       livingEntity.push(vec3.x, 0.1, vec3.z);
                                    }
                                 }
                              }
                           };
                           entityToSpawn.setOwner(shooter);
                           entityToSpawn.setBaseDamage(damage);
                           entityToSpawn.setSilent(true);
                           return entityToSpawn;
                        }
                     }).getArrow(projectileLevel, entity, 4.0F, 0, (byte)2);
                     _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                     _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 1.2F, 2.0F);
                     projectileLevel.addFreshEntity(_entityToSpawn);
                  }

                  CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
               }

               if (!world.isClientSide() && world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(x, y, z),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.blaze.shoot")),
                        SoundSource.NEUTRAL,
                        0.2F,
                        (float)(Mth.nextInt(RandomSource.create(), 15, 25) * 0.1)
                     );
                  } else {
                     _level.playLocalSound(
                        x,
                        y,
                        z,
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.blaze.shoot")),
                        SoundSource.NEUTRAL,
                        0.2F,
                        (float)(Mth.nextInt(RandomSource.create(), 15, 25) * 0.1),
                        false
                     );
                  }
               }
            } else {
               String _tagName = "tagActivated";
               boolean _tagValue = false;
               CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagActivated", false));
            }
         }
      }
   }
}

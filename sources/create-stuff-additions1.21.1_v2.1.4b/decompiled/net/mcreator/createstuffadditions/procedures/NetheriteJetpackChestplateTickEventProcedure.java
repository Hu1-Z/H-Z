package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.init.CreateSaModParticleTypes;
import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class NetheriteJetpackChestplateTickEventProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         boolean isground = false;
         double ground = 0.0;
         double YrotDif = 0.0;
         if (!(new Object() {
               public boolean checkGamemode(Entity _ent) {
                  if (_ent instanceof ServerPlayer _serverPlayer) {
                     return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
                  } else {
                     return _ent.level().isClientSide() && _ent instanceof Player _player
                        ? Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                           && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SPECTATOR
                        : false;
                  }
               }
            })
            .checkGamemode(entity)) {
            if (((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() <= 0
               || ((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(1).getAmount() <= 0) {
               String _tagName = "isFlying";
               boolean _tagValue = false;
               CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("isFlying", false));
            } else if (entity.getPersistentData().getBoolean("CsaFlying")) {
               String _tagName = "isFlying";
               boolean _tagValue = true;
               CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("isFlying", true));
               if (entity.isSwimming()) {
                  if (world instanceof ServerLevel _level) {
                     _level.sendParticles(
                        ParticleTypes.BUBBLE_COLUMN_UP,
                        x + 0.3 * Math.cos(Math.toRadians(entity.getYRot())),
                        y + 0.6,
                        z + 0.3 * Math.sin(Math.toRadians(entity.getYRot())),
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.0
                     );
                  }

                  if (world instanceof ServerLevel _level) {
                     _level.sendParticles(
                        ParticleTypes.BUBBLE_COLUMN_UP,
                        x - 0.3 * Math.cos(Math.toRadians(entity.getYRot())),
                        y + 0.6,
                        z - 0.3 * Math.sin(Math.toRadians(entity.getYRot())),
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.0
                     );
                  }

                  entity.setDeltaMovement(
                     new Vec3(
                        entity.getDeltaMovement().x() + entity.getLookAngle().x * CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed * 1.3,
                        entity.getDeltaMovement().y() + entity.getLookAngle().y * CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed * 1.3,
                        entity.getDeltaMovement().z() + entity.getLookAngle().z * CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed * 1.3
                     )
                  );
                  if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 30.0) {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound(
                              null,
                              BlockPos.containing(x, y, z),
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("create_sa:steam_noise")),
                              SoundSource.PLAYERS,
                              0.1F,
                              2.0F
                           );
                        } else {
                           _level.playLocalSound(
                              x,
                              y,
                              z,
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("create_sa:steam_noise")),
                              SoundSource.PLAYERS,
                              0.1F,
                              2.0F,
                              false
                           );
                        }
                     }

                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     String _tagNamex = "tagCooldown";
                     double _tagValuex = 0.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
                  } else {
                     String _tagNamex = "tagCooldown";
                     double _tagValuex = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown")
                        + 1.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
                  }
               } else if (entity instanceof LivingEntity _livEnt27 && _livEnt27.isFallFlying()) {
                  if (world instanceof ServerLevel _level) {
                     _level.sendParticles(
                        (SimpleParticleType)CreateSaModParticleTypes.STEAM_CLOUD.get(),
                        x + 0.3 * Math.cos(Math.toRadians(entity.getYRot())),
                        y + 0.6,
                        z + 0.3 * Math.sin(Math.toRadians(entity.getYRot())),
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.0
                     );
                  }

                  if (world instanceof ServerLevel _level) {
                     _level.sendParticles(
                        (SimpleParticleType)CreateSaModParticleTypes.STEAM_CLOUD.get(),
                        x - 0.3 * Math.cos(Math.toRadians(entity.getYRot())),
                        y + 0.6,
                        z - 0.3 * Math.sin(Math.toRadians(entity.getYRot())),
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.0
                     );
                  }

                  if (Math.abs(entity.getDeltaMovement().x()) < 2.0) {
                     entity.setDeltaMovement(
                        new Vec3(
                           entity.getDeltaMovement().x()
                              + entity.getLookAngle().x
                                 * (
                                    entity.isInLava()
                                       ? CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed * 1.5
                                       : CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed * 0.6
                                 ),
                           entity.getDeltaMovement().y(),
                           entity.getDeltaMovement().z()
                        )
                     );
                  }

                  if (Math.abs(entity.getDeltaMovement().y()) < 3.0) {
                     entity.setDeltaMovement(
                        new Vec3(
                           entity.getDeltaMovement().x(),
                           entity.getDeltaMovement().y() + entity.getLookAngle().y * (entity.isInLava() ? 0.25 : 0.1),
                           entity.getDeltaMovement().z()
                        )
                     );
                  }

                  if (Math.abs(entity.getDeltaMovement().z()) < 2.0) {
                     entity.setDeltaMovement(
                        new Vec3(
                           entity.getDeltaMovement().x(),
                           entity.getDeltaMovement().y(),
                           entity.getDeltaMovement().z()
                              + entity.getLookAngle().z
                                 * (
                                    entity.isInLava()
                                       ? CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed * 1.5
                                       : CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed * 0.6
                                 )
                        )
                     );
                  }

                  if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 5.0) {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound(
                              null,
                              BlockPos.containing(x, y, z),
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("create_sa:steam_noise")),
                              SoundSource.PLAYERS,
                              0.1F,
                              2.0F
                           );
                        } else {
                           _level.playLocalSound(
                              x,
                              y,
                              z,
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("create_sa:steam_noise")),
                              SoundSource.PLAYERS,
                              0.1F,
                              2.0F,
                              false
                           );
                        }
                     }

                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     String _tagNamex = "tagCooldown";
                     double _tagValuex = 0.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
                  } else {
                     String _tagNamex = "tagCooldown";
                     double _tagValuex = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown")
                        + 1.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
                  }
               } else {
                  if (itemstack.getEnchantmentLevel(
                           world.registryAccess()
                              .lookupOrThrow(Registries.ENCHANTMENT)
                              .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("create_sa:above_the_clouds")))
                        )
                        != 0
                     && CreateSaModVariables.MapVariables.get(world).enableAboveCloudEnchant) {
                     isground = true;
                  } else {
                     ground = 1.0;
                     isground = false;

                     for (int index0 = 0; index0 < (int)CreateSaModVariables.MapVariables.get(world).netheriteJetpackMaxHeight; index0++) {
                        if (world.isEmptyBlock(BlockPos.containing(x, y - ground, z))) {
                           ground++;
                        } else {
                           isground = true;
                        }
                     }
                  }

                  entity.fallDistance = 0.0F;
                  if (isground) {
                     if (entity.isShiftKeyDown()) {
                        if (entity.getDeltaMovement().y() > -0.15 && entity.getDeltaMovement().y() < 0.15) {
                           entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x(), 0.0, entity.getDeltaMovement().z()));
                        } else if (entity.getDeltaMovement().y() > 0.0) {
                           entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x(), entity.getDeltaMovement().y() - 0.1, entity.getDeltaMovement().z()));
                        } else {
                           entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x(), entity.getDeltaMovement().y() + 0.1, entity.getDeltaMovement().z()));
                        }
                     } else if (entity.getDeltaMovement().y() <= 0.3) {
                        entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x(), entity.getDeltaMovement().y() + 0.15, entity.getDeltaMovement().z()));
                     }
                  } else if (entity.getDeltaMovement().y() <= -0.2) {
                     entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x(), entity.getDeltaMovement().y() + 0.1, entity.getDeltaMovement().z()));
                  }

                  if (entity.isSprinting()) {
                     entity.setDeltaMovement(
                        new Vec3(
                           entity.getDeltaMovement().x() * 1.001
                              + entity.getLookAngle().x
                                 * (
                                    entity.isShiftKeyDown()
                                       ? CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed * 1.25
                                       : CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed
                                 ),
                           entity.getDeltaMovement().y() * 1.001,
                           entity.getDeltaMovement().z() * 1.001
                              + entity.getLookAngle().z
                                 * (
                                    entity.isShiftKeyDown()
                                       ? CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed * 1.25
                                       : CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed
                                 )
                        )
                     );
                  }

                  if (entity.isInWater()) {
                     if (entity instanceof Player player) {
                        if (world instanceof ServerLevel _level) {
                           _level.sendParticles(
                              ParticleTypes.BUBBLE_COLUMN_UP,
                              x + -0.4 * Math.sin(-1.0F * (player.yBodyRot + 40.0F) * Math.PI / 180.0),
                              y - 0.2,
                              z + -0.4 * Math.cos(-1.0F * (player.yBodyRot + 40.0F) * Math.PI / 180.0),
                              1,
                              0.0,
                              0.0,
                              0.0,
                              0.0
                           );
                        }

                        if (world instanceof ServerLevel _level) {
                           _level.sendParticles(
                              ParticleTypes.BUBBLE_COLUMN_UP,
                              x + -0.4 * Math.sin(-1.0F * (player.yBodyRot - 40.0F) * Math.PI / 180.0),
                              y - 0.2,
                              z + -0.4 * Math.cos(-1.0F * (player.yBodyRot - 40.0F) * Math.PI / 180.0),
                              1,
                              0.0,
                              0.0,
                              0.0,
                              0.0
                           );
                        }
                     }
                  } else if (entity instanceof Player player) {
                     if (world instanceof ServerLevel _level) {
                        _level.sendParticles(
                           (SimpleParticleType)CreateSaModParticleTypes.STEAM_CLOUD.get(),
                           x + -0.4 * Math.sin(-1.0F * (player.yBodyRot + 40.0F) * Math.PI / 180.0),
                           y - 0.2,
                           z + -0.4 * Math.cos(-1.0F * (player.yBodyRot + 40.0F) * Math.PI / 180.0),
                           1,
                           0.0,
                           0.0,
                           0.0,
                           0.0
                        );
                     }

                     if (world instanceof ServerLevel _level) {
                        _level.sendParticles(
                           (SimpleParticleType)CreateSaModParticleTypes.STEAM_CLOUD.get(),
                           x + -0.4 * Math.sin(-1.0F * (player.yBodyRot - 40.0F) * Math.PI / 180.0),
                           y - 0.2,
                           z + -0.4 * Math.cos(-1.0F * (player.yBodyRot - 40.0F) * Math.PI / 180.0),
                           1,
                           0.0,
                           0.0,
                           0.0,
                           0.0
                        );
                     }
                  }

                  if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 20.0) {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound(
                              null,
                              BlockPos.containing(x, y, z),
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("create_sa:steam_noise")),
                              SoundSource.PLAYERS,
                              0.1F,
                              2.0F
                           );
                        } else {
                           _level.playLocalSound(
                              x,
                              y,
                              z,
                              (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("create_sa:steam_noise")),
                              SoundSource.PLAYERS,
                              0.1F,
                              2.0F,
                              false
                           );
                        }
                     }

                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.WATER, 10), false);
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     String _tagNamex = "tagCooldown";
                     double _tagValuex = 0.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
                  } else {
                     String _tagNamex = "tagCooldown";
                     double _tagValuex = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown")
                        + 1.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
                  }
               }
            } else {
               String _tagName = "isFlying";
               boolean _tagValue = false;
               CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("isFlying", false));
            }
         }
      }
   }
}

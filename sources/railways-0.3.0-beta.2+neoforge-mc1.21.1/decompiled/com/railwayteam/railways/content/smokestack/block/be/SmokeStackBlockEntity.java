package com.railwayteam.railways.content.smokestack.block.be;

import com.railwayteam.railways.content.smokestack.SmokeEmissionParams;
import com.railwayteam.railways.content.smokestack.block.SmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.variable.SmokeStackExtenderBlock;
import com.railwayteam.railways.content.smokestack.block.variable.VariableSmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.variable.VariableStackPart;
import com.railwayteam.railways.util.ColorUtils;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SmokeStackBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
   @Nullable
   protected DyeColor color = null;
   protected boolean isSoul = false;
   protected int height = 0;

   public SmokeStackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
   }

   @Nullable
   public DyeColor getColor() {
      return this.color;
   }

   public void setColor(@Nullable DyeColor color) {
      if (this.color != color) {
         this.color = color;
         this.isSoul = false;
         this.notifyUpdate();
      }
   }

   public boolean isSoul() {
      return this.color == null && this.isSoul;
   }

   public void setSoul(boolean isSoul) {
      if (this.isSoul != isSoul) {
         this.color = null;
         this.isSoul = isSoul;
         this.notifyUpdate();
      }
   }

   protected void read(CompoundTag tag, Provider lookupProvider, boolean clientPacket) {
      super.read(tag, lookupProvider, clientPacket);
      if (tag.contains("color", 3)) {
         int colorOrdinal = tag.getInt("color");
         this.color = DyeColor.byId(colorOrdinal);
      } else {
         this.color = null;
      }

      this.isSoul = tag.getBoolean("isSoul");
      this.height = Math.max(0, tag.getInt("height"));
   }

   protected void write(CompoundTag tag, Provider lookupProvider, boolean clientPacket) {
      super.write(tag, lookupProvider, clientPacket);
      if (this.color != null) {
         tag.putInt("color", this.color.getId());
      }

      tag.putBoolean("isSoul", this.isSoul());
      if (this.height > 0) {
         tag.putInt("height", this.height);
      }
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      if (this.isSoul) {
         Lang.builder("railways")
            .translate("smokestack.goggle.tooltip", new Object[]{Component.translatable("railways.smokestack.goggle.tooltip.style.soul")})
            .forGoggles(tooltip);
      } else {
         DyeColor color = this.color != null ? this.color : DyeColor.BLACK;
         Lang.builder("railways")
            .translate("smokestack.goggle.tooltip.color", new Object[]{Component.translatable("color.minecraft." + color.getName())})
            .forGoggles(tooltip);
      }

      return true;
   }

   public ItemStack getIcon(boolean isPlayerSneaking) {
      if (this.color != null) {
         return ColorUtils.getDyeColorDyeItem(this.color).getDefaultInstance();
      } else {
         return this.isSoul ? Items.SOUL_SOIL.getDefaultInstance() : Items.BLACK_DYE.getDefaultInstance();
      }
   }

   private void setHeight(int height) {
      if (this.height != height) {
         this.height = height;
         this.notifyUpdate();
      }
   }

   public void updateHeight() {
      if (this.level != null) {
         if (!(this.getBlockState().getBlock() instanceof VariableSmokeStackBlock baseBlock)) {
            this.setHeight(0);
         } else {
            switch ((VariableStackPart)this.getBlockState().getValue(baseBlock.partProperty())) {
               case SINGLE:
                  this.setHeight(0);
                  return;
               case DOUBLE:
                  this.setHeight(1);
                  return;
               default:
                  SmokeStackExtenderBlock extenderBlock = baseBlock.extenderBlock();
                  MutableBlockPos currentPos = this.getBlockPos().mutable().move(Direction.UP);

                  int newHeight;
                  label32:
                  for (newHeight = 1; newHeight < 24; newHeight += 2) {
                     BlockState state = this.level.getBlockState(currentPos);
                     if (!state.is(extenderBlock)) {
                        break;
                     }

                     switch ((VariableStackPart)state.getValue(extenderBlock.partProperty())) {
                        case SINGLE:
                           newHeight++;
                           break label32;
                        case DOUBLE:
                           newHeight += 2;
                           break label32;
                        default:
                           currentPos.move(Direction.UP);
                     }
                  }

                  this.setHeight(newHeight);
            }
         }
      }
   }

   public static double getHeightOffset(int height) {
      int fullBlocks = height / 2;
      return fullBlocks + (height % 2 == 1 ? 0.5 : 0.0);
   }

   protected void animateTick() {
      if (this.level != null && this.level.isClientSide) {
         BlockState state = this.getBlockState();
         RandomSource random = this.level.getRandom();
         SmokeStackBlock block = (SmokeStackBlock)state.getBlock();
         if ((Boolean)state.getValue(SmokeStackBlock.ENABLED)) {
            if (block.createsStationarySmoke) {
               if (!(random.nextFloat() >= 0.11F)) {
                  double heightOffset = getHeightOffset(this.height);
                  SmokeEmissionParams emissionParams = block.emissionParams;
                  if (random.nextFloat() < emissionParams.particleSpawnChance() * 1.5) {
                     int n = random.nextInt(emissionParams.maxParticles() - emissionParams.minParticles()) + emissionParams.minParticles();

                     for (int i = 0; i < n; i++) {
                        emissionParams.makeParticles(
                           this.level,
                           Vec3.atLowerCornerOf(this.getBlockPos()).add(0.0, heightOffset, 0.0),
                           random.nextBoolean(),
                           1.0,
                           true,
                           this.getColor(),
                           null,
                           this.isSoul()
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public void tick() {
      super.tick();
      this.animateTick();
   }
}

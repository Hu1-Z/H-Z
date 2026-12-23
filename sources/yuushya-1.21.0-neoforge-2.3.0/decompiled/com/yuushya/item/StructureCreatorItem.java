package com.yuushya.item;

import com.yuushya.item.data_component.Structure;
import com.yuushya.registries.YuushyaRegistries;
import java.util.List;
import java.util.Optional;
import net.minecraft.ResourceLocationException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class StructureCreatorItem extends AbstractMultiPurposeToolItem {
   private final ResourceLocation createNbt;
   private final ResourceLocation cancelNbt;
   private final int tipLines;
   private BlockPos size;
   private BlockPos pos;
   private int _rot = 0;
   private int _mirror = 0;
   private int _offsetX = 0;
   private int _offsetZ = 0;

   private void changeIntMirror() {
      if (++this._mirror > 2) {
         this._mirror = 0;
      }
   }

   private void changeIntRotation() {
      if (++this._rot > 3) {
         this._rot = 0;
      }
   }

   public StructureCreatorItem(Properties properties, Integer tipLines, String createNbt, String cancelNbt) {
      super(properties, tipLines);
      this.tipLines = tipLines;
      this.MAX_FORMS = 4;
      this.createNbt = createNbt != null ? ResourceLocation.tryParse(createNbt) : null;
      this.cancelNbt = cancelNbt != null ? ResourceLocation.tryParse(cancelNbt) : null;
   }

   @Override
   public InteractionResult inMainHandRightClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      if (!level.isClientSide && player != null) {
         BlockPos pos1 = blockPos.relative(Axis.Y, 1);
         this.getTag(handItemStack);
         if (this.getForm() != 0) {
            return InteractionResult.PASS;
         }

         if (this.createNbt == null) {
            return InteractionResult.CONSUME;
         }

         this.pos = new BlockPos(pos1);
         this.loadStructure((ServerLevel)level, this.createNbt, this.pos, handItemStack);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public InteractionResult inMainHandRightClickInAir(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      if (!level.isClientSide && player != null) {
         switch (this.getForm()) {
            case 1:
               if (this.createNbt == null) {
                  return InteractionResult.PASS;
               }

               if (this.cancelNbt == null) {
                  this.setAir((ServerLevel)level, this.createNbt);
               } else {
                  this.loadStructure((ServerLevel)level, this.cancelNbt, this.pos, handItemStack);
               }
               break;
            case 2:
            case 3:
               if (this.getForm() == 2) {
                  this.changeIntMirror();
               } else {
                  this.changeIntRotation();
               }

               this.setTag(handItemStack);
               player.displayClientMessage(
                  Component.translatable(
                     "item.yuushya.structure_creator.show", new Object[]{Mirror.values()[this._mirror].toString(), Rotation.values()[this._rot].toString()}
                  ),
                  true
               );
               break;
            default:
               return InteractionResult.PASS;
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public InteractionResult inOffHandRightClickInAir(Player player, BlockState blockStateTarget, Level level, BlockPos blockPos, ItemStack handItemStack) {
      this.getTag(handItemStack);
      this.changeForm();
      this.setTag(handItemStack);
      player.displayClientMessage(Component.translatable("item.yuushya.structure_creator." + this.getForm()), true);
      return InteractionResult.PASS;
   }

   public boolean loadStructure(ServerLevel serverLevel, ResourceLocation structureName, BlockPos blockPos, ItemStack itemStack) {
      if (structureName != null) {
         StructureTemplateManager structureManager = serverLevel.getStructureManager();

         try {
            Optional<StructureTemplate> structure2 = structureManager.get(structureName);
            if (structure2.isPresent()) {
               Vec3i size = structure2.get().getSize();
               this.size = new BlockPos(size);
               this.setTag(itemStack);
               BlockPos blockPos1 = this.getOffset(this.pos);
               return this.place(serverLevel, structure2.get(), blockPos1);
            } else {
               return false;
            }
         } catch (ResourceLocationException var6) {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean place(ServerLevel serverLevel, StructureTemplate structure, BlockPos blockPos) {
      StructurePlaceSettings structurePlacementData = new StructurePlaceSettings()
         .setMirror(Mirror.values()[this._mirror])
         .setRotation(Rotation.values()[this._rot]);
      structure.placeInWorld(serverLevel, blockPos, blockPos, structurePlacementData, serverLevel.getRandom(), 2);
      return true;
   }

   public boolean setAir(ServerLevel serverLevel, ResourceLocation structureName) {
      if (this.pos != null && this.size != null) {
         BlockPos blockPos = this.getOffset(this.pos);

         for (int i = 0; Math.abs(i) <= this.size.getX(); i = this._offsetX < 0 ? i - 1 : i + 1) {
            for (int j = 0; Math.abs(j) <= this.size.getZ(); j = this._offsetZ < 0 ? j - 1 : j + 1) {
               for (int k = 0; k < this.size.getY(); k++) {
                  BlockPos blockPos1 = new BlockPos(i + blockPos.getX(), k + blockPos.getY(), j + blockPos.getZ());
                  serverLevel.setBlock(blockPos1, Blocks.AIR.defaultBlockState(), 3);
               }
            }
         }

         this.pos = null;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void getTag(ItemStack itemStack) {
      super.getTag(itemStack);
      Structure data = (Structure)itemStack.getOrDefault((DataComponentType)YuushyaRegistries.STRUCTURE.get(), Structure.EMPTY);
      this.pos = data.pos();
      this.size = data.size();
      this._rot = data.rotation();
      this._mirror = data.mirror();
   }

   @Override
   public void setTag(ItemStack itemStack) {
      super.setTag(itemStack);
      itemStack.set((DataComponentType)YuushyaRegistries.STRUCTURE.get(), new Structure(this.pos, this.size, this._rot, this._mirror));
   }

   @Override
   public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> tooltips, TooltipFlag tooltipFlag) {
      tooltips.add(Component.translatable("item.yuushya.structure_creator.line1"));

      for (int i = 2; i <= this.tipLines; i++) {
         tooltips.add(Component.translatable(this.getDescriptionId() + ".line" + i));
      }
   }

   private BlockPos getOffset(BlockPos blockPos) {
      label29:
      switch (this._mirror) {
         case 0:
            switch (this._rot) {
               case 0:
                  this._offsetX = 1;
                  this._offsetZ = 1;
                  break label29;
               case 1:
                  this._offsetX = -1;
                  this._offsetZ = 1;
                  break label29;
               case 2:
                  this._offsetX = -1;
                  this._offsetZ = -1;
                  break label29;
               case 3:
                  this._offsetX = 1;
                  this._offsetZ = -1;
               default:
                  break label29;
            }
         case 1:
            switch (this._rot) {
               case 0:
                  this._offsetX = 1;
                  this._offsetZ = -1;
                  break label29;
               case 1:
                  this._offsetX = 1;
                  this._offsetZ = 1;
                  break label29;
               case 2:
                  this._offsetX = -1;
                  this._offsetZ = 1;
                  break label29;
               case 3:
                  this._offsetX = -1;
                  this._offsetZ = -1;
               default:
                  break label29;
            }
         case 2:
            switch (this._rot) {
               case 0:
                  this._offsetX = -1;
                  this._offsetZ = 1;
                  break;
               case 1:
                  this._offsetX = -1;
                  this._offsetZ = -1;
                  break;
               case 2:
                  this._offsetX = 1;
                  this._offsetZ = -1;
                  break;
               case 3:
                  this._offsetX = 1;
                  this._offsetZ = 1;
            }
      }

      blockPos = blockPos.relative(Axis.X, -this._offsetX * this.size.getX() / 2);
      return blockPos.relative(Axis.Z, -this._offsetZ * this.size.getZ() / 2);
   }
}

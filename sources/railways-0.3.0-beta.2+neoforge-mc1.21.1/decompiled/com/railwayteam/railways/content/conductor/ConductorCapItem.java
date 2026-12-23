package com.railwayteam.railways.content.conductor;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.conductor.neoforge.ConductorCapItemImpl;
import com.simibubi.create.AllBlocks;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nonnull;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ConductorCapItem extends ArmorItem {
   public final DyeColor color;
   public final ResourceLocation textureId;
   public final String textureStr;
   private static final Holder<ArmorMaterial> CONDUCTOR_CAP_MATERIAL = createConductorCapMaterial();

   protected ConductorCapItem(Properties props, DyeColor color) {
      super(CONDUCTOR_CAP_MATERIAL, Type.HELMET, props);
      this.color = color;
      String colorName = color.getName().toLowerCase(Locale.ROOT);
      this.textureId = Railways.asResource("textures/entity/caps/%s_conductor_cap.png".formatted(colorName));
      this.textureStr = this.textureId.toString();
   }

   private static Holder<ArmorMaterial> createConductorCapMaterial() {
      ArmorMaterial material = new ArmorMaterial(
         (Map)Util.make(new EnumMap(Type.class), map -> {
            map.put(Type.BOOTS, 0);
            map.put(Type.LEGGINGS, 0);
            map.put(Type.CHESTPLATE, 0);
            map.put(Type.HELMET, 0);
            map.put(Type.BODY, 0);
         }),
         0,
         SoundEvents.ARMOR_EQUIP_LEATHER,
         () -> Ingredient.EMPTY,
         List.of(new Layer(Railways.asResource("conductor_cap_base"), "", false), new Layer(Railways.asResource("conductor_cap_stripe"), "", true)),
         0.0F,
         0.0F
      );
      return Holder.direct(material);
   }

   public static ConductorCapItem create(Properties props, DyeColor color) {
      return ConductorCapItemImpl.create(props, color);
   }

   static boolean isCasing(Block block) {
      return block.equals(AllBlocks.ANDESITE_CASING.get());
   }

   static boolean isCasing(BlockState state) {
      return isCasing(state.getBlock());
   }

   static boolean isCasing(Level level, BlockPos pos) {
      return isCasing(level.getBlockState(pos));
   }

   @Nonnull
   public InteractionResult useOn(UseOnContext ctx) {
      Level level = ctx.getLevel();
      BlockPos pos = ctx.getClickedPos();
      if (isCasing(level, pos)) {
         if (level.isClientSide) {
            return InteractionResult.SUCCESS;
         } else {
            level.removeBlock(pos, false);
            ConductorEntity.spawn(level, pos, ctx.getItemInHand().copy());
            if (ctx.getPlayer() != null && !ctx.getPlayer().isCreative()) {
               ctx.getItemInHand().shrink(1);
               return InteractionResult.CONSUME;
            } else {
               return InteractionResult.SUCCESS;
            }
         }
      } else {
         return super.useOn(ctx);
      }
   }
}

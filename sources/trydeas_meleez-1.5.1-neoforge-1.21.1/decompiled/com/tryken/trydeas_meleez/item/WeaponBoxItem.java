package com.tryken.trydeas_meleez.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class WeaponBoxItem extends Item {
   public static final ResourceKey<LootTable> WEAPON_BOX_LOOT_TABLE = ResourceKey.create(
      Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "weapon_box")
   );

   public WeaponBoxItem(Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack heldBox = player.getItemInHand(hand);
      if (!level.isClientSide()) {
         ServerLevel serverLevel = (ServerLevel)level;
         LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(WEAPON_BOX_LOOT_TABLE);
         LootParams params = new Builder(serverLevel)
            .withParameter(LootContextParams.ORIGIN, player.position())
            .withParameter(LootContextParams.THIS_ENTITY, player)
            .withLuck(player.getLuck())
            .create(LootContextParamSets.CHEST);

         for (ItemStack lootStack : lootTable.getRandomItems(params)) {
            if (!lootStack.isEmpty() && !player.addItem(lootStack)) {
               player.drop(lootStack, false);
            }
         }

         if (!player.getAbilities().instabuild) {
            heldBox.shrink(1);
         }

         serverLevel.playSound(
            null, player.getX(), player.getY(), player.getZ(), SoundEvents.CHEST_OPEN, SoundSource.PLAYERS, 0.8F, 1.2F + level.random.nextFloat() * 0.2F
         );
         serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.0F);
         player.awardStat(Stats.ITEM_USED.get(this));
         player.containerMenu.broadcastChanges();
      }

      return InteractionResultHolder.sidedSuccess(heldBox, level.isClientSide());
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
      tooltipComponents.add(Component.translatable("tooltip.trydeas_meleez.weapon_box").withStyle(ChatFormatting.GRAY));
      super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
   }
}

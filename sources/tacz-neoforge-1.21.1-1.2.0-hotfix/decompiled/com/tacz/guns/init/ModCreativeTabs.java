package com.tacz.guns.init;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.GunTabType;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.item.AmmoBoxItem;
import com.tacz.guns.item.AmmoItem;
import com.tacz.guns.item.AttachmentItem;
import com.tacz.guns.item.GunSmithTableItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "tacz");
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> OTHER_TAB = TABS.register(
      "other",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.tab.tacz.other"))
         .icon(() -> ((GunSmithTableItem)ModItems.GUN_SMITH_TABLE.get()).getDefaultInstance())
         .displayItems((parameters, output) -> {
            output.acceptAll(GunSmithTableItem.fillItemCategory());
            output.accept((ItemLike)ModItems.TARGET.get());
            output.accept((ItemLike)ModItems.STATUE.get());
            output.accept((ItemLike)ModItems.GUN_PEGBOARD.get());
            output.accept((ItemLike)ModItems.GLOW_GUN_PEGBOARD.get());
            output.accept((ItemLike)ModItems.AMMO_STORAGE.get());
            output.accept((ItemLike)ModItems.AMMO_STORAGE_GOLD.get());
            output.accept((ItemLike)ModItems.AMMO_STORAGE_DIAMOND.get());
            output.accept((ItemLike)ModItems.GUN_DISPLAY_CASE.get());
            output.accept((ItemLike)ModItems.TARGET_MINECART.get());
            AmmoBoxItem.fillItemCategory(output);
         })
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> AMMO_TAB = TABS.register(
      "ammo",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.tab.tacz.ammo"))
         .withTabsBefore(new ResourceLocation[]{OTHER_TAB.getId()})
         .icon(() -> AmmoItemBuilder.create().setId(DefaultAssets.DEFAULT_AMMO_ID).build())
         .displayItems((parameters, output) -> output.acceptAll(AmmoItem.fillItemCategory()))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> ATTACHMENT_SCOPE_TAB = TABS.register(
      "scope",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.scope.name"))
         .withTabsBefore(new ResourceLocation[]{AMMO_TAB.getId()})
         .icon(() -> AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "scope_acog_ta31")).build())
         .displayItems((parameters, output) -> output.acceptAll(AttachmentItem.fillItemCategory(AttachmentType.SCOPE)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> ATTACHMENT_MUZZLE_TAB = TABS.register(
      "muzzle",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.muzzle.name"))
         .withTabsBefore(new ResourceLocation[]{ATTACHMENT_SCOPE_TAB.getId()})
         .icon(() -> AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "muzzle_compensator_trident")).build())
         .displayItems((parameters, output) -> output.acceptAll(AttachmentItem.fillItemCategory(AttachmentType.MUZZLE)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> ATTACHMENT_STOCK_TAB = TABS.register(
      "stock",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.stock.name"))
         .withTabsBefore(new ResourceLocation[]{ATTACHMENT_MUZZLE_TAB.getId()})
         .icon(() -> AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "stock_militech_b5")).build())
         .displayItems((parameters, output) -> output.acceptAll(AttachmentItem.fillItemCategory(AttachmentType.STOCK)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> ATTACHMENT_GRIP_TAB = TABS.register(
      "grip",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.grip.name"))
         .withTabsBefore(new ResourceLocation[]{ATTACHMENT_STOCK_TAB.getId()})
         .icon(() -> AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "grip_magpul_afg_2")).build())
         .displayItems((parameters, output) -> output.acceptAll(AttachmentItem.fillItemCategory(AttachmentType.GRIP)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> ATTACHMENT_EXTENDED_MAG_TAB = TABS.register(
      "extended_mag",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.extended_mag.name"))
         .withTabsBefore(new ResourceLocation[]{ATTACHMENT_GRIP_TAB.getId()})
         .icon(() -> AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "extended_mag_3")).build())
         .displayItems((parameters, output) -> output.acceptAll(AttachmentItem.fillItemCategory(AttachmentType.EXTENDED_MAG)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> ATTACHMENT_LASER_TAB = TABS.register(
      "laser",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.laser.name"))
         .withTabsBefore(new ResourceLocation[]{ATTACHMENT_EXTENDED_MAG_TAB.getId()})
         .icon(() -> AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "laser_compact")).build())
         .displayItems((parameters, output) -> output.acceptAll(AttachmentItem.fillItemCategory(AttachmentType.LASER)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> GUN_PISTOL_TAB = TABS.register(
      "pistol",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.pistol.name"))
         .withTabsBefore(new ResourceLocation[]{ATTACHMENT_LASER_TAB.getId()})
         .icon(() -> GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "glock_17")).build(null))
         .displayItems((parameters, output) -> output.acceptAll(AbstractGunItem.fillItemCategory(GunTabType.PISTOL)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> GUN_SNIPER_TAB = TABS.register(
      "sniper",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.sniper.name"))
         .withTabsBefore(new ResourceLocation[]{GUN_PISTOL_TAB.getId()})
         .icon(() -> GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "ai_awp")).build(null))
         .displayItems((parameters, output) -> output.acceptAll(AbstractGunItem.fillItemCategory(GunTabType.SNIPER)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> GUN_DMR_TAB = TABS.register(
      "dmr",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.dmr.name"))
         .withTabsBefore(new ResourceLocation[]{GUN_SNIPER_TAB.getId()})
         .icon(() -> GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "mk14")).build())
         .displayItems((parameters, output) -> output.acceptAll(AbstractGunItem.fillItemCategory(GunTabType.DMR)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> GUN_RIFLE_TAB = TABS.register(
      "rifle",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.rifle.name"))
         .withTabsBefore(new ResourceLocation[]{GUN_DMR_TAB.getId()})
         .icon(() -> GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "ak47")).build())
         .displayItems((parameters, output) -> output.acceptAll(AbstractGunItem.fillItemCategory(GunTabType.RIFLE)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> GUN_SHOTGUN_TAB = TABS.register(
      "shotgun",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.shotgun.name"))
         .withTabsBefore(new ResourceLocation[]{GUN_RIFLE_TAB.getId()})
         .icon(() -> GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "db_short")).build(null))
         .displayItems((parameters, output) -> output.acceptAll(AbstractGunItem.fillItemCategory(GunTabType.SHOTGUN)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> GUN_SMG_TAB = TABS.register(
      "smg",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.smg.name"))
         .withTabsBefore(new ResourceLocation[]{GUN_SHOTGUN_TAB.getId()})
         .icon(() -> GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "hk_mp5a5")).build(null))
         .displayItems((parameters, output) -> output.acceptAll(AbstractGunItem.fillItemCategory(GunTabType.SMG)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> GUN_RPG_TAB = TABS.register(
      "rpg",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.rpg.name"))
         .withTabsBefore(new ResourceLocation[]{GUN_SMG_TAB.getId()})
         .icon(() -> GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "rpg7")).build(null))
         .displayItems((parameters, output) -> output.acceptAll(AbstractGunItem.fillItemCategory(GunTabType.RPG)))
         .build()
   );
   public static DeferredHolder<CreativeModeTab, CreativeModeTab> GUN_MG_TAB = TABS.register(
      "mg",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("tacz.type.mg.name"))
         .withTabsBefore(new ResourceLocation[]{GUN_RPG_TAB.getId()})
         .icon(() -> GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "m249")).build(null))
         .displayItems((parameters, output) -> output.acceptAll(AbstractGunItem.fillItemCategory(GunTabType.MG)))
         .build()
   );
}

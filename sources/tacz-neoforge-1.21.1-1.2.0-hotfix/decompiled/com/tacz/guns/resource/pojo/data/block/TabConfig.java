package com.tacz.guns.resource.pojo.data.block;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.init.ModItems;
import com.tacz.guns.item.GunSmithTableItem;
import java.lang.reflect.Type;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public record TabConfig(ResourceLocation id, String name, ItemStack icon) {
   public static final ResourceLocation TAB_AMMO = ResourceLocation.fromNamespaceAndPath("tacz", "ammo");
   public static final ResourceLocation TAB_PISTOL = ResourceLocation.fromNamespaceAndPath("tacz", "pistol");
   public static final ResourceLocation TAB_SNIPER = ResourceLocation.fromNamespaceAndPath("tacz", "sniper");
   public static final ResourceLocation TAB_DMR = ResourceLocation.fromNamespaceAndPath("tacz", "dmr");
   public static final ResourceLocation TAB_RIFLE = ResourceLocation.fromNamespaceAndPath("tacz", "rifle");
   public static final ResourceLocation TAB_SHOTGUN = ResourceLocation.fromNamespaceAndPath("tacz", "shotgun");
   public static final ResourceLocation TAB_SMG = ResourceLocation.fromNamespaceAndPath("tacz", "smg");
   public static final ResourceLocation TAB_RPG = ResourceLocation.fromNamespaceAndPath("tacz", "rpg");
   public static final ResourceLocation TAB_MG = ResourceLocation.fromNamespaceAndPath("tacz", "mg");
   public static final ResourceLocation TAB_SCOPE = ResourceLocation.fromNamespaceAndPath("tacz", "scope");
   public static final ResourceLocation TAB_MUZZLE = ResourceLocation.fromNamespaceAndPath("tacz", "muzzle");
   public static final ResourceLocation TAB_STOCK = ResourceLocation.fromNamespaceAndPath("tacz", "stock");
   public static final ResourceLocation TAB_GRIP = ResourceLocation.fromNamespaceAndPath("tacz", "grip");
   public static final ResourceLocation TAB_EXTENDED_MAG = ResourceLocation.fromNamespaceAndPath("tacz", "extended_mag");
   public static final ResourceLocation TAB_LASER = ResourceLocation.fromNamespaceAndPath("tacz", "laser");
   public static final ResourceLocation TAB_MISC = ResourceLocation.fromNamespaceAndPath("tacz", "misc");
   public static final ResourceLocation TAB_EMPTY = ResourceLocation.fromNamespaceAndPath("tacz", "empty");
   public static final List<TabConfig> DEFAULT_TABS = List.of(
      new TabConfig(TAB_AMMO, "tacz.type.ammo.name", AmmoItemBuilder.create().setId(DefaultAssets.DEFAULT_AMMO_ID).build()),
      new TabConfig(
         TAB_PISTOL, "tacz.type.pistol.name", GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "glock_17")).forceBuild(null)
      ),
      new TabConfig(
         TAB_SNIPER, "tacz.type.sniper.name", GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "ai_awp")).forceBuild(null)
      ),
      new TabConfig(TAB_DMR, "tacz.type.dmr.name", GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "mk14")).forceBuild(null)),
      new TabConfig(TAB_RIFLE, "tacz.type.rifle.name", GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "ak47")).forceBuild(null)),
      new TabConfig(
         TAB_SHOTGUN, "tacz.type.shotgun.name", GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "db_short")).forceBuild(null)
      ),
      new TabConfig(TAB_SMG, "tacz.type.smg.name", GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "hk_mp5a5")).forceBuild(null)),
      new TabConfig(TAB_RPG, "tacz.type.rpg.name", GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "rpg7")).forceBuild(null)),
      new TabConfig(TAB_MG, "tacz.type.mg.name", GunItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "m249")).forceBuild(null)),
      new TabConfig(
         TAB_SCOPE, "tacz.type.scope.name", AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "scope_acog_ta31")).build()
      ),
      new TabConfig(
         TAB_MUZZLE,
         "tacz.type.muzzle.name",
         AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "muzzle_compensator_trident")).build()
      ),
      new TabConfig(
         TAB_STOCK, "tacz.type.stock.name", AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "stock_militech_b5")).build()
      ),
      new TabConfig(
         TAB_GRIP, "tacz.type.grip.name", AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "grip_magpul_afg_2")).build()
      ),
      new TabConfig(
         TAB_EXTENDED_MAG,
         "tacz.type.extended_mag.name",
         AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "extended_mag_3")).build()
      ),
      new TabConfig(
         TAB_LASER, "tacz.type.laser.name", AttachmentItemBuilder.create().setId(ResourceLocation.fromNamespaceAndPath("tacz", "laser_compact")).build()
      ),
      new TabConfig(TAB_MISC, "tacz.type.misc.name", ((GunSmithTableItem)ModItems.GUN_SMITH_TABLE.get()).getDefaultInstance())
   );

   @NotNull
   public Component getName() {
      return Component.translatable(this.name == null ? "tacz.type.unknown.name" : this.name);
   }

   public static class Deserializer implements JsonDeserializer<TabConfig> {
      public TabConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
         if (!json.isJsonObject()) {
            throw new JsonParseException("TabConfig must be a JSON object");
         } else {
            JsonObject object = json.getAsJsonObject();
            if (object.has("id") && object.get("id").isJsonPrimitive()) {
               ResourceLocation id = (ResourceLocation)context.deserialize(object.get("id"), ResourceLocation.class);
               ItemStack icon = (ItemStack)ItemStack.CODEC.parse(JsonOps.INSTANCE, GsonHelper.getAsJsonObject(object, "icon")).getOrThrow();
               String name = GsonHelper.getAsString(object, "name", "tacz.type.unknown.name");
               return new TabConfig(id, name, icon);
            } else {
               throw new JsonParseException("TabConfig must have an id");
            }
         }
      }
   }
}

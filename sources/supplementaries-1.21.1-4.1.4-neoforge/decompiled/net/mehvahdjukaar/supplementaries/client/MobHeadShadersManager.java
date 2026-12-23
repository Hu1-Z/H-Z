package net.mehvahdjukaar.supplementaries.client;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.client.PostShadersHelper;
import net.mehvahdjukaar.moonlight.api.client.PostShadersHelper.Group;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.CompatObjects;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Rabbit.Variant;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public class MobHeadShadersManager extends SimpleJsonResourceReloadListener {
   private static final Group MOB_HEAD_SHADER_GROUP = new Group(Supplementaries.res("mob_heads_shaders"), -20.0F);
   public static final MobHeadShadersManager INSTANCE = new MobHeadShadersManager();
   private final Map<Item, ResourceLocation> effects = new HashMap<>();
   private final Map<EntityType<?>, ResourceLocation> entityEffects = new HashMap<>();

   public MobHeadShadersManager() {
      super(new Gson(), "mob_head_effects");
   }

   protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler) {
      this.effects.clear();
      this.entityEffects.clear();

      for (Entry<ResourceLocation, JsonElement> entry : object.entrySet()) {
         MobHeadShadersManager.MobHeadEffect effect = (MobHeadShadersManager.MobHeadEffect)MobHeadShadersManager.MobHeadEffect.CODEC
            .parse(JsonOps.INSTANCE, entry.getValue())
            .getOrThrow();
         ResourceLocation shaderPath = effect.getShaderPath();

         for (Item item : effect.items) {
            if (item == Items.AIR) {
               throw new IllegalArgumentException("Mob head effect cannot have AIR item: " + effect.shader);
            }

            this.effects.put(item, shaderPath);
         }

         for (EntityType<?> entityType : effect.entityTypes) {
            this.entityEffects.put(entityType, shaderPath);
         }
      }
   }

   @Deprecated(forRemoval = true)
   @Nullable
   public String getShaderForItem(Item item) {
      ResourceLocation shaderPathForItem = this.getShaderPathForItem(item);
      return shaderPathForItem == null ? null : shaderPathForItem.getPath();
   }

   @Nullable
   public ResourceLocation getShaderPathForItem(Item item) {
      return this.effects.get(item);
   }

   @Deprecated(forRemoval = true)
   @Nullable
   public String getShaderForEntity(EntityType<?> entityType) {
      ResourceLocation shaderPathForEntity = this.getShaderPathForEntity(entityType);
      return shaderPathForEntity == null ? null : shaderPathForEntity.getPath();
   }

   @Nullable
   public ResourceLocation getShaderPathForEntity(EntityType<?> entityType) {
      return this.entityEffects.get(entityType);
   }

   public void applyMobHeadShaders(Player p, Minecraft mc) {
      if (ClientConfigs.Tweaks.MOB_HEAD_EFFECTS.get()) {
         ResourceLocation newShader = null;
         if (!p.isSpectator()) {
            ItemStack stack = p.getItemBySlot(EquipmentSlot.HEAD);
            if (!CompatHandler.QUARK || !QuarkCompat.shouldHideOverlay(stack)) {
               Item item = stack.getItem();
               if (mc.options.getCameraType() == CameraType.FIRST_PERSON) {
                  newShader = this.getShaderPathForItem(item);
               }

               if (newShader == null && this.shouldHaveGoatedEffect(p, item)) {
                  newShader = ClientRegistry.BARBARIC_RAGE_SHADER;
               }
            }
         }

         PostShadersHelper.toggleEffect(newShader, MOB_HEAD_SHADER_GROUP);
      }
   }

   private boolean shouldHaveGoatedEffect(Player p, Item item) {
      return CompatHandler.GOATED && item == CompatObjects.BARBARIC_HELMET.get() && p.getHealth() < 5.0F;
   }

   @Nullable
   public ResourceLocation getSpectatorShaders(Entity entity) {
      if (entity == null) {
         return null;
      }

      ResourceLocation shader = this.getShaderPathForEntity(entity.getType());
      if (shader != null) {
         return shader;
      }

      return switch (entity) {
         case AbstractSkeleton ignored -> ClientRegistry.BLACK_AND_WHITE_SHADER;
         case Zombie ignored -> ClientRegistry.DESATURATE_SHADER;
         case Rabbit e when e.getVariant() == Variant.EVIL -> ClientRegistry.RAGE_SHADER;
         case Piglin ignored -> ClientRegistry.GLITTER_SHADER;
         case WitherBoss ignored -> ClientRegistry.BLACK_AND_WHITE_SHADER;
         default -> null;
      };
   }

   public record MobHeadEffect(List<Item> items, List<EntityType<?>> entityTypes, ResourceLocation shader) {
      public static final Codec<MobHeadShadersManager.MobHeadEffect> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               MiscUtils.LENIENT_ITEM_OR_ITEM_LIST.lenientOptionalFieldOf("items", List.of()).forGetter(MobHeadShadersManager.MobHeadEffect::items),
               MiscUtils.LENIENT_ENTITY_OR_ITEM_LIST
                  .lenientOptionalFieldOf("entity_types", List.of())
                  .forGetter(MobHeadShadersManager.MobHeadEffect::entityTypes),
               ResourceLocation.CODEC.fieldOf("shader").forGetter(MobHeadShadersManager.MobHeadEffect::shader)
            )
            .apply(instance, MobHeadShadersManager.MobHeadEffect::new)
      );

      public ResourceLocation getShaderPath() {
         return this.shader.withPath(p -> "shaders/post/" + p + ".json");
      }
   }
}

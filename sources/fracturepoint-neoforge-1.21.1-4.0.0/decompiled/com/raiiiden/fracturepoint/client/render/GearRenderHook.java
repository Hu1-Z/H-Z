package com.raiiiden.fracturepoint.client.render;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.gui.BenchPreview;
import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.gear.GearMenus;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.gear.PatchSlots;
import com.raiiiden.fracturepoint.gear.Respirator;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.pack.AccessoryDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.GearCategory;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.TubeGlow;
import com.raiiiden.fracturepoint.pack.VisionDefinition;
import com.raiiiden.packengine.api.PackEngineArmorClientApi;
import com.raiiiden.packengine.client.armor.ArmorBonePose;
import com.raiiiden.packengine.client.armor.ArmorRenderHook;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import com.raiiiden.packengine.pack.definition.ArmorDefinition.SkinRegion;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class GearRenderHook implements ArmorRenderHook {
   private static final TagKey<Item> HIDE_LAYER = TagKey.create(Registries.ITEM, FracturePoint.id("hide_layer"));
   private final Map<Object, Set<String>> tracked = Collections.synchronizedMap(new IdentityHashMap<>());

   private GearRenderHook() {
   }

   public static void register() {
      PackEngineArmorClientApi.addRenderHook(new GearRenderHook());
      PackEngineArmorClientApi.addRenderHook(new GearDamage());
      PackEngineArmorClientApi.addWornStacks((entity, worn) -> {
         if (entity instanceof Player player) {
            GearMenus.worn(player).forEach(worn);
         }
      });
      PackEngineArmorClientApi.addSkinLayerRule((player, hidden) -> {
         if (player.getItemBySlot(EquipmentSlot.HEAD).is(HIDE_LAYER)) {
            hidden.add(SkinRegion.HEAD);
         }

         if (player.getItemBySlot(EquipmentSlot.CHEST).is(HIDE_LAYER)) {
            hidden.add(SkinRegion.CHEST);
         }

         if (player.getItemBySlot(EquipmentSlot.LEGS).is(HIDE_LAYER)) {
            hidden.add(SkinRegion.LEGS);
         }
      });
   }

   @Nullable
   public String heldAnimation(ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity) {
      com.raiiiden.fracturepoint.pack.ArmorDefinition gear = Gear.of(definition);
      if (gear != null && entity != null && !(entity instanceof ArmorStand)) {
         com.raiiiden.fracturepoint.pack.ArmorDefinition.Toggle toggle = gear.toggle();
         if (toggle != null && !toggle.openAnimation().isBlank() && !toggle.closedAnimation().isBlank()) {
            return Visor.isOpen(stack) ? toggle.openAnimation() : toggle.closedAnimation();
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public Set<String> trackedBones(ArmorDefinition definition) {
      return this.tracked.computeIfAbsent(definition, key -> {
         com.raiiiden.fracturepoint.pack.ArmorDefinition gear = Gear.of(definition);
         if (gear == null) {
            return Set.of();
         }

         Set<String> bones = new HashSet<>();
         com.raiiiden.fracturepoint.pack.ArmorDefinition.GoggleMount mount = gear.goggles();
         if (mount != null) {
            if (!mount.mountBone().isBlank()) {
               bones.add(mount.mountBone());
            }

            bones.addAll(mount.showBones());
            bones.addAll(mount.hideBones());
            if (mount.tubeGlow() != null && !mount.tubeGlow().bone().isBlank()) {
               bones.add(mount.tubeGlow().bone());
            }

            GeoModel model = GeoAssets.model(definition.model());
            if (model == null) {
               return null;
            }

            for (int i = 0; i < model.boneCount(); i++) {
               bones.add(model.bone(i).name);
            }
         }

         for (com.raiiiden.fracturepoint.pack.ArmorDefinition.PatchSlot slot : gear.patchSlots()) {
            bones.add(slot.bone());
         }

         boolean slotBones = false;

         for (com.raiiiden.fracturepoint.pack.ArmorDefinition.AccessorySlot slot : gear.accessories()) {
            bones.addAll(slot.bones());
            if (!slot.mountBone().isBlank()) {
               bones.add(slot.mountBone());
            }

            slotBones |= !slot.bones().isEmpty();
         }

         if (slotBones) {
            GeoModel model = GeoAssets.model(definition.model());
            if (model == null) {
               return null;
            }

            for (com.raiiiden.fracturepoint.pack.ArmorDefinition.AccessorySlot slot : gear.accessories()) {
               for (String name : slot.bones()) {
                  GeoBone bone = model.bone(name);

                  while (bone != null && bone.parent >= 0) {
                     bone = model.bone(bone.parent);
                     bones.add(bone.name);
                  }
               }
            }
         }

         bones.addAll(HoleMarks.BONES);
         if (gear.respirator() != null) {
            bones.addAll(gear.respirator().filterBones());
         }

         return Set.copyOf(bones);
      });
   }

   @Nullable
   public Boolean hidden(ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity, String bone) {
      com.raiiiden.fracturepoint.pack.ArmorDefinition gear = Gear.of(definition);
      if (gear == null) {
         return null;
      }

      if (gear.respirator() != null && gear.respirator().filterBones().contains(bone)) {
         return entity != null && !(entity instanceof ArmorStand) && !stack.isEmpty() && !Respirator.hasFilter(stack);
      }

      for (com.raiiiden.fracturepoint.pack.ArmorDefinition.AccessorySlot slot : gear.accessories()) {
         if (slot.bones().contains(bone)) {
            AccessoryDefinition fitted = stack.isEmpty() ? null : HelmetAccessories.fitted(stack, slot);
            return fitted == null || !slot.accepts().get(fitted.kind()).contains(bone);
         }
      }

      if (gear.goggles() == null) {
         return null;
      }

      com.raiiiden.fracturepoint.pack.ArmorDefinition.GoggleMount mount = gear.goggles();
      boolean fitted = !stack.isEmpty() && GoggleMount.hasGoggles(stack);
      Boolean hidden = null;
      if (mount.showBones().contains(bone)) {
         hidden = !fitted || drawsGoggleModel(mount, stack);
      }

      if (mount.hideBones().contains(bone)) {
         hidden = fitted;
      }

      return hidden;
   }

   public void afterRender(
      ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity, Map<String, ArmorBonePose> poses, MultiBufferSource buffers, int light
   ) {
      com.raiiiden.fracturepoint.pack.ArmorDefinition gear = Gear.of(definition);
      if (gear != null && !stack.isEmpty() && !poses.isEmpty()) {
         HoleMarks.draw(definition, stack, entity, poses, buffers, light);

         for (com.raiiiden.fracturepoint.pack.ArmorDefinition.AccessorySlot slot : gear.accessories()) {
            AccessoryDefinition fitted = HelmetAccessories.fitted(stack, slot);
            if (fitted != null && slot.accepts().get(fitted.kind()).isEmpty()) {
               ArmorBonePose pose = poses.get(slot.mountBone());
               if (pose != null) {
                  Attachments.drawAccessory(
                     pose,
                     fitted.model(),
                     fitted.texture(),
                     fitted.mountBone(),
                     fitted.tiltBone(),
                     HelmetAccessories.tilt(stack, slot.id()),
                     fitted.lamp() == null ? "" : fitted.lamp().bone(),
                     HelmetBeams.capture(entity, stack, slot.id(), fitted),
                     buffers,
                     light
                  );
               }
            }
         }

         com.raiiiden.fracturepoint.pack.ArmorDefinition.GoggleMount mount = gear.goggles();
         boolean glowing = mount != null && entity != null && VisionClient.isGlowing(entity.getId()) && GoggleMount.hasGoggles(stack) && !Visor.isOpen(stack);
         List<float[]> lights = List.of();
         TubeGlow lit = null;
         int litColor = 0;
         if (mount != null && drawsGoggleModel(mount, stack)) {
            ArmorBonePose pose = poses.get(mount.mountBone());
            GoggleDefinition goggles = GoggleMount.gogglesDefinition(stack);
            ItemDefinition rig = WornGoggleRig.rig(goggles);
            ArmorBonePose head = poses.get("armorHead");
            if (rig != null && head != null) {
               TubeGlow glow = glowing ? goggles.tubeGlow() : null;
               int color = glow == null ? 0 : glowColor(glow, goggles);
               lights = WornGoggleRig.draw(entity, stack, goggles, rig, Visor.toggle(stack), head, glow, color, buffers, light);
               if (!lights.isEmpty()) {
                  lit = glow;
                  litColor = color;
               }
            } else {
               GeoModel goggleModel = GeoAssets.model(goggles.model());
               BonePose hinged = goggleModel != null && Visor.toggle(stack) != null
                  ? WornGoggleFlip.pose(entity, stack, goggles, Visor.toggle(stack), goggleModel)
                  : null;
               GoggleDefinition.Lowered lowered = hinged == null ? goggles.lowered() : null;
               boolean flipped = hinged == null && Visor.isOpen(stack);
               float down = lowered == null ? 0.0F : GoggleSwing.down(entity, stack, lowered);
               if (pose != null && hinged != null) {
                  ArmorBonePose rest = WornGoggleFlip.socketAtRest(pose, GeoAssets.model(definition.model()), poses);
                  if (rest != null) {
                     pose = rest;
                  }
               }

               if (pose != null) {
                  Attachments.drawGoggles(
                     pose,
                     mount,
                     GoggleMount.offset(stack, mount.offset()),
                     flipped,
                     goggles.model(),
                     goggles.texture(),
                     goggles.mountBone(),
                     lowered,
                     down,
                     hinged,
                     buffers,
                     light
                  );
                  if (glowing && goggles.tubeGlow() != null && (hinged == null || !WornGoggleFlip.swinging(entity))) {
                     lit = goggles.tubeGlow();
                     litColor = glowColor(lit, goggles);
                     lights = Attachments.drawGoggleGlow(
                        pose,
                        mount,
                        GoggleMount.offset(stack, mount.offset()),
                        false,
                        goggles.model(),
                        goggles.mountBone(),
                        lowered,
                        down,
                        hinged,
                        lit,
                        litColor,
                        buffers
                     );
                  }
               }
            }
         } else if (glowing && mount.tubeGlow() != null) {
            ArmorBonePose pose = poses.get(mount.tubeGlow().bone());
            if (pose != null) {
               lit = mount.tubeGlow();
               litColor = glowColor(lit, GoggleMount.gogglesDefinition(stack));
               lights = Attachments.drawBoneGlow(pose, GeoAssets.model(definition.model()), lit, litColor, buffers);
            }
         }

         if (lit != null && !lights.isEmpty()) {
            GeoModel model = GeoAssets.model(definition.model());
            if (model != null) {
               Set<String> tubes = new HashSet<>(mount.showBones());
               if (mount.tubeGlow() != null && !mount.tubeGlow().bone().isBlank()) {
                  tubes.add(mount.tubeGlow().bone());
               }

               HeadLight.draw(model, definition.texture(), poses, tubes, lights, litColor, Math.min(1.0F, lit.intensity() * 1.6F), buffers);
            }
         }

         if (BenchPreview.capturing(entity)) {
            BenchPreview.collect(definition, gear, stack, poses, buffers);
         }

         if (!gear.patchSlots().isEmpty()) {
            Map<String, ItemStack> patches = PatchSlots.patches(stack);
            Map<String, PatchPlacement.Spot> layout = patches.isEmpty() ? Map.of() : PatchPlacement.layout(definition, gear.patchSlots(), stack, entity);

            for (com.raiiiden.fracturepoint.pack.ArmorDefinition.PatchSlot slot : gear.patchSlots()) {
               ItemStack patch = patches.get(slot.id());
               ArmorBonePose pose = poses.get(slot.bone());
               if (patch != null && pose != null) {
                  PatchPlacement.Spot spot = layout.get(slot.id());
                  if (spot != null && spot.fits()) {
                     Attachments.drawPatch(pose, spot, patch, buffers, light);
                  }
               }
            }
         }
      }
   }

   public float iconYaw(ArmorDefinition definition) {
      com.raiiiden.fracturepoint.pack.ArmorDefinition gear = Gear.of(definition);
      return gear != null && gear.category() == GearCategory.BACKPACK ? 180.0F : 0.0F;
   }

   static int glowColor(@Nullable TubeGlow glow, @Nullable GoggleDefinition goggles) {
      if (glow != null && glow.color() >= 0) {
         return glow.color();
      }

      VisionDefinition vision = goggles == null ? null : PackContent.vision(goggles.vision());
      return vision == null ? 5635925 : vision.color();
   }

   static boolean drawsGoggleModel(com.raiiiden.fracturepoint.pack.ArmorDefinition.GoggleMount mount, ItemStack stack) {
      if (!mount.mountBone().isBlank() && !stack.isEmpty()) {
         GoggleDefinition goggles = GoggleMount.gogglesDefinition(stack);
         return goggles != null && goggles.model() != null ? !goggles.preferBuiltin() || mount.showBones().isEmpty() : false;
      } else {
         return false;
      }
   }
}

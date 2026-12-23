package com.moulberry.axiom.capabilities;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.configuration.AxiomConfig;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.restrictions.AxiomPermission;
import java.util.EnumSet;
import net.minecraft.class_124;
import net.minecraft.class_2561;

public enum Capability {
   BULLDOZER(
      class_2561.method_43471("axiom.capability.bulldozer.title"),
      class_2561.method_43469("axiom.capability.bulldozer.description", new Object[]{class_2561.method_43472("key.attack")}).method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.BULLDOZER),
      null
   ),
   REPLACE_MODE(
      class_2561.method_43471("axiom.capability.replace_mode.title"),
      class_2561.method_43471("axiom.capability.replace_mode.description").method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.REPLACE_MODE, AxiomPermission.BUILD_PLACE),
      null
   ),
   FORCE_PLACE(
      class_2561.method_43471("axiom.capability.force_place.title"),
      class_2561.method_43471("axiom.capability.force_place.description").method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.FORCE_PLACE, AxiomPermission.BUILD_PLACE),
      null
   ),
   NO_UPDATES(
      class_2561.method_43471("axiom.capability.no_updates.title"),
      class_2561.method_43471("axiom.capability.no_updates.description").method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.NO_UPDATES, AxiomPermission.BUILD_PLACE),
      null
   ),
   TINKER(
      class_2561.method_43471("axiom.capability.tinker.title"),
      class_2561.method_43471("axiom.capability.tinker.description").method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.TINKER, AxiomPermission.BUILD_PLACE),
      null
   ),
   INFINITE_REACH(
      class_2561.method_43471("axiom.capability.infinite_reach.title"),
      class_2561.method_43471("axiom.capability.infinite_reach.description").method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.INFINITE_REACH, AxiomPermission.BUILD_PLACE),
      null
   ),
   FAST_PLACE(
      class_2561.method_43471("axiom.capability.fast_place.title"),
      class_2561.method_43471("axiom.capability.fast_place.description").method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.FAST_PLACE),
      null
   ),
   ANGEL_PLACEMENT(
      class_2561.method_43471("axiom.capability.angel_placement.title"),
      class_2561.method_43471("axiom.capability.angel_placement.description").method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.ANGEL_PLACEMENT, AxiomPermission.BUILD_PLACE),
      null
   ),
   NO_CLIP(
      class_2561.method_43471("axiom.capability.no_clip.title"),
      class_2561.method_43471("axiom.capability.no_clip.description").method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.NO_CLIP, AxiomPermission.PLAYER_BYPASS_MOVEMENT_RESTRICTIONS),
      null
   ),
   PHANTOM(
      class_2561.method_43471("axiom.capability.phantom.title"),
      class_2561.method_43471("axiom.capability.phantom.description").method_27692(class_124.field_1080),
      EnumSet.of(AxiomPermission.PHANTOM, AxiomPermission.PLAYER_SETNOPHYSICALTRIGGER),
      SupportedProtocol.SET_NO_PHYSICAL_TRIGGER
   );

   public final class_2561 title;
   public final class_2561 description;
   public final EnumSet<AxiomPermission> permissions;
   public final SupportedProtocol requiredProtocol;

   Capability(class_2561 title, class_2561 description, EnumSet<AxiomPermission> permissions, SupportedProtocol requiredProtocol) {
      this.title = title;
      this.description = description;
      this.permissions = permissions;
      this.requiredProtocol = requiredProtocol;
   }

   public boolean allowedByServer() {
      return AxiomClient.hasPermissions(this.permissions) && (this.requiredProtocol == null || ClientEvents.serverSupportsProtocol(this.requiredProtocol));
   }

   public boolean isEnabled() {
      if (AxiomClient.isAxiomActive() && this.allowedByServer()) {
         return switch (this) {
            case BULLDOZER -> Axiom.configuration.capabilities.bulldozer;
            case REPLACE_MODE -> Axiom.configuration.capabilities.replaceMode;
            case FORCE_PLACE -> Axiom.configuration.capabilities.forcePlace;
            case NO_UPDATES -> Axiom.configuration.capabilities.noUpdates;
            case TINKER -> Axiom.configuration.capabilities.tinker;
            case INFINITE_REACH -> Axiom.configuration.capabilities.infiniteReach;
            case FAST_PLACE -> Axiom.configuration.capabilities.fastPlace;
            case ANGEL_PLACEMENT -> Axiom.configuration.capabilities.angelPlacement;
            case NO_CLIP -> Axiom.configuration.capabilities.noClip;
            case PHANTOM -> Axiom.configuration.capabilities.phantom;
         };
      } else {
         return false;
      }
   }

   public void setEnabled(boolean enabled) {
      if (!enabled || this.allowedByServer()) {
         AxiomConfig.SubcategoryCapabilities capabilities = Axiom.configuration.capabilities;
         switch (this) {
            case BULLDOZER:
               capabilities.bulldozer = enabled;
               break;
            case REPLACE_MODE:
               capabilities.replaceMode = enabled;
               break;
            case FORCE_PLACE:
               capabilities.forcePlace = enabled;
               break;
            case NO_UPDATES:
               capabilities.noUpdates = enabled;
               break;
            case TINKER:
               capabilities.tinker = enabled;
               break;
            case INFINITE_REACH:
               capabilities.infiniteReach = enabled;
               break;
            case FAST_PLACE:
               capabilities.fastPlace = enabled;
               break;
            case ANGEL_PLACEMENT:
               capabilities.angelPlacement = enabled;
               break;
            case NO_CLIP:
               capabilities.noClip = enabled;
               break;
            case PHANTOM:
               capabilities.phantom = enabled;
         }
      }
   }

   public void toggle() {
      this.setEnabled(!this.isEnabled());
   }
}

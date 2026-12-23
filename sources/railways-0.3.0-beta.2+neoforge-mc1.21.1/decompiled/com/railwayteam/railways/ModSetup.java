package com.railwayteam.railways;

import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.compat.tracks.GenericTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.BiomesOPlentyTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.BlueSkiesTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.BygTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.DreamsAndDesiresTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.HexCastingTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.NaturesSpiritTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.QuarkTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.TFCTrackCompat;
import com.railwayteam.railways.compat.tracks.mods.TwilightForestTrackCompat;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.custom_tracks.casing.CasingCollisionUtils;
import com.railwayteam.railways.neoforge.ModSetupImpl;
import com.railwayteam.railways.neoforge.RailwaysImpl;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.railwayteam.railways.registry.CRContainerTypes;
import com.railwayteam.railways.registry.CRCreativeModeTabs;
import com.railwayteam.railways.registry.CRDataFixers;
import com.railwayteam.railways.registry.CRDisplaySources;
import com.railwayteam.railways.registry.CRDisplayTargets;
import com.railwayteam.railways.registry.CREdgePointTypes;
import com.railwayteam.railways.registry.CREntities;
import com.railwayteam.railways.registry.CRExtraRegistration;
import com.railwayteam.railways.registry.CRInteractionBehaviours;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.registry.CRPalettes;
import com.railwayteam.railways.registry.CRPortalTracks;
import com.railwayteam.railways.registry.CRSchedule;
import com.railwayteam.railways.registry.CRSounds;
import com.railwayteam.railways.registry.CRSpriteShifts;
import com.railwayteam.railways.registry.CRTags;
import com.railwayteam.railways.registry.CRTrackMaterials;

public class ModSetup {
   public static void useBaseTab() {
      ModSetupImpl.useBaseTab();
   }

   public static void useTracksTab() {
      ModSetupImpl.useTracksTab();
   }

   public static void usePalettesTab() {
      ModSetupImpl.usePalettesTab();
   }

   public static void register() {
      useBaseTab();
      CRTrackMaterials.register();
      CRBogeyStyles.register();
      CRCreativeModeTabs.register();
      CRItems.register();
      CRSpriteShifts.register();
      CRDisplaySources.register();
      CRDisplayTargets.register();
      CRBlockEntities.register();
      useTracksTab();
      CRBlocks.register();
      RailwaysImpl.platformBasedRegistration();
      usePalettesTab();
      CRPalettes.register();
      CRContainerTypes.register();
      CREntities.register();
      CRSounds.register();
      CRTags.register();
      CREdgePointTypes.register();
      CRSchedule.register();
      CRDataFixers.register();
      CRExtraRegistration.platformSpecificRegistration();
      CasingCollisionUtils.register();
      CRInteractionBehaviours.register();
      CRPortalTracks.register();
      useTracksTab();
      if (shouldRegisterCompatTracks(Mods.HEXCASTING)) {
         HexCastingTrackCompat.register();
      }

      if (shouldRegisterCompatTracks(Mods.BYG)) {
         BygTrackCompat.register();
      }

      if (shouldRegisterCompatTracks(Mods.BLUE_SKIES)) {
         BlueSkiesTrackCompat.register();
      }

      if (shouldRegisterCompatTracks(Mods.TWILIGHTFOREST)) {
         TwilightForestTrackCompat.register();
      }

      if (shouldRegisterCompatTracks(Mods.BIOMESOPLENTY)) {
         BiomesOPlentyTrackCompat.register();
      }

      if (shouldRegisterCompatTracks(Mods.NATURES_SPIRIT)) {
         NaturesSpiritTrackCompat.register();
      }

      if (shouldRegisterCompatTracks(Mods.CREATE_DD)) {
         DreamsAndDesiresTrackCompat.register();
      }

      if (shouldRegisterCompatTracks(Mods.QUARK)) {
         QuarkTrackCompat.register();
      }

      if (shouldRegisterCompatTracks(Mods.TFC)) {
         TFCTrackCompat.register();
      }
   }

   private static boolean shouldRegisterCompatTracks(Mods mod) {
      return GenericTrackCompat.isDataGen() || CRConfigs.getRegisterMissingTracks() || mod.isLoaded;
   }
}

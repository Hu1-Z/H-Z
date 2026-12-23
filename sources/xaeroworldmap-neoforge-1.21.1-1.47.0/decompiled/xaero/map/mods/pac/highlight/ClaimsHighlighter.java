package xaero.map.mods.pac.highlight;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import xaero.lib.client.config.ClientConfigManager;
import xaero.map.WorldMap;
import xaero.map.common.config.option.WorldMapProfiledConfigOptions;
import xaero.map.highlight.ChunkHighlighter;
import xaero.pac.client.claims.api.IClientClaimsManagerAPI;
import xaero.pac.client.claims.api.IClientDimensionClaimsManagerAPI;
import xaero.pac.client.claims.api.IClientRegionClaimsAPI;
import xaero.pac.client.claims.player.api.IClientPlayerClaimInfoAPI;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;
import xaero.pac.common.claims.player.api.IPlayerClaimInfoAPI;
import xaero.pac.common.claims.player.api.IPlayerDimensionClaimsAPI;

public class ClaimsHighlighter extends ChunkHighlighter {
   private final IClientClaimsManagerAPI claimsManager;
   private Component cachedTooltip;
   private IPlayerChunkClaimAPI cachedTooltipFor;
   private String cachedForCustomName;
   private int cachedForClaimsColor;
   private boolean cachedForAnchor;
   private boolean cachedPartyOwned;
   private Component cachedForPartyName;
   private ResourceLocation cachedForDimensionId;
   private boolean cachedForModeratorMode;

   public ClaimsHighlighter(IClientClaimsManagerAPI claimsManager) {
      super(true);
      this.claimsManager = claimsManager;
   }

   @Override
   public boolean regionHasHighlights(ResourceKey<Level> dimension, int regionX, int regionZ) {
      ClientConfigManager configManager = WorldMap.INSTANCE.getConfigs().getClientConfigManager();
      if (!(Boolean)configManager.getEffective(WorldMapProfiledConfigOptions.OPAC_CLAIMS)) {
         return false;
      }

      IClientDimensionClaimsManagerAPI claimsDimension = this.claimsManager.getDimension(dimension.location());
      return claimsDimension == null ? false : claimsDimension.getRegion(regionX, regionZ) != null;
   }

   @Override
   protected int[] getColors(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
      ClientConfigManager configManager = WorldMap.INSTANCE.getConfigs().getClientConfigManager();
      if (!(Boolean)configManager.getEffective(WorldMapProfiledConfigOptions.OPAC_CLAIMS)) {
         return null;
      }

      IPlayerChunkClaimAPI currentClaim = this.claimsManager.get(dimension.location(), chunkX, chunkZ);
      if (currentClaim == null) {
         return null;
      }

      IPlayerClaimInfoAPI playerClaimInfoAPI = this.claimsManager.getPlayerInfo(currentClaim.getPlayerId());
      IPlayerDimensionClaimsAPI playerDimensionClaimsAPI = playerClaimInfoAPI.ensureDimension(dimension.location());
      boolean anchor = playerDimensionClaimsAPI.getAnchors().contains(new ChunkPos(chunkX, chunkZ));
      IPlayerChunkClaimAPI topClaim = anchor ? null : this.claimsManager.get(dimension.location(), chunkX, chunkZ - 1);
      IPlayerChunkClaimAPI rightClaim = anchor ? null : this.claimsManager.get(dimension.location(), chunkX + 1, chunkZ);
      IPlayerChunkClaimAPI bottomClaim = anchor ? null : this.claimsManager.get(dimension.location(), chunkX, chunkZ + 1);
      IPlayerChunkClaimAPI leftClaim = anchor ? null : this.claimsManager.get(dimension.location(), chunkX - 1, chunkZ);
      int claimColor = this.getClaimsColor(currentClaim, dimension.location());
      int claimColorFormatted = (claimColor & 0xFF) << 24 | (claimColor >> 8 & 0xFF) << 16 | (claimColor >> 16 & 0xFF) << 8;
      int fillOpacity = (Integer)configManager.getEffective(WorldMapProfiledConfigOptions.OPAC_CLAIMS_FILL_OPACITY);
      int borderOpacity = (Integer)configManager.getEffective(WorldMapProfiledConfigOptions.OPAC_CLAIMS_BORDER_OPACITY);
      int centerColor = claimColorFormatted | 255 * fillOpacity / 100;
      int sideColor = claimColorFormatted | 255 * borderOpacity / 100;
      this.resultStore[0] = centerColor;
      this.resultStore[1] = topClaim != currentClaim ? sideColor : centerColor;
      this.resultStore[2] = rightClaim != currentClaim ? sideColor : centerColor;
      this.resultStore[3] = bottomClaim != currentClaim ? sideColor : centerColor;
      this.resultStore[4] = leftClaim != currentClaim ? sideColor : centerColor;
      return this.resultStore;
   }

   @Override
   public int[] getChunkHighlitColor(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
      int[] colors = super.getChunkHighlitColor(dimension, chunkX, chunkZ);
      if (colors == null) {
         return null;
      }

      IPlayerChunkClaimAPI currentClaim = this.claimsManager.get(dimension.location(), chunkX, chunkZ);
      IPlayerClaimInfoAPI playerClaimInfoAPI = this.claimsManager.getPlayerInfo(currentClaim.getPlayerId());
      IPlayerDimensionClaimsAPI playerDimensionClaimsAPI = playerClaimInfoAPI.ensureDimension(dimension.location());
      if (!playerDimensionClaimsAPI.getAnchors().contains(new ChunkPos(chunkX, chunkZ))) {
         return colors;
      }

      int claimColor = this.getClaimsColor(currentClaim, dimension.location());
      int claimColorFormatted = (claimColor & 0xFF) << 24 | (claimColor >> 8 & 0xFF) << 16 | (claimColor >> 16 & 0xFF) << 8;
      ClientConfigManager configManager = WorldMap.INSTANCE.getConfigs().getClientConfigManager();
      int borderOpacity = (Integer)configManager.getEffective(WorldMapProfiledConfigOptions.OPAC_CLAIMS_BORDER_OPACITY);
      int sideColor = claimColorFormatted | 255 * borderOpacity / 100;

      for (int i = 6; i < 10; i++) {
         for (int j = 6; j < 10; j++) {
            this.applyAnchorPixel(colors, i, j, sideColor);
         }
      }

      return colors;
   }

   private void applyAnchorPixel(int[] colors, int x, int z, int color) {
      int index = z << 4 | x;
      colors[index] = color;
   }

   @Override
   public int calculateRegionHash(ResourceKey<Level> dimension, int regionX, int regionZ) {
      ClientConfigManager configManager = WorldMap.INSTANCE.getConfigs().getClientConfigManager();
      if (!(Boolean)configManager.getEffective(WorldMapProfiledConfigOptions.OPAC_CLAIMS)) {
         return 0;
      }

      ResourceLocation dimId = dimension.location();
      IClientDimensionClaimsManagerAPI claimsDimension = this.claimsManager.getDimension(dimId);
      if (claimsDimension == null) {
         return 0;
      }

      IClientRegionClaimsAPI claimsRegion = claimsDimension.getRegion(regionX, regionZ);
      if (claimsRegion == null) {
         return 0;
      }

      IClientRegionClaimsAPI topRegion = claimsDimension.getRegion(regionX, regionZ - 1);
      IClientRegionClaimsAPI rightRegion = claimsDimension.getRegion(regionX + 1, regionZ);
      IClientRegionClaimsAPI bottomRegion = claimsDimension.getRegion(regionX, regionZ + 1);
      IClientRegionClaimsAPI leftRegion = claimsDimension.getRegion(regionX - 1, regionZ);
      long accumulator = 0L;
      accumulator = accumulator * 37L + ((Integer)configManager.getEffective(WorldMapProfiledConfigOptions.OPAC_CLAIMS_BORDER_OPACITY)).intValue();
      accumulator = accumulator * 37L + ((Integer)configManager.getEffective(WorldMapProfiledConfigOptions.OPAC_CLAIMS_FILL_OPACITY)).intValue();

      for (int i = 0; i < 32; i++) {
         accumulator = this.accountClaim(dimId, accumulator, topRegion != null ? topRegion.get(i, 31) : null);
         accumulator = this.accountClaim(dimId, accumulator, rightRegion != null ? rightRegion.get(0, i) : null);
         accumulator = this.accountClaim(dimId, accumulator, bottomRegion != null ? bottomRegion.get(i, 0) : null);
         accumulator = this.accountClaim(dimId, accumulator, leftRegion != null ? leftRegion.get(31, i) : null);

         for (int j = 0; j < 32; j++) {
            IPlayerChunkClaimAPI claim = claimsRegion.get(i, j);
            accumulator = this.accountClaim(dimId, accumulator, claim);
            if (claim != null) {
               IPlayerClaimInfoAPI playerClaimInfoAPI = this.claimsManager.getPlayerInfo(claim.getPlayerId());
               IPlayerDimensionClaimsAPI playerDimensionClaimsAPI = playerClaimInfoAPI.ensureDimension(dimension.location());
               int chunkX = regionX << 5 | i;
               int chunkZ = regionZ << 5 | j;
               accumulator *= 37L;
               if (playerDimensionClaimsAPI.getAnchors().contains(new ChunkPos(chunkX, chunkZ))) {
                  accumulator++;
               }
            }
         }
      }

      return (int)(accumulator >> 32) * 37 + (int)(accumulator & -1L);
   }

   private long accountClaim(ResourceLocation dimension, long accumulator, IPlayerChunkClaimAPI claim) {
      if (claim != null) {
         UUID playerId = claim.getPlayerId();
         accumulator += playerId.getLeastSignificantBits();
         accumulator *= 37L;
         accumulator += claim.getPlayerId().getMostSignificantBits();
         accumulator *= 37L;
         accumulator += this.getClaimsColor(claim, dimension);
         accumulator *= 37L;
         accumulator += claim.isForceloadable() ? 1L : 0L;
         accumulator *= 37L;
         accumulator += claim.getSubConfigIndex();
      }

      return accumulator * 37L;
   }

   @Override
   public boolean chunkIsHighlit(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
      return this.claimsManager.get(dimension.location(), chunkX, chunkZ) != null;
   }

   @Override
   public Component getChunkHighlightSubtleTooltip(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
      ResourceLocation dimensionId = dimension.location();
      IPlayerChunkClaimAPI currentClaim = this.claimsManager.get(dimensionId, chunkX, chunkZ);
      if (currentClaim == null) {
         return null;
      }

      UUID currentClaimId = currentClaim.getPlayerId();
      IClientPlayerClaimInfoAPI claimInfo = this.claimsManager.getPlayerInfo(currentClaimId);
      String customName = this.getClaimsCustomName(currentClaim, dimensionId);
      int actualClaimsColor = this.getClaimsColor(currentClaim, dimensionId);
      int claimsColor = actualClaimsColor | 0xFF000000;
      boolean anchor = claimInfo.ensureDimension(dimensionId).getAnchors().contains(new ChunkPos(chunkX, chunkZ));
      boolean partyOwned = claimInfo.isPartyOwned();
      Component partyName = claimInfo.getPartyName();
      boolean moderatorMode = this.claimsManager.isModeratorMode();
      if (!Objects.equals(currentClaim, this.cachedTooltipFor)
         || this.cachedForClaimsColor != claimsColor
         || !Objects.equals(customName, this.cachedForCustomName)
         || anchor != this.cachedForAnchor
         || partyOwned != this.cachedPartyOwned
         || !Objects.equals(partyName, this.cachedForPartyName)
         || !dimensionId.equals(this.cachedForDimensionId)
         || moderatorMode != this.cachedForModeratorMode) {
         this.cachedTooltip = Component.literal(anchor ? "⚓ " : "□ ").withStyle(s -> s.withColor(claimsColor));
         this.cachedTooltip.getSiblings().add(this.claimsManager.getFullName(currentClaim, dimensionId, !moderatorMode).copy().withStyle(ChatFormatting.WHITE));
         this.cachedTooltipFor = currentClaim;
         this.cachedForCustomName = customName;
         this.cachedForClaimsColor = claimsColor;
         this.cachedForAnchor = anchor;
         this.cachedPartyOwned = partyOwned;
         this.cachedForPartyName = partyName;
         this.cachedForDimensionId = dimensionId;
         this.cachedForModeratorMode = moderatorMode;
      }

      return this.cachedTooltip;
   }

   @Override
   public Component getChunkHighlightBluntTooltip(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
      return null;
   }

   @Override
   public void addMinimapBlockHighlightTooltips(List<Component> list, ResourceKey<Level> dimension, int blockX, int blockZ, int width) {
   }

   private String getClaimsCustomName(IPlayerChunkClaimAPI currentClaim, ResourceLocation dimension) {
      return this.claimsManager.getCustomName(currentClaim, dimension);
   }

   private int getClaimsColor(IPlayerChunkClaimAPI currentClaim, ResourceLocation dimension) {
      return this.claimsManager.getColor(currentClaim, dimension);
   }
}

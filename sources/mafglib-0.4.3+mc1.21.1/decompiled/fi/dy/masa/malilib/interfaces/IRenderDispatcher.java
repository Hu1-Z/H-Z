package fi.dy.masa.malilib.interfaces;

public interface IRenderDispatcher {
   void registerGameOverlayRenderer(IRenderer var1);

   void registerTooltipLastRenderer(IRenderer var1);

   void registerWorldLastRenderer(IRenderer var1);
}

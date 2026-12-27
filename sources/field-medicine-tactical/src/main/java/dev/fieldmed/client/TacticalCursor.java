package dev.fieldmed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

/** Restore once after a deliberate tab transition, never while playing. */
final class TacticalCursor {
    private static double x,y;
    private static long expires;
    private static Screen source;
    private TacticalCursor(){}
    static void remember(Screen from){
        Minecraft mc=Minecraft.getInstance();
        if(mc.screen!=from||from==null)return;
        x=mc.mouseHandler.xpos()/Math.max(1,mc.getWindow().getScreenWidth());
        y=mc.mouseHandler.ypos()/Math.max(1,mc.getWindow().getScreenHeight());
        source=from;expires=System.nanoTime()+2_000_000_000L;
    }
    static void restore(Screen to){
        if(expires==0||to==source)return;
        long deadline=expires;expires=0;source=null;
        Minecraft mc=Minecraft.getInstance();
        if(System.nanoTime()>deadline||mc.screen!=to)return;
        GLFW.glfwSetCursorPos(mc.getWindow().getWindow(),
            Math.clamp(x,0,1)*mc.getWindow().getScreenWidth(),
            Math.clamp(y,0,1)*mc.getWindow().getScreenHeight());
    }
}

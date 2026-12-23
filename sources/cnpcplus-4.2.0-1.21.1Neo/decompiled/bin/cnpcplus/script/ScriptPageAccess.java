package bin.cnpcplus.script;

import javax.script.ScriptEngine;
import noppes.npcs.controllers.IScriptHandler;

public interface ScriptPageAccess {
   ScriptPageState cnpcplus$pageState();

   IScriptHandler cnpcplus$handler();

   ScriptEngine cnpcplus$engine();

   void cnpcplus$resetExecutor();
}

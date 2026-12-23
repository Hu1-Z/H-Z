package com.atsuishio.superbwarfare.sound

import com.atsuishio.superbwarfare.Mod
import io.netty.util.internal.PlatformDependent
import java.nio.file.Files
import java.nio.file.Path
import org.lwjgl.system.APIUtil
import org.lwjgl.system.FunctionProvider
import org.lwjgl.system.JNI
import org.lwjgl.system.MemoryUtil

public object SoundLimit {
   @JvmField
   public final var maxSourcesCount: Int = 4096
      private set

   @JvmField
   public final var maxStreamingSources: Int = 64
      private set

   private final var injected: Boolean

   public fun init() {
      if (!injected) {
         injected = true

         try {
            val e: java.lang.String = "[general]\nsources = ${maxSourcesCount}\n"
            val tempFile: Path = Files.createTempFile("sbw-openal", ".conf")
            Files.writeString(tempFile, e)
            Runtime.getRuntime().addShutdownHook(Thread({ 
               try {
                  Files.deleteIfExists(`$tempFile`)
               } catch (var2: java.lang.Throwable) {
               }
            }))
            val envString: java.lang.String = "ALSOFT_CONF=${tempFile.toAbsolutePath()}"
            Mod.LOGGER.info("Setting ALSOFT_CONF via native putenv: {}", envString)
            val result: Int = JNI.invokePI(
               MemoryUtil.memAddress(MemoryUtil.memASCII(envString)),
               APIUtil.apiGetFunctionAddress(
                  APIUtil.apiCreateLibrary(
                     if (PlatformDependent.isWindows()) "msvcrt.dll" else (if (PlatformDependent.isOsx()) "libSystem.dylib" else "libc.so.6")
                  ) as FunctionProvider,
                  if (PlatformDependent.isWindows()) "_putenv" else "putenv"
               )
            )
            if (result != 0) {
               Mod.LOGGER.error("putenv failed with error code: {}", result)
            } else {
               Mod.LOGGER.info("ALSOFT_CONF set successfully")
            }
         } catch (var11: java.lang.Throwable) {
            Mod.LOGGER.error("Failed to set ALSOFT_CONF, sound limit may not increase", var11)
         }
      }
   }
}

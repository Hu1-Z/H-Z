package hz.performance.profile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Objects;

/** Persist the requested startup state in a separate file. */
public final class OptimizationSwitchStore {
    private final Path file;
    private final boolean disabledAtStartup;
    private volatile boolean requested;
    public OptimizationSwitchStore(Path path) {
        file=Objects.requireNonNull(path).toAbsolutePath();
        disabledAtStartup=read(file);
        requested=disabledAtStartup;
    }
    static boolean read(Path path) {
        try {
            if(Files.notExists(path))return false;
            String value=Files.readString(path,StandardCharsets.UTF_8).trim();
            // Fail closed on malformed config to allow recovery from bad mixins.
            return !"false".equalsIgnoreCase(value);
        } catch(IOException | SecurityException e){return true;}
    }
    public boolean disabledAtStartup(){return disabledAtStartup;}
    public boolean requested(){return requested;}
    public void request(boolean value){requested=value;}
    public boolean restartRequired(){return requested!=disabledAtStartup;}
    public synchronized void save() throws IOException {
        Path dir=file.getParent();
        Files.createDirectories(dir);
        Path tmp=Files.createTempFile(dir,"hz-master-",".tmp");
        try {
            Files.writeString(tmp,Boolean.toString(requested)+"\n",StandardCharsets.UTF_8);
            try {Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
        } finally {Files.deleteIfExists(tmp);}
    }
}

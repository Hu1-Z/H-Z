package hz.performance.profile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.Objects;

/** Independent of the renderer and other mods. Atomic replacement of our own config only. */
public final class ProfileStore {
    private final Path file;
    private volatile VisualProfile value;
    public ProfileStore(Path file) {
        this.file = Objects.requireNonNull(file).toAbsolutePath();
        this.value = read(file);
    }
    static VisualProfile read(Path file) {
        if (Files.notExists(file)) return VisualProfile.BALANCED;
        try {
            return VisualProfile.valueOf(Files.readString(file, StandardCharsets.UTF_8).trim());
        } catch (IOException | IllegalArgumentException e) {
            // Recover safely from a corrupted or incompatible setting.
            return VisualProfile.QUALITY;
        }
    }
    public VisualProfile get() { return value; }
    public void set(VisualProfile profile) { value = Objects.requireNonNull(profile); }

    public synchronized void save() throws IOException {
        Path dir = file.getParent();
        Files.createDirectories(dir);
        Path tmp = Files.createTempFile(dir,"hz-visual-",".tmp");
        try {
            Files.writeString(tmp,value.name()+"\n", StandardCharsets.UTF_8);
            try {
                Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(tmp); }
    }
}

package service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

public class DirectoryWatcherService {

    public Path waitForNewestExe(Path folder, Path bootstrapExe, long timeoutMillis) throws Exception {
        long start = System.currentTimeMillis();

        while (System.currentTimeMillis() - start < timeoutMillis) {
            Optional<Path> exe = findNewestExe(folder, bootstrapExe);
            if (exe.isPresent()) {
                return exe.get();
            }
            Thread.sleep(2000);
        }

        throw new RuntimeException("Khong tim thay file EXE moi trong thu muc: " + folder);
    }

    public Optional<Path> findNewestExe(Path folder, Path bootstrapExe) throws IOException {
        if (folder == null || !Files.exists(folder) || !Files.isDirectory(folder)) {
            return Optional.empty();
        }

        try (Stream<Path> stream = Files.walk(folder)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".exe"))
                    .filter(p -> bootstrapExe == null || !p.toAbsolutePath().equals(bootstrapExe.toAbsolutePath()))
                    .max(Comparator.comparingLong(this::lastModifiedSafe));
        }
    }

    private long lastModifiedSafe(Path path) {
        try {
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException e) {
            return 0L;
        }
    }
}
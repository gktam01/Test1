package service;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

public class DownloadStateWatcherService {

    public void waitForFolderStable(Path folder, long stableMillis, long timeoutMillis) throws Exception {
        if (folder == null) {
            throw new RuntimeException("Folder null.");
        }

        long start = System.currentTimeMillis();
        long lastSize = -1;
        long stableStart = -1;

        while (System.currentTimeMillis() - start < timeoutMillis) {
            long currentSize = getFolderSize(folder);

            if (currentSize == lastSize && currentSize > 0) {
                if (stableStart < 0) {
                    stableStart = System.currentTimeMillis();
                }

                if (System.currentTimeMillis() - stableStart >= stableMillis) {
                    return;
                }
            } else {
                stableStart = -1;
                lastSize = currentSize;
            }

            Thread.sleep(3000);
        }

        throw new RuntimeException("Thu muc tai khong on dinh trong thoi gian cho phep.");
    }

    public long getFolderSize(Path folder) throws IOException {
        if (!Files.exists(folder) || !Files.isDirectory(folder)) {
            return 0L;
        }

        try (Stream<Path> stream = Files.walk(folder)) {
            return stream
                    .filter(Files::isRegularFile)
                    .mapToLong(this::fileSizeSafe)
                    .sum();
        }
    }

    private long fileSizeSafe(Path path) {
        try {
            return Files.size(path);
        } catch (IOException e) {
            return 0L;
        }
    }
}
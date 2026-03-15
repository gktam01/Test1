package service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class CmdLogWindowService {

    public Path createLogFile(String appName) throws Exception {
        String safeName = appName.replaceAll("[^a-zA-Z0-9-_]", "_");
        Path logFile = Path.of(
                System.getProperty("java.io.tmpdir"),
                safeName + "_install_log.txt"
        );

        Files.writeString(
                logFile,
                "=== Nhat ky cai dat " + appName + " ===" + System.lineSeparator()
                        + "====================================" + System.lineSeparator(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );

        return logFile;
    }

    public void openCmdViewer(Path logFile, String appName) throws IOException {
        String logPath = logFile.toAbsolutePath().toString();
        String title = "Cai dat - " + appName;

        String cmdLine =
                "start \"" + title + "\" cmd /k chcp 65001 ^& powershell -NoProfile -Command " +
                "\"Get-Content -Encoding UTF8 -Path '" + logPath + "' -Wait\"";

        new ProcessBuilder("cmd.exe", "/c", cmdLine).start();
    }

    public void appendLog(Path logFile, String message) throws Exception {
        Files.writeString(
                logFile,
                message + System.lineSeparator(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }
}

package service;

import model.SoftwareItem;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class DownloadInstallService {

    private final DecimalFormat df = new DecimalFormat("#0.00");

    public Path downloadFileWithProgress(String fileUrl, String outputFileName) throws Exception {
        printLine("");
        printLine("========================================");
        printLine("Bat dau xu ly: " + outputFileName);
        printLine("========================================");
        printLine("[TRANG THAI] Dang ket noi may chu...");

        URL url = URI.create(fileUrl).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(60000);

        int responseCode = conn.getResponseCode();
        if (responseCode < 200 || responseCode >= 300) {
            throw new RuntimeException("Tai that bai. HTTP " + responseCode);
        }

        long totalBytes = conn.getContentLengthLong();
        Path output = Path.of(System.getProperty("java.io.tmpdir"), outputFileName);

        printLine("[TRANG THAI] Bat dau tai: " + outputFileName);

        long downloaded = 0;
        long startTime = System.nanoTime();
        long lastPrintTime = startTime;
        long lastDownloaded = 0;

        try (InputStream in = conn.getInputStream();
             OutputStream out = Files.newOutputStream(output)) {

            byte[] buffer = new byte[8192];
            int len;

            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
                downloaded += len;

                long now = System.nanoTime();
                double secondsSinceLastPrint = (now - lastPrintTime) / 1_000_000_000.0;

                if (secondsSinceLastPrint >= 0.20) {
                    double instantSpeed = (downloaded - lastDownloaded) / secondsSinceLastPrint;
                    printProgress(downloaded, totalBytes, instantSpeed);

                    lastPrintTime = now;
                    lastDownloaded = downloaded;
                }
            }
        }

        double totalSeconds = (System.nanoTime() - startTime) / 1_000_000_000.0;
        double avgSpeed = totalSeconds > 0 ? downloaded / totalSeconds : 0;

        printProgress(downloaded, totalBytes, avgSpeed);
        System.out.println();
        printLine("[OK] Tai hoan tat: " + output.toAbsolutePath());

        return output;
    }

    public void installSoftware(Path installerPath, SoftwareItem item) throws Exception {
        if (installerPath == null || !Files.exists(installerPath)) {
            throw new RuntimeException("Khong tim thay file cai dat.");
        }

        printLine("[TRANG THAI] Dang cai dat: " + item.getName());

        String type = item.getInstallerType() == null ? "exe" : item.getInstallerType().toLowerCase();

        if ("msi".equals(type)) {
            installMsi(installerPath, item.getInstallArgs());
        } else {
            installExe(installerPath, item.getInstallArgs());
        }

        printLine("[OK] Da chay bo cai: " + item.getName());
    }

    private void installExe(Path installerPath, String... args) throws Exception {
        List<String> command = new ArrayList<>();
        command.add(installerPath.toString());

        if (args != null) {
            for (String arg : args) {
                if (arg != null && !arg.isBlank()) {
                    command.add(arg);
                }
            }
        }

        Process process = new ProcessBuilder(command).start();
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException("Cai dat EXE that bai. Ma loi: " + exitCode);
        }
    }

    private void installMsi(Path installerPath, String... args) throws Exception {
        List<String> command = new ArrayList<>();
        command.add("msiexec");
        command.add("/i");
        command.add(installerPath.toString());

        if (args != null) {
            for (String arg : args) {
                if (arg != null && !arg.isBlank()) {
                    command.add(arg);
                }
            }
        }

        Process process = new ProcessBuilder(command).start();
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException("Cai dat MSI that bai. Ma loi: " + exitCode);
        }
    }

    public void downloadAndInstall(SoftwareItem item) throws Exception {
        Path file = downloadFileWithProgress(item.getDownloadUrl(), item.getFileName());
        printLine("[OK] Tai xong, chuyen sang cai dat...");
        installSoftware(file, item);
        printLine("[OK] Cai dat hoan tat: " + item.getName());
    }

    private void printLine(String text) {
        System.out.println(text);
    }

    private void printProgress(long downloaded, long total, double speedBytesPerSec) {
        String percentText = total > 0
                ? df.format((downloaded * 100.0) / total) + "%"
                : "??%";

        String downloadedText = formatBytes(downloaded);
        String totalText = total > 0 ? formatBytes(total) : "Khong ro";
        String speedText = formatBytes((long) speedBytesPerSec) + "/s";
        String etaText = estimateEta(downloaded, total, speedBytesPerSec);

        String progressBar = buildProgressBar(downloaded, total, 32);

        String line = "[TAI] " + progressBar
                + " " + padRight(percentText, 7)
                + " | " + padRight(downloadedText + " / " + totalText, 24)
                + " | Toc do: " + padRight(speedText, 10)
                + " | ETA: " + etaText + "   ";

        System.out.print("\r" + line);
    }

    private String buildProgressBar(long downloaded, long total, int width) {
        if (total <= 0) {
            return "[" + "-".repeat(width) + "]";
        }

        int filled = (int) Math.round((downloaded * 1.0 / total) * width);
        if (filled < 0) filled = 0;
        if (filled > width) filled = width;

        return "[" + "#".repeat(filled) + "-".repeat(width - filled) + "]";
    }

    private String estimateEta(long downloaded, long total, double speedBytesPerSec) {
        if (total <= 0 || speedBytesPerSec <= 0) {
            return "--";
        }

        long remaining = total - downloaded;
        if (remaining <= 0) {
            return "0s";
        }

        long seconds = (long) Math.ceil(remaining / speedBytesPerSec);

        if (seconds < 60) {
            return seconds + "s";
        }

        long minutes = seconds / 60;
        long secs = seconds % 60;
        return minutes + "m " + secs + "s";
    }

    private String padRight(String s, int length) {
        if (s.length() >= length) {
            return s;
        }
        return s + " ".repeat(length - s.length());
    }

    private String formatBytes(long bytes) {
        if (bytes <= 0) return "0 B";
        double kb = 1024.0;
        double mb = kb * 1024;
        double gb = mb * 1024;

        if (bytes >= gb) return df.format(bytes / gb) + " GB";
        if (bytes >= mb) return df.format(bytes / mb) + " MB";
        if (bytes >= kb) return df.format(bytes / kb) + " KB";
        return bytes + " B";
    }
}

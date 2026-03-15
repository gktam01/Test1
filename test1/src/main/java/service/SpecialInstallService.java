package service;

import model.InstallerProfile;
import model.SoftwareItem;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SpecialInstallService {

    private final DownloadStateWatcherService stateWatcherService = new DownloadStateWatcherService();
    private final AutoInstallerEngine autoInstallerEngine = new AutoInstallerEngine();

    public void installBootstrapSoftware(Path bootstrapExe, SoftwareItem item) throws Exception {
        if (bootstrapExe == null || !Files.exists(bootstrapExe)) {
            throw new RuntimeException("Khong tim thay file bootstrap installer.");
        }

        if (item.getDownloadFolder() == null || item.getDownloadFolder().isBlank()) {
            throw new RuntimeException("Chua cau hinh downloadFolder cho app bootstrap.");
        }

        InstallerProfile profile = item.getInstallerProfile();
        if (profile == null) {
            throw new RuntimeException("Bootstrap app chua co installerProfile.");
        }

        Path downloadFolder = Path.of(item.getDownloadFolder());

        System.out.println("[BOOTSTRAP] Dang mo installer dau tien...");
        Process firstProcess = new ProcessBuilder(bootstrapExe.toString()).start();

        Thread.sleep(profile.getInitialWaitMillis());

        System.out.println("[BOOTSTRAP] Dang xu ly cua so installer...");
        autoInstallerEngine.processInstallerWindow(item);

        System.out.println("[BOOTSTRAP] Dang doi thu muc tai bat dau co du lieu...");
        waitUntilFolderHasContent(downloadFolder, 120000);

        System.out.println("[BOOTSTRAP] Dang doi du lieu tai xong...");
        stateWatcherService.waitForFolderStable(
                downloadFolder,
                profile.getStableWaitMillis(),
                profile.getTimeoutMillis()
        );

        System.out.println("[BOOTSTRAP] Thu muc da on dinh. Dang xu ly cua so lan cuoi...");
        autoInstallerEngine.processInstallerWindow(item);

        try {
            firstProcess.waitFor();
        } catch (Exception ignored) {
        }
    }

    public void installNormalSoftware(Path installerExe, SoftwareItem item) throws Exception {
        if (installerExe == null || !Files.exists(installerExe)) {
            throw new RuntimeException("Khong tim thay file installer.");
        }

        List<String> command = new ArrayList<>();
        command.add(installerExe.toString());

        if (item.getInstallArgs() != null) {
            for (String arg : item.getInstallArgs()) {
                if (arg != null && !arg.isBlank()) {
                    command.add(arg);
                }
            }
        }

        Process process = new ProcessBuilder(command).start();

        if (item.getInstallerProfile() != null) {
            Thread.sleep(item.getInstallerProfile().getInitialWaitMillis());
            autoInstallerEngine.processInstallerWindow(item);
        }

        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException("Cai dat that bai. Ma loi: " + exitCode);
        }
    }

    private void waitUntilFolderHasContent(Path folder, long timeoutMillis) throws Exception {
        long start = System.currentTimeMillis();

        while (System.currentTimeMillis() - start < timeoutMillis) {
            if (Files.exists(folder) && Files.isDirectory(folder)) {
                try (var stream = Files.walk(folder)) {
                    long count = stream.filter(Files::isRegularFile).count();
                    if (count > 0) {
                        return;
                    }
                }
            }
            Thread.sleep(2000);
        }

        throw new RuntimeException("Thu muc tai khong xuat hien du lieu sau khi bam buoc dau.");
    }
}
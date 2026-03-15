package service;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import model.InstalledApp;

public class WindowsToolService {

    public void openUrl(String url) {
        try {
            if (!Desktop.isDesktopSupported()) {
                throw new RuntimeException("Desktop không được hỗ trợ.");
            }
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            throw new RuntimeException("Không mở được liên kết: " + e.getMessage(), e);
        }
    }

    public void openWindowsUninstallTool() throws Exception {
        new ProcessBuilder("control", "appwiz.cpl").start();
    }

    public boolean isTpmEnabled() {
        try {
            Process process = new ProcessBuilder("powershell", "-Command",
                    "Get-Tpm | Select-Object -ExpandProperty TpmPresent").start();
            String output = readProcessOutput(process);
            return output.toLowerCase().contains("true");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isVirtualizationEnabled() {
        try {
            Process process = new ProcessBuilder("cmd", "/c", "systeminfo").start();
            String output = readProcessOutput(process).toLowerCase();
            return output.contains("virtualization enabled in firmware: yes")
                    || output.contains("ảo hóa được bật trong chương trình cơ sở: có")
                    || output.contains("hyper-v requirements");
        } catch (Exception e) {
            return false;
        }
    }

    public String cleanTempFiles() throws Exception {
        String tempPath = System.getenv("TEMP");
        if (tempPath == null || tempPath.isBlank()) {
            throw new RuntimeException("Không tìm thấy thư mục TEMP.");
        }

        File tempDir = new File(tempPath);
        int deletedCount = 0;
        long deletedBytes = 0;

        try (Stream<java.nio.file.Path> walk = Files.walk(tempDir.toPath())) {
            List<java.nio.file.Path> paths = walk.sorted(Comparator.reverseOrder()).toList();
            for (java.nio.file.Path path : paths) {
                try {
                    if (Files.isRegularFile(path)) {
                        deletedBytes += Files.size(path);
                        Files.deleteIfExists(path);
                        deletedCount++;
                    } else if (!path.equals(tempDir.toPath())) {
                        Files.deleteIfExists(path);
                    }
                } catch (Exception ignored) {
                }
            }
        }

        return " Đã xóa khoảng " + deletedCount + " file\n💽 Giải phóng gần đúng: " + deletedBytes + " bytes";
    }

    public List<String> getInstalledApps() throws Exception {
        List<String> result = new ArrayList<>();
        for (InstalledApp app : getInstalledAppsDetailed()) {
            if (app.getName() != null && !app.getName().isBlank() && !result.contains(app.getName())) {
                result.add(app.getName());
            }
        }
        result.sort(String::compareToIgnoreCase);
        return result;
    }

    public List<InstalledApp> getInstalledAppsDetailed() throws Exception {
        Map<String, InstalledApp> map = new LinkedHashMap<>();

        String[] roots = new String[] {
                "HKLM\\Software\\Microsoft\\Windows\\CurrentVersion\\Uninstall",
                "HKLM\\Software\\WOW6432Node\\Microsoft\\Windows\\CurrentVersion\\Uninstall",
                "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Uninstall"
        };

        for (String root : roots) {
            readUninstallKey(root, map);
        }

        return new ArrayList<>(map.values());
    }

    private void readUninstallKey(String root, Map<String, InstalledApp> out) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(
                "reg", "query",
                root,
                "/s",
                "/v", "DisplayName",
                "/v", "UninstallString",
                "/v", "QuietUninstallString"
        );

        Process process = pb.start();

        String currentName = null;
        String currentUninstall = null;
        String currentQuiet = null;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                if (!line.startsWith(" ") && line.contains("\\") && !line.contains("REG_")) {
                    if (currentName != null && !currentName.isBlank()) {
                        InstalledApp app = new InstalledApp(currentName, currentUninstall, currentQuiet);
                        out.putIfAbsent(currentName, app);
                    }
                    currentName = null;
                    currentUninstall = null;
                    currentQuiet = null;
                    continue;
                }

                String trimmed = line.trim();
                if (trimmed.startsWith("DisplayName")) {
                    currentName = parseRegValue(trimmed);
                } else if (trimmed.startsWith("UninstallString")) {
                    currentUninstall = parseRegValue(trimmed);
                } else if (trimmed.startsWith("QuietUninstallString")) {
                    currentQuiet = parseRegValue(trimmed);
                }
            }
        }

        if (currentName != null && !currentName.isBlank()) {
            InstalledApp app = new InstalledApp(currentName, currentUninstall, currentQuiet);
            out.putIfAbsent(currentName, app);
        }

        process.waitFor();
    }

    private String parseRegValue(String line) {
        String[] parts = line.split("\\s{2,}");
        if (parts.length >= 3) {
            return parts[parts.length - 1].trim();
        }
        return "";
    }

    public void showInstalledAppsDialog(Component parent) throws Exception {
        List<String> apps = getInstalledApps();
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));

        StringBuilder sb = new StringBuilder();
        for (String app : apps) {
            sb.append("📦 ").append(app).append("\n");
        }
        area.setText(sb.length() == 0 ? "Không có dữ liệu." : sb.toString());

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        JOptionPane.showMessageDialog(parent, scrollPane, "Danh sách phần mềm", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showUninstallDialog(Component parent) throws Exception {
        List<InstalledApp> apps = getInstalledAppsDetailed();
        if (apps.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "KhÃ´ng tÃ¬m tháº¥y pháº§n má»m cÃ i Ä‘áº·t.");
            return;
        }

        String[] names = apps.stream()
                .map(InstalledApp::getName)
                .filter(n -> n != null && !n.isBlank())
                .distinct()
                .sorted(String::compareToIgnoreCase)
                .toArray(String[]::new);

        String choice = (String) JOptionPane.showInputDialog(
                parent,
                "Chá»n pháº§n má»m Ä‘á»ƒ gá»¡:",
                "Gá»¡ cÃ i Ä‘áº·t",
                JOptionPane.PLAIN_MESSAGE,
                null,
                names,
                names[0]
        );

        if (choice == null) {
            return;
        }

        InstalledApp selected = apps.stream()
                .filter(a -> choice.equalsIgnoreCase(a.getName()))
                .findFirst()
                .orElse(null);

        if (selected == null) {
            JOptionPane.showMessageDialog(parent, "KhÃ´ng tÃ¬m tháº¥y thÃ´ng tin gá»¡ cÃ i Ä‘áº·t.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                parent,
                "Báº¡n cháº¯c cháº¯n muá»‘n gá»¡ " + selected.getName() + " ?",
                "XÃ¡c nháº­n",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String cmd = buildUninstallCommand(selected);
        if (cmd == null || cmd.isBlank()) {
            JOptionPane.showMessageDialog(parent, "KhÃ´ng cÃ³ lá»‡nh gá»¡ cÃ i Ä‘áº·t cho á»©ng dá»¥ng nÃ y.");
            return;
        }

        try {
            new ProcessBuilder("cmd.exe", "/c", cmd).start();
            JOptionPane.showMessageDialog(parent, "Äang cháº¡y gá»¡ cÃ i Ä‘áº·t: " + selected.getName());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "Lá»—i gá»¡ cÃ i Ä‘áº·t: " + e.getMessage(), "Lá»—i", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String buildUninstallCommand(InstalledApp app) {
        String quiet = app.getQuietUninstallString();
        if (quiet != null && !quiet.isBlank()) {
            return quiet;
        }

        String uninstall = app.getUninstallString();
        if (uninstall == null || uninstall.isBlank()) {
            return null;
        }

        String normalized = uninstall;
        if (normalized.toLowerCase().contains("msiexec")) {
            normalized = normalized.replace("/I", "/X").replace("/i", "/x");
        }

        return normalized;
    }

    private String readProcessOutput(Process process) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }
}

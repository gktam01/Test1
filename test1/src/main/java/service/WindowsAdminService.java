package service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class WindowsAdminService {

    public void setTimeZoneGmt7() throws Exception {
        runCommand("tzutil", "/s", "SE Asia Standard Time");
    }

    public void showThisPcIcon() throws Exception {
        runCommand("reg", "add",
                "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\HideDesktopIcons\\NewStartPanel",
                "/v", "{20D04FE0-3AEA-1069-A2D8-08002B30309D}",
                "/t", "REG_DWORD",
                "/d", "0",
                "/f");
    }

    public void setDateFormatDdMMyyyy() throws Exception {
        runCommand("reg", "add",
                "HKCU\\Control Panel\\International",
                "/v", "sShortDate",
                "/t", "REG_SZ",
                "/d", "dd/MM/yyyy",
                "/f");
    }

    public void setSleepMinutes(int minutes) throws Exception {
        runCommand("powercfg", "/change", "standby-timeout-ac", String.valueOf(minutes));
    }

    public void setDisplayOffMinutes(int minutes) throws Exception {
        runCommand("powercfg", "/change", "monitor-timeout-ac", String.valueOf(minutes));
    }

    public void renamePc(String newName) throws Exception {
        if (newName == null || newName.isBlank()) {
            throw new RuntimeException("Tên PC không được để trống.");
        }

        String command = "Rename-Computer -NewName \"" + escapePowerShell(newName) + "\" -Force";
        runPowerShell(command);
    }

    public void renameUserDisplay(String newName) throws Exception {
        if (newName == null || newName.isBlank()) {
            throw new RuntimeException("Tên user không được để trống.");
        }

        String currentUser = System.getProperty("user.name");
        String command =
                "$u = Get-LocalUser -Name \"" + escapePowerShell(currentUser) + "\"; " +
                "if ($u) { $u | Rename-LocalUser -NewName \"" + escapePowerShell(newName) + "\" }";
        runPowerShell(command);
    }

    public void setWorkgroup(String workgroup) throws Exception {
        if (workgroup == null || workgroup.isBlank()) {
            throw new RuntimeException("Tên workgroup không được để trống.");
        }

        String command = "Add-Computer -WorkGroupName \"" + escapePowerShell(workgroup) + "\" -Force";
        runPowerShell(command);
    }

    public String runCommand(String... cmd) throws Exception {
        Process process = new ProcessBuilder(cmd).redirectErrorStream(true).start();

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }

        int exit = process.waitFor();
        if (exit != 0) {
            throw new RuntimeException(sb.toString().isBlank() ? "Lệnh thực thi thất bại." : sb.toString());
        }
        return sb.toString();
    }

    public String runPowerShell(String script) throws Exception {
        return runCommand("powershell", "-ExecutionPolicy", "Bypass", "-Command", script);
    }

    private String escapePowerShell(String value) {
        return value.replace("\"", "`\"");
    }
}

package service;

import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class InstallerAutomationService {

    public void pressEnterMultipleTimes(int times, long delayMs) throws Exception {
        if (times <= 0) {
            return;
        }

        Robot robot = new Robot();
        robot.setAutoDelay((int) delayMs);

        for (int i = 0; i < times; i++) {
            robot.keyPress(KeyEvent.VK_ENTER);
            robot.keyRelease(KeyEvent.VK_ENTER);
            Thread.sleep(delayMs);
        }
    }

    public void pressSingleEnter(long delayMs) throws Exception {
        Robot robot = new Robot();
        robot.setAutoDelay((int) delayMs);
        robot.keyPress(KeyEvent.VK_ENTER);
        robot.keyRelease(KeyEvent.VK_ENTER);
    }

    public boolean activateWindowByTitleContains(String titleKeyword) throws Exception {
        String script =
                "$sig = '[DllImport(\"user32.dll\")] public static extern bool ShowWindowAsync(IntPtr hWnd, int nCmdShow);" +
                "[DllImport(\"user32.dll\")] public static extern bool SetForegroundWindow(IntPtr hWnd);'; " +
                "Add-Type -MemberDefinition $sig -Name Win32Show -Namespace Native; " +
                "$p = Get-Process | Where-Object { $_.MainWindowTitle -like '*" + escapePs(titleKeyword) + "*' -and $_.MainWindowHandle -ne 0 } | Select-Object -First 1; " +
                "if (-not $p) { 'NOT_FOUND'; exit } " +
                "[Native.Win32Show]::ShowWindowAsync($p.MainWindowHandle, 9) | Out-Null; " +
                "Start-Sleep -Milliseconds 500; " +
                "[Native.Win32Show]::SetForegroundWindow($p.MainWindowHandle) | Out-Null; " +
                "'OK'";

        String output = runPowerShell(script).trim();
        return output.contains("OK");
    }

    private String runPowerShell(String script) throws Exception {
        Process process = new ProcessBuilder(
                "powershell",
                "-NoProfile",
                "-ExecutionPolicy", "Bypass",
                "-Command",
                script
        ).redirectErrorStream(true).start();

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }

        process.waitFor();
        return sb.toString();
    }

    private String escapePs(String s) {
        return s.replace("'", "''");
    }
}
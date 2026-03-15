package service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class InstallerWindowWatcherService {

    public boolean waitAndClickButtonByWindowTitle(String windowTitleKeyword, long timeoutMillis, String... buttonNames) throws Exception {
        long start = System.currentTimeMillis();

        while (System.currentTimeMillis() - start < timeoutMillis) {
            for (String buttonName : buttonNames) {
                if (buttonName == null || buttonName.isBlank()) {
                    continue;
                }

                boolean clicked = tryClickButtonByWindowTitle(windowTitleKeyword, buttonName);
                if (clicked) {
                    return true;
                }
            }

            Thread.sleep(3000);
        }

        return false;
    }

    private boolean tryClickButtonByWindowTitle(String windowTitleKeyword, String buttonName) throws Exception {
        String ps = buildClickScriptByWindowTitle(windowTitleKeyword, buttonName);
        String output = runPowerShell(ps).trim();
        return output.equalsIgnoreCase("CLICKED");
    }

    private String buildClickScriptByWindowTitle(String windowTitleKeyword, String buttonName) {
        String escapedTitle = escapePs(windowTitleKeyword);
        String escapedButton = escapePs(buttonName);

        return ""
                + "Add-Type -AssemblyName UIAutomationClient; "
                + "Add-Type -AssemblyName UIAutomationTypes; "
                + "$p = Get-Process | Where-Object { $_.MainWindowTitle -like '*" + escapedTitle + "*' -and $_.MainWindowHandle -ne 0 } | Select-Object -First 1; "
                + "if (-not $p) { 'NOT_FOUND'; exit } "
                + "$root = [System.Windows.Automation.AutomationElement]::FromHandle($p.MainWindowHandle); "
                + "$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::Button); "
                + "$buttons = $root.FindAll([System.Windows.Automation.TreeScope]::Descendants, $cond); "
                + "$target = $null; "
                + "foreach ($b in $buttons) { "
                + "  try { "
                + "    if ($b.Current.Name -and $b.Current.Name.Trim().ToLower() -eq '" + escapedButton.toLowerCase() + "') { $target = $b; break } "
                + "  } catch {} "
                + "} "
                + "if (-not $target) { 'NOT_FOUND'; exit } "
                + "try { "
                + "  $pattern = $target.GetCurrentPattern([System.Windows.Automation.InvokePattern]::Pattern); "
                + "  $pattern.Invoke(); "
                + "  'CLICKED' "
                + "} catch { "
                + "  'NOT_FOUND' "
                + "}";
    }

    public String dumpButtonNamesByWindowTitle(String windowTitleKeyword) throws Exception {
        String escapedTitle = escapePs(windowTitleKeyword);

        String ps = ""
                + "Add-Type -AssemblyName UIAutomationClient; "
                + "Add-Type -AssemblyName UIAutomationTypes; "
                + "$p = Get-Process | Where-Object { $_.MainWindowTitle -like '*" + escapedTitle + "*' -and $_.MainWindowHandle -ne 0 } | Select-Object -First 1; "
                + "if (-not $p) { 'NO_WINDOW'; exit } "
                + "$root = [System.Windows.Automation.AutomationElement]::FromHandle($p.MainWindowHandle); "
                + "$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::Button); "
                + "$buttons = $root.FindAll([System.Windows.Automation.TreeScope]::Descendants, $cond); "
                + "$names = @(); "
                + "foreach ($b in $buttons) { try { if ($b.Current.Name) { $names += $b.Current.Name } } catch {} } "
                + "$names -join ' | '";

        return runPowerShell(ps).trim();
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
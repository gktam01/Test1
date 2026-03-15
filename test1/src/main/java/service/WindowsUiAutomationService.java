package service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class WindowsUiAutomationService {

    public boolean clickButtonByWindowTitle(String windowTitleKeyword, String... buttonTexts) throws Exception {
        for (String text : buttonTexts) {
            if (text == null || text.isBlank()) {
                continue;
            }

            String script = buildClickButtonScript(windowTitleKeyword, text);
            String output = runPowerShell(script).trim();
            if (output.equalsIgnoreCase("CLICKED")) {
                return true;
            }
        }
        return false;
    }

    public boolean uncheckBadCheckboxes(String windowTitleKeyword, String... badTexts) throws Exception {
        boolean changed = false;

        for (String text : badTexts) {
            if (text == null || text.isBlank()) {
                continue;
            }

            String script = buildUncheckCheckboxScript(windowTitleKeyword, text);
            String output = runPowerShell(script).trim();
            if (output.equalsIgnoreCase("UNCHECKED")) {
                changed = true;
            }
        }

        return changed;
    }

    public String dumpButtons(String windowTitleKeyword) throws Exception {
        String script =
                "Add-Type -AssemblyName UIAutomationClient; " +
                "Add-Type -AssemblyName UIAutomationTypes; " +
                "$p = Get-Process | Where-Object { $_.MainWindowTitle -like '*" + esc(windowTitleKeyword) + "*' -and $_.MainWindowHandle -ne 0 } | Select-Object -First 1; " +
                "if (-not $p) { 'NO_WINDOW'; exit } " +
                "$root = [System.Windows.Automation.AutomationElement]::FromHandle($p.MainWindowHandle); " +
                "$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::Button); " +
                "$items = $root.FindAll([System.Windows.Automation.TreeScope]::Descendants, $cond); " +
                "$names = @(); foreach ($i in $items) { try { if ($i.Current.Name) { $names += $i.Current.Name } } catch {} } " +
                "$names -join ' | '";

        return runPowerShell(script).trim();
    }

    public String dumpCheckboxes(String windowTitleKeyword) throws Exception {
        String script =
                "Add-Type -AssemblyName UIAutomationClient; " +
                "Add-Type -AssemblyName UIAutomationTypes; " +
                "$p = Get-Process | Where-Object { $_.MainWindowTitle -like '*" + esc(windowTitleKeyword) + "*' -and $_.MainWindowHandle -ne 0 } | Select-Object -First 1; " +
                "if (-not $p) { 'NO_WINDOW'; exit } " +
                "$root = [System.Windows.Automation.AutomationElement]::FromHandle($p.MainWindowHandle); " +
                "$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::CheckBox); " +
                "$items = $root.FindAll([System.Windows.Automation.TreeScope]::Descendants, $cond); " +
                "$names = @(); foreach ($i in $items) { try { if ($i.Current.Name) { $names += $i.Current.Name } } catch {} } " +
                "$names -join ' | '";

        return runPowerShell(script).trim();
    }

    private String buildClickButtonScript(String windowTitleKeyword, String buttonText) {
        return ""
                + "Add-Type -AssemblyName UIAutomationClient; "
                + "Add-Type -AssemblyName UIAutomationTypes; "
                + "$p = Get-Process | Where-Object { $_.MainWindowTitle -like '*" + esc(windowTitleKeyword) + "*' -and $_.MainWindowHandle -ne 0 } | Select-Object -First 1; "
                + "if (-not $p) { 'NOT_FOUND'; exit } "
                + "$root = [System.Windows.Automation.AutomationElement]::FromHandle($p.MainWindowHandle); "
                + "$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::Button); "
                + "$buttons = $root.FindAll([System.Windows.Automation.TreeScope]::Descendants, $cond); "
                + "$target = $null; "
                + "foreach ($b in $buttons) { "
                + "  try { if ($b.Current.Name -and $b.Current.Name.Trim().ToLower().Contains('" + esc(buttonText).toLowerCase() + "')) { $target = $b; break } } catch {} "
                + "} "
                + "if (-not $target) { 'NOT_FOUND'; exit } "
                + "try { "
                + "  $pattern = $target.GetCurrentPattern([System.Windows.Automation.InvokePattern]::Pattern); "
                + "  $pattern.Invoke(); "
                + "  'CLICKED' "
                + "} catch { 'NOT_FOUND' }";
    }

    private String buildUncheckCheckboxScript(String windowTitleKeyword, String checkboxText) {
        return ""
                + "Add-Type -AssemblyName UIAutomationClient; "
                + "Add-Type -AssemblyName UIAutomationTypes; "
                + "$p = Get-Process | Where-Object { $_.MainWindowTitle -like '*" + esc(windowTitleKeyword) + "*' -and $_.MainWindowHandle -ne 0 } | Select-Object -First 1; "
                + "if (-not $p) { 'NOT_FOUND'; exit } "
                + "$root = [System.Windows.Automation.AutomationElement]::FromHandle($p.MainWindowHandle); "
                + "$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::ControlTypeProperty, [System.Windows.Automation.ControlType]::CheckBox); "
                + "$items = $root.FindAll([System.Windows.Automation.TreeScope]::Descendants, $cond); "
                + "$target = $null; "
                + "foreach ($c in $items) { "
                + "  try { if ($c.Current.Name -and $c.Current.Name.Trim().ToLower().Contains('" + esc(checkboxText).toLowerCase() + "')) { $target = $c; break } } catch {} "
                + "} "
                + "if (-not $target) { 'NOT_FOUND'; exit } "
                + "try { "
                + "  $toggle = $target.GetCurrentPattern([System.Windows.Automation.TogglePattern]::Pattern); "
                + "  if ($toggle.Current.ToggleState -ne [System.Windows.Automation.ToggleState]::Off) { $toggle.Toggle(); 'UNCHECKED' } else { 'ALREADY_OFF' } "
                + "} catch { 'NOT_FOUND' }";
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

    private String esc(String s) {
        return s == null ? "" : s.replace("'", "''");
    }
}
package model;

public class InstalledApp {
    private final String name;
    private final String uninstallString;
    private final String quietUninstallString;

    public InstalledApp(String name, String uninstallString, String quietUninstallString) {
        this.name = name;
        this.uninstallString = uninstallString;
        this.quietUninstallString = quietUninstallString;
    }

    public String getName() {
        return name;
    }

    public String getUninstallString() {
        return uninstallString;
    }

    public String getQuietUninstallString() {
        return quietUninstallString;
    }
}

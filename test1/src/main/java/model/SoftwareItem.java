package model;

public class SoftwareItem {

    private final String name;
    private final String downloadUrl;
    private final String fileName;
    private final String installerType;
    private final String iconPath;
    private final String installMode; // normal | bootstrap
    private final String downloadFolder;
    private final InstallerProfile installerProfile;
    private final String[] installArgs;

    public SoftwareItem(String name,
                        String downloadUrl,
                        String fileName,
                        String installerType,
                        String iconPath,
                        String installMode,
                        String downloadFolder,
                        InstallerProfile installerProfile,
                        String... installArgs) {
        this.name = name;
        this.downloadUrl = downloadUrl;
        this.fileName = fileName;
        this.installerType = installerType;
        this.iconPath = iconPath;
        this.installMode = installMode;
        this.downloadFolder = downloadFolder;
        this.installerProfile = installerProfile;
        this.installArgs = installArgs;
    }

    public SoftwareItem(String name,
                        String downloadUrl,
                        String fileName,
                        String installerType,
                        String iconPath,
                        String... installArgs) {
        this(name, downloadUrl, fileName, installerType, iconPath, "normal", null, null, installArgs);
    }

    public String getName() {
        return name;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public String getFileName() {
        return fileName;
    }

    public String getInstallerType() {
        return installerType;
    }

    public String getIconPath() {
        return iconPath;
    }

    public String getInstallMode() {
        return installMode;
    }

    public String getDownloadFolder() {
        return downloadFolder;
    }

    public InstallerProfile getInstallerProfile() {
        return installerProfile;
    }

    public String[] getInstallArgs() {
        return installArgs;
    }

    public boolean isBootstrapMode() {
        return "bootstrap".equalsIgnoreCase(installMode);
    }
}
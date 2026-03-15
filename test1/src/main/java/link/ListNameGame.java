package link;
import java.util.ArrayList;
import java.util.List;

import link.DownloadLinks;
import model.SoftwareItem;

public final class ListNameGame {
    List<SoftwareItem> list = new ArrayList<>();
    private ListNameGame() {
    }

    public static final class GameInfo {
        public final String name;
        public final String downloadUrl;
        public final String fileName;
        public final String installerType;
        public final String iconPath;

        public GameInfo(String name,
                String downloadUrl,
                String fileName,
                String installerType,
                String iconPath) {
            this.name = name;
            this.downloadUrl = downloadUrl;
            this.fileName = fileName;
            this.installerType = installerType;
            this.iconPath = iconPath;
        }
    }

    public static final GameInfo ZALO = new GameInfo(
            "Zalo",
            DownloadLinks.zalo,
            "ZaloSetup.exe",
            "exe",
            "/icon/zalo.png");

    public static final GameInfo DISCORD = new GameInfo(
            "Discord",
            "DAN_LINK_TRUC_TIEP_DISCORD",
            "DiscordSetup.exe",
            "exe",
            "/icon/discord.png");

}

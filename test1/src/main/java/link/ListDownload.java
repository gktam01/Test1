package link;

import model.InstallerProfile;
import model.SoftwareItem;

import java.util.ArrayList;
import java.util.List;
import link.DownloadLinks;

public class ListDownload {

    public static List<SoftwareItem> getAllSoftware() {
        List<SoftwareItem> list = new ArrayList<>();

        list.add(new SoftwareItem(
                "Google Chrome",
                DownloadLinks.google,
                "ChromeSetup.exe",
                "exe",
                "/icon/google.png"
        ));
        list.add(new SoftwareItem(
                "Zalo",
                DownloadLinks.zalo,
                "ZaloSetup.exe",
                "exe",
                "/icon/zalo.png"

        ));
        list.add(new SoftwareItem(
                "Discord",
                DownloadLinks.discord,
                "DiscordSetup.exe",
                "exe",
                "/icon/discord.png"
        ));
        list.add(new SoftwareItem(
                "EVKey",
                DownloadLinks.evkey,
                "EVKeySetup.exe",
                "exe",
                "/icon/evkey.jpg"
        ));
        list.add(new SoftwareItem(
                "UltraViewer",
                DownloadLinks.ultraviewer,
                "UltraViewer_setup_6.6_en.exe",
                "exe",
                "/icon/ultraviewer.png"
        ));
        list.add(new SoftwareItem(
                "VLC Media Player",
                DownloadLinks.VLC,
                "vlc-3.0.18-win64.exe",
                "exe",
                "/icon/vlc.png"
        ));
        list.add(new SoftwareItem(
                "WinRAR",
                DownloadLinks.winrar,
                "winrar-x64-611.exe",
                "exe",
                "/icon/winrar.png"
        ));
        list.add(new SoftwareItem(
                "7-Zip",
                DownloadLinks.zip7,
                "7z2201-x64.exe",
                "exe",
                "/icon/7zip.png"
        ));
        list.add(new SoftwareItem(
                "TeamViewer",
                DownloadLinks.teamviewer,
                "TeamViewer_Setup_x64.exe",
                "exe",
                "/icon/teamviewer.png"
        ));
        list.add(new SoftwareItem(
                "ExitLag",
                DownloadLinks.exitlag,
                "SetupExitLag-5.19.3-x64.exe",
                "exe",
                "/icon/exitlag.png"
        ));
        list.add(new SoftwareItem(
                "Your Uninstaller",
                DownloadLinks.youruninstaller,
                "yusetup.exe",
                "exe",
                "/icon/yourunistaller.png"
        ));

        InstallerProfile crossfireProfile = new InstallerProfile(
                "Crossfire West DLM",
                new String[]{"agree", "accept", "i agree", "yes"},
                new String[]{"next", "continue"},
                new String[]{"install", "setup"},
                new String[]{"done", "finish", "play", "launch", "start"},
                new String[]{"antivirus", "mcafee", "avast", "avg", "browser", "toolbar", "opera", "yahoo", "bing"},
                5000,
                30000,
                60 * 60 * 1000
        );

        list.add(new SoftwareItem(
                "crossfire",
                DownloadLinks.Crossfire,
                "CrossFireSetup.exe",
                "exe",
                "/icon/crossfire.png",
                "bootstrap",
                System.getProperty("user.home") + "\\Desktop\\Crossfire West DLM",
                crossfireProfile
        ));

        InstallerProfile lolProfile = new InstallerProfile(
                "League of Legends",
                new String[]{"agree", "accept", "i agree", "yes"},
                new String[]{"next", "continue"},
                new String[]{"install", "setup"},
                new String[]{"done", "finish", "play", "launch", "start"},
                new String[]{"antivirus", "mcafee", "avast", "avg", "browser", "toolbar", "opera", "yahoo", "bing"},
                5000,
                30000,
                60 * 60 * 1000
        );

        list.add(new SoftwareItem(
                "League of Legends",
                DownloadLinks.leagueOfLegends,
                "LeagueSetup.exe",
                "exe",
                "/icon/lol.png",
                "bootstrap",
                System.getProperty("user.home") + "\\Riot Games",
                lolProfile
        ));

        return list;
    }

    public static SoftwareItem getSoftware(String choice) {
        for (SoftwareItem item : getAllSoftware()) {
            if (item.getName().equalsIgnoreCase(choice)) {
                return item;
            }
            if (item.getName().toLowerCase().contains(choice.toLowerCase())) {
                return item;
            }
            if ("Chrome".equalsIgnoreCase(choice) && "Google Chrome".equalsIgnoreCase(item.getName())) {
                return item;
            }
        }
        return null;
    }
}
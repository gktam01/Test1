package com.mycompany.test1;

import model.SoftwareItem;
import service.DownloadInstallService;
import service.SpecialInstallService;
import link.ListDownload;

import java.nio.file.Path;

public class InstallRunner {

    public static void main(String[] args) {
        try {
            if (args.length < 7) {
                System.out.println("Thieu tham so.");
                System.out.println("Nhan Enter de thoat...");
                System.in.read();
                return;
            }

            String name = args[0];
            String url = args[1];
            String fileName = args[2];
            String type = args[3];
            String iconPath = args[4];
            String installMode = args[5];
            String downloadFolder = args[6];

            String[] installArgs = new String[Math.max(0, args.length - 7)];
            if (args.length > 7) {
                System.arraycopy(args, 7, installArgs, 0, args.length - 7);
            }

            SoftwareItem item = ListDownload.getSoftware(name);
            if (item == null) {
                item = new SoftwareItem(
                        name,
                        url,
                        fileName,
                        type,
                        iconPath,
                        installMode,
                        "null".equals(downloadFolder) ? null : downloadFolder,
                        null,
                        installArgs
                );
            }

            DownloadInstallService downloadService = new DownloadInstallService();
            SpecialInstallService specialInstallService = new SpecialInstallService();

            Path downloadedFile = downloadService.downloadFileWithProgress(
                    item.getDownloadUrl(),
                    item.getFileName()
            );

            System.out.println();
            System.out.println("[OK] Tai xong, chuyen sang cai dat...");

            if (item.isBootstrapMode()) {
                specialInstallService.installBootstrapSoftware(downloadedFile, item);
            } else {
                specialInstallService.installNormalSoftware(downloadedFile, item);
            }

            System.out.println("[OK] Da cai dat xong: " + item.getName());
            System.out.println("Ban co the tat cua so CMD nay.");
        } catch (Exception e) {
            System.out.println();
            System.out.println("[LOI] " + e.getMessage());
            e.printStackTrace(System.out);
            System.out.println("Ban co the tat cua so CMD nay.");
        }
    }
}
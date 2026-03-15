package service;

import model.SoftwareItem;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CmdLauncherService {

    public void launchInstallInNewCmd(SoftwareItem item) throws IOException {
        String javaExe = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java.exe";
        String classpath = System.getProperty("java.class.path");
        String title = "Cai dat - " + item.getName();

        List<String> runnerCommand = new ArrayList<>();
        runnerCommand.add("\"" + javaExe + "\"");
        runnerCommand.add("-cp");
        runnerCommand.add("\"" + classpath + "\"");
        runnerCommand.add("com.mycompany.test1.InstallRunner");
        runnerCommand.add("\"" + item.getName() + "\"");
        runnerCommand.add("\"" + item.getDownloadUrl() + "\"");
        runnerCommand.add("\"" + item.getFileName() + "\"");
        runnerCommand.add("\"" + item.getInstallerType() + "\"");
        runnerCommand.add("\"" + item.getIconPath() + "\"");
        runnerCommand.add("\"" + item.getInstallMode() + "\"");
        runnerCommand.add("\"" + (item.getDownloadFolder() == null ? "null" : item.getDownloadFolder()) + "\"");

        String[] args = item.getInstallArgs();
        if (args != null) {
            for (String arg : args) {
                if (arg != null && !arg.isBlank()) {
                    runnerCommand.add("\"" + arg + "\"");
                }
            }
        }

        String joined = String.join(" ", runnerCommand);
        String cmdLine = "start \"" + title + "\" cmd /k chcp 65001 ^& " + joined;

        new ProcessBuilder("cmd.exe", "/c", cmdLine).start();
    }
}
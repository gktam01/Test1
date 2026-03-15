package service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class NetworkAdminService {

    public String getIpConfig() throws Exception {
        return runCommand("ipconfig", "/all");
    }

    public void setStaticIp(String adapterName, String ip, String subnetMask, String gateway) throws Exception {
        if (isBlank(adapterName) || isBlank(ip) || isBlank(subnetMask) || isBlank(gateway)) {
            throw new RuntimeException("Thiếu thông tin IP tĩnh.");
        }

        runCommand("netsh", "interface", "ip", "set", "address",
                "name=\"" + adapterName + "\"",
                "static",
                ip,
                subnetMask,
                gateway);
    }

    public void setDhcp(String adapterName) throws Exception {
        if (isBlank(adapterName)) {
            throw new RuntimeException("Tên adapter không được để trống.");
        }

        runCommand("netsh", "interface", "ip", "set", "address",
                "name=\"" + adapterName + "\"",
                "dhcp");
    }

    public void setDnsDhcp(String adapterName) throws Exception {
        if (isBlank(adapterName)) {
            throw new RuntimeException("Tên adapter không được để trống.");
        }

        runCommand("netsh", "interface", "ip", "set", "dns",
                "name=\"" + adapterName + "\"",
                "dhcp");
    }

    public String getRecommendedAdapterName() throws Exception {
        String output = getIpConfig();
        if (output.contains("Ethernet adapter Ethernet")) {
            return "Ethernet";
        }
        if (output.contains("Wireless LAN adapter Wi-Fi")) {
            return "Wi-Fi";
        }
        return "Ethernet";
    }

    private String runCommand(String... cmd) throws Exception {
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
            throw new RuntimeException(sb.toString().isBlank() ? "Lệnh mạng thất bại." : sb.toString());
        }
        return sb.toString();
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}

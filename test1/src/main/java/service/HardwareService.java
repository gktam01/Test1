package service;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.ComputerSystem;
import oshi.hardware.GlobalMemory;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HWDiskStore;
import oshi.hardware.NetworkIF;
import oshi.hardware.PowerSource;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.text.DecimalFormat;
import java.util.List;

public class HardwareService {

    private final SystemInfo systemInfo = new SystemInfo();
    private final DecimalFormat df = new DecimalFormat("#.##");
    private final WindowsToolService windowsToolService = new WindowsToolService();

    public String getSummaryReport() {
        StringBuilder sb = new StringBuilder();
        OperatingSystem os = systemInfo.getOperatingSystem();
        ComputerSystem cs = systemInfo.getHardware().getComputerSystem();
        CentralProcessor cpu = systemInfo.getHardware().getProcessor();
        GlobalMemory memory = systemInfo.getHardware().getMemory();

        sb.append("💻 THÔNG TIN TỔNG QUÁT\n");
        sb.append("══════════════════════════════════════\n");
        sb.append("🪟 Hệ điều hành: ").append(os).append("\n");
        sb.append("🏷 Hãng máy: ").append(safe(cs.getManufacturer())).append("\n");
        sb.append("🧾 Model: ").append(safe(cs.getModel())).append("\n");
        sb.append("🔢 Serial: ").append(safe(cs.getSerialNumber())).append("\n");
        sb.append("🧠 CPU: ").append(safe(cpu.getProcessorIdentifier().getName())).append("\n");
        sb.append("💾 RAM tổng: ").append(formatBytes(memory.getTotal())).append("\n");
        sb.append("⏱ Uptime: ").append(formatSeconds(os.getSystemUptime())).append("\n\n");
        sb.append(getSecuritySection());

        return sb.toString();
    }

    public String getHardwareOnlyReport() {
        StringBuilder sb = new StringBuilder();
        CentralProcessor cpu = systemInfo.getHardware().getProcessor();
        GlobalMemory memory = systemInfo.getHardware().getMemory();
        List<GraphicsCard> gpus = systemInfo.getHardware().getGraphicsCards();
        List<HWDiskStore> disks = systemInfo.getHardware().getDiskStores();
        OperatingSystem os = systemInfo.getOperatingSystem();

        sb.append("🧠 CPU / RAM / GPU / DISK\n");
        sb.append("══════════════════════════════════════\n");
        sb.append("🧠 CPU: ").append(safe(cpu.getProcessorIdentifier().getName())).append("\n");
        sb.append("🏭 Hãng CPU: ").append(safe(cpu.getProcessorIdentifier().getVendor())).append("\n");
        sb.append("🔩 Nhân vật lý: ").append(cpu.getPhysicalProcessorCount()).append("\n");
        sb.append("🧵 Luồng: ").append(cpu.getLogicalProcessorCount()).append("\n");
        sb.append("⚡ Xung tối đa: ").append(formatHertz(cpu.getMaxFreq())).append("\n");
        sb.append("🌡 Nhiệt độ CPU: ").append(getCpuTemperatureText()).append("\n\n");

        sb.append("💾 RAM\n");
        sb.append("• Tổng: ").append(formatBytes(memory.getTotal())).append("\n");
        sb.append("• Trống: ").append(formatBytes(memory.getAvailable())).append("\n");
        sb.append("• Đang dùng: ").append(formatBytes(memory.getTotal() - memory.getAvailable())).append("\n\n");

        sb.append("🎮 GPU\n");
        if (gpus.isEmpty()) {
            sb.append("• Không đọc được thông tin GPU.\n");
        } else {
            int i = 1;
            for (GraphicsCard gpu : gpus) {
                sb.append("GPU ").append(i++).append(":\n");
                sb.append("  • Tên: ").append(safe(gpu.getName())).append("\n");
                sb.append("  • Hãng: ").append(safe(gpu.getVendor())).append("\n");
                sb.append("  • VRAM: ").append(formatBytes(gpu.getVRam())).append("\n");
            }
        }
        sb.append("\n");

        sb.append("💽 Ổ đĩa vật lý\n");
        for (HWDiskStore disk : disks) {
            sb.append("• ").append(safe(disk.getModel())).append(" - ").append(formatBytes(disk.getSize())).append("\n");
        }
        sb.append("\n");

        sb.append("📂 Phân vùng\n");
        for (OSFileStore fs : os.getFileSystem().getFileStores()) {
            sb.append("• ").append(safe(fs.getMount()))
                    .append(" | Tổng: ").append(formatBytes(fs.getTotalSpace()))
                    .append(" | Trống: ").append(formatBytes(fs.getUsableSpace()))
                    .append("\n");
        }

        return sb.toString();
    }

    public String getBatterySection() {
        List<PowerSource> powerSources = systemInfo.getHardware().getPowerSources();
        StringBuilder sb = new StringBuilder();
        sb.append("🔋 THÔNG TIN PIN\n");
        sb.append("══════════════════════════════════════\n");

        if (powerSources == null || powerSources.isEmpty()) {
            sb.append("• Không phát hiện pin. Có thể đây là máy bàn.\n");
            return sb.toString();
        }

        int i = 1;
        for (PowerSource ps : powerSources) {
            sb.append("Pin ").append(i++).append(":\n");
            sb.append("• Tên: ").append(safe(ps.getName())).append("\n");
            sb.append("• Mức pin: ").append(df.format(ps.getRemainingCapacityPercent() * 100)).append("%\n");
            sb.append("• Đang sạc: ").append(ps.isCharging() ? "Có" : "Không").append("\n");
            sb.append("• Công suất: ").append(ps.getPowerUsageRate()).append("\n\n");
        }
        return sb.toString();
    }

    public String getNetworkSection() {
        List<NetworkIF> nics = systemInfo.getHardware().getNetworkIFs();
        StringBuilder sb = new StringBuilder();
        sb.append("🌐 THÔNG TIN MẠNG\n");
        sb.append("══════════════════════════════════════\n");

        if (nics == null || nics.isEmpty()) {
            sb.append("• Không đọc được card mạng.\n");
            return sb.toString();
        }

        for (NetworkIF nic : nics) {
            nic.updateAttributes();
            sb.append("🔹 ").append(safe(nic.getDisplayName())).append("\n");
            sb.append("   • MAC: ").append(safe(nic.getMacaddr())).append("\n");
            sb.append("   • IPv4: ");
            String[] ipv4 = nic.getIPv4addr();
            if (ipv4 != null && ipv4.length > 0) {
                for (String ip : ipv4) sb.append(ip).append(" ");
            } else {
                sb.append("Không có");
            }
            sb.append("\n");
            sb.append("   • Tốc độ: ").append(nic.getSpeed() > 0 ? formatBitsPerSecond(nic.getSpeed()) : "Không rõ").append("\n\n");
        }

        return sb.toString();
    }

    public String getSecuritySection() {
        StringBuilder sb = new StringBuilder();
        sb.append("🔐 TPM / ẢO HÓA\n");
        sb.append("══════════════════════════════════════\n");
        sb.append("🛡 TPM: ").append(windowsToolService.isTpmEnabled() ? "Đã bật / khả dụng" : "Chưa phát hiện hoặc chưa bật").append("\n");
        sb.append("🖥 VT-x / AMD-V: ").append(windowsToolService.isVirtualizationEnabled() ? "Đã bật" : "Chưa bật hoặc không phát hiện").append("\n");
        return sb.toString();
    }

    public String getFullSystemReportForTxt() {
        return getSummaryReport() + "\n\n" + getHardwareOnlyReport() + "\n\n" + getBatterySection() + "\n\n" + getNetworkSection();
    }

    public String getCpuTemperatureText() {
        double temp = systemInfo.getHardware().getSensors().getCpuTemperature();
        if (temp <= 0) return "Không đọc được";
        return df.format(temp) + " °C";
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "Không rõ" : value;
    }

    private String formatBytes(long bytes) {
        if (bytes <= 0) return "0 B";
        double kb = 1024.0;
        double mb = kb * 1024;
        double gb = mb * 1024;
        double tb = gb * 1024;

        if (bytes >= tb) return df.format(bytes / tb) + " TB";
        if (bytes >= gb) return df.format(bytes / gb) + " GB";
        if (bytes >= mb) return df.format(bytes / mb) + " MB";
        if (bytes >= kb) return df.format(bytes / kb) + " KB";
        return bytes + " B";
    }

    private String formatHertz(long hertz) {
        if (hertz <= 0) return "Không rõ";
        return df.format(hertz / 1_000_000_000.0) + " GHz";
    }

    private String formatBitsPerSecond(long bps) {
        double kb = 1000.0;
        double mb = kb * 1000;
        double gb = mb * 1000;

        if (bps >= gb) return df.format(bps / gb) + " Gbps";
        if (bps >= mb) return df.format(bps / mb) + " Mbps";
        if (bps >= kb) return df.format(bps / kb) + " Kbps";
        return bps + " bps";
    }

    private String formatSeconds(long seconds) {
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long sec = seconds % 60;
        return days + " ngày " + hours + " giờ " + minutes + " phút " + sec + " giây";
    }
}

package service;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;

public class ReportService {

    private final HardwareService hardwareService = new HardwareService();

    public void exportViaChooser(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu báo cáo TXT");
        chooser.setSelectedFile(new File("hardware-report.txt"));

        int result = chooser.showSaveDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) return;

        try {
            File file = chooser.getSelectedFile();
            exportTxt(file, hardwareService.getFullSystemReportForTxt());
            JOptionPane.showMessageDialog(parent,
                    "✅ Đã xuất báo cáo:\n" + file.getAbsolutePath(),
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                    "Lỗi xuất báo cáo:\n" + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void exportTxt(File file, String content) throws Exception {
        try (FileWriter writer = new FileWriter(file, false)) {
            writer.write(content);
        }
    }
}

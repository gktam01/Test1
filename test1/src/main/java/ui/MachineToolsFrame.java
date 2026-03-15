package ui;

import service.HardwareService;
import service.ReportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MachineToolsFrame extends JFrame {

    private final HardwareService hardwareService = new HardwareService();
    private final ReportService reportService = new ReportService();
    private final JTextArea outputArea = UiStyle.createTextArea();

    public MachineToolsFrame() {
        setTitle("Kiểm tra máy tính");
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG);
        setContentPane(root);

        JPanel left = new JPanel();
        left.setPreferredSize(new Dimension(270, 0));
        left.setBackground(new Color(22, 18, 55));
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(new EmptyBorder(20, 16, 20, 16));

        JLabel title = new JLabel("💻 Kiểm tra máy tính");
        title.setForeground(UiStyle.TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JButton btnSummary = UiStyle.createMenuButton("📋 Thông tin tổng quát");
        JButton btnHardware = UiStyle.createMenuButton("🧠 CPU / RAM / GPU / Disk");
        JButton btnBattery = UiStyle.createMenuButton("🔋 Pin");
        JButton btnNetwork = UiStyle.createMenuButton("🌐 Mạng");
        JButton btnSecurity = UiStyle.createMenuButton("🔐 TPM / Ảo hóa");
        JButton btnExport = UiStyle.createMenuButton("📝 Xuất TXT");

        left.add(title);
        left.add(Box.createVerticalStrut(20));
        left.add(btnSummary);
        left.add(Box.createVerticalStrut(10));
        left.add(btnHardware);
        left.add(Box.createVerticalStrut(10));
        left.add(btnBattery);
        left.add(Box.createVerticalStrut(10));
        left.add(btnNetwork);
        left.add(Box.createVerticalStrut(10));
        left.add(btnSecurity);
        left.add(Box.createVerticalStrut(10));
        left.add(btnExport);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(UiStyle.BG);
        right.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel headerCard = UiStyle.createCardLayout();
        headerCard.setLayout(new BorderLayout());
        headerCard.add(UiStyle.createTitle("Thông tin chi tiết"), BorderLayout.NORTH);
        headerCard.add(UiStyle.createSubtitle("Chọn chức năng ở bên trái để xem dữ liệu."), BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel contentCard = UiStyle.createCardLayout();
        contentCard.setLayout(new BorderLayout());
        contentCard.add(scrollPane, BorderLayout.CENTER);

        right.add(headerCard, BorderLayout.NORTH);
        right.add(Box.createVerticalStrut(12), BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);
        wrapper.add(headerCard, BorderLayout.NORTH);
        wrapper.add(contentCard, BorderLayout.CENTER);

        right.removeAll();
        right.add(wrapper, BorderLayout.CENTER);

        root.add(left, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);

        btnSummary.addActionListener(e -> outputArea.setText(hardwareService.getSummaryReport()));
        btnHardware.addActionListener(e -> outputArea.setText(hardwareService.getHardwareOnlyReport()));
        btnBattery.addActionListener(e -> outputArea.setText(hardwareService.getBatterySection()));
        btnNetwork.addActionListener(e -> outputArea.setText(hardwareService.getNetworkSection()));
        btnSecurity.addActionListener(e -> outputArea.setText(hardwareService.getSecuritySection()));
        btnExport.addActionListener(e -> reportService.exportViaChooser(this));

        outputArea.setText("💡 Hãy chọn một mục bên trái để bắt đầu.");
    }
}

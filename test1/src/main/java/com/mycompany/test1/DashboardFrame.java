package com.mycompany.test1;

import service.ReportService;
import service.WindowsToolService;
import ui.MachineToolsFrame;
import ui.UiStyle;
import link.ListDownload;
import model.SoftwareItem;
import service.DownloadInstallService;
import service.CmdLogWindowService;
import service.CmdLauncherService;
import ui.InstallSoftwareFrame;
import model.SoftwareItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;

public class DashboardFrame extends JFrame {

    private final WindowsToolService windowsToolService = new WindowsToolService();
    private final ReportService reportService = new ReportService();
    private final ListDownload listDownload = new ListDownload();
    private final DownloadInstallService downloadInstallService = new DownloadInstallService();
    private final CmdLogWindowService cmdLogWindowService = new CmdLogWindowService();
    private final CmdLauncherService cmdLauncherService = new CmdLauncherService();

    public DashboardFrame() {
        setTitle("PC Manager Dashboard");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG);
        setContentPane(root);

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(22, 18, 55));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 16, 20, 16));

        JLabel logo = new JLabel(" PC Manager");
        logo.setForeground(UiStyle.TEXT);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnMachine = UiStyle.createMenuButton("[PC] Kiểm tra máy tính");
        JButton btnInstall = UiStyle.createMenuButton("[APP] Cài phần mềm");
        JButton btnTools = UiStyle.createMenuButton("[Tool] Công cụ");
        JButton btnWindowsSetup = UiStyle.createMenuButton("[Setting W] Thiết lập Windows");
        JButton btnNetworkSetup = UiStyle.createMenuButton("[Setting N] Thiết lập mạng");
        JButton btnFreekey = UiStyle.createMenuButton("[FreeKey] Key miễn phí");
        JButton btnExit = UiStyle.createMenuButton("[Exit] Thoát");

        btnMachine.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnInstall.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnTools.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnFreekey.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnExit.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(30));
        sidebar.add(btnMachine);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnInstall);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnTools);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnFreekey);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnExit);

        root.add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiStyle.BG);
        content.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel searchCard = UiStyle.createCardLayout();
        searchCard.setLayout(new BorderLayout());
        JTextField search = new JTextField("Tìm chức năng...");
        search.setBackground(new Color(45, 36, 100));
        search.setForeground(UiStyle.TEXT);
        search.setCaretColor(UiStyle.TEXT);
        search.setBorder(new EmptyBorder(10, 12, 10, 12));
        search.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchCard.add(search, BorderLayout.CENTER);

        top.add(searchCard, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(2, 2, 18, 18));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(24, 0, 0, 0));

        center.add(createFeatureCard(
                "[PC] Kiểm tra máy tính",
                "Xem cấu hình, CPU, RAM, GPU, Disk, TPM, Virtualization, pin, mạng.",
                "Mở",
                e -> new MachineToolsFrame().setVisible(true)));

        center.add(createFeatureCard(
                "[APP] Cài phần mềm",
                "Tự động tải và cài đặt các ứng dụng.",
                "Mở",
                e -> new InstallSoftwareFrame().setVisible(true)));

        center.add(createFeatureCard(
                "[TOOL] Công cụ",
                "Xem danh sách phần mềm đã cài, dọn file tạm, mở gỡ cài đặt.",
                "Mở",
                e -> showToolsMenu()));

        center.add(createFeatureCard(
                "[Output Report] Xuất báo cáo",
                "Xuất thông tin hệ thống ra TXT có biểu tượng unicode cho dễ đọc.",
                "Mở",
                e -> reportService.exportViaChooser(this)));
        center.add(createFeatureCard(
                "[Setting W] Thiết lập Windows",
                "Thiết lập múi giờ, ngày tháng, sleep, màn hình, đổi tên máy và workgroup.",
                "Mở",
                e -> new ui.WindowsSetupFrame().setVisible(true)));

        center.add(createFeatureCard(
                "[Setting N] Thiết lập mạng",
                "Xem cấu hình mạng, đặt IP tĩnh, chuyển DHCP và làm mới thông tin.",
                "Mở",
                e -> new ui.NetworkSetupFrame().setVisible(true)));

        center.add(createFeatureCard(
                "[FreeKey] Key miễn phí",
                "Cung cấp key bản quyền miễn phí cho Windows và Office.",
                "Mở",
                e -> new ui.FreeKeyFrame().setVisible(true)));

        content.add(top, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);

        btnMachine.addActionListener(e -> new MachineToolsFrame().setVisible(true));
        btnInstall.addActionListener(e -> new InstallSoftwareFrame().setVisible(true));
        btnTools.addActionListener(e -> showToolsMenu());
        btnExit.addActionListener(e -> dispose());
        btnWindowsSetup.addActionListener(e -> new ui.WindowsSetupFrame().setVisible(true));
        btnNetworkSetup.addActionListener(e -> new ui.NetworkSetupFrame().setVisible(true));
        btnFreekey.addActionListener(e -> new ui.FreeKeyFrame().setVisible(true));

    }

    private JPanel createFeatureCard(String title, String desc, String actionText,
            java.awt.event.ActionListener action) {
        JPanel card = UiStyle.createCardLayout();
        card.setLayout(new BorderLayout(0, 12));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(UiStyle.TEXT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel lblDesc = new JLabel("<html><div style='width:280px;color:#C9C9E9;'>" + desc + "</div></html>");
        lblDesc.setForeground(UiStyle.MUTED);

        textPanel.add(lblTitle);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(lblDesc);

        JButton actionBtn = UiStyle.createActionButton(actionText);
        actionBtn.addActionListener(action);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(actionBtn, BorderLayout.SOUTH);
        return card;
    }

    private void installSoftwareInBackground(SoftwareItem item) {
        try {
            cmdLauncherService.launchInstallInNewCmd(item);

            JOptionPane.showMessageDialog(
                    this,
                    "Da mo cua so CMD de tai va cai dat " + item.getName() + ".",
                    "Thong bao",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Loi khi mo CMD cai dat " + item.getName() + ":\n" + ex.getMessage(),
                    "Loi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showInstallMenu() {
        String[] options = model.NameSoftware.NameApp;
        String choice = (String) JOptionPane.showInputDialog(
                this,
                "Chọn phần mềm:",
                "Cài phần mềm",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == null) {
            return;
        }

        SoftwareItem item = ListDownload.getAllSoftware()
                .stream()
                .filter(s -> s.getName().equals(choice))
                .findFirst()
                .orElse(null);

        if (item == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không tìm thấy cấu hình tải cho phần mềm: " + choice,
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        installSoftwareInBackground(item);
    }

    private void showToolsMenu() {
        String[] options = { "Danh sách phần mềm đã cài", "Gỡ cài đặt phần mềm", "Dọn file tạm" };
        String choice = (String) JOptionPane.showInputDialog(
                this,
                "Chọn công cụ:",
                "Công cụ",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == null) {
            return;
        }

        try {
            switch (choice) {
                case "Danh sách phần mềm đã cài" ->
                    windowsToolService.showInstalledAppsDialog(this);
                case "Gỡ cài đặt phần mềm" ->
                    windowsToolService.showUninstallDialog(this);
                case "Dọn file tạm" -> {
                    String result = windowsToolService.cleanTempFiles();
                    JOptionPane.showMessageDialog(this, result);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}

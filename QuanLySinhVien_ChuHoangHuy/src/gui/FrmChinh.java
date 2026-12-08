package gui;

import connect.KetNoiSQL;
import javax.swing.*;
import java.awt.*;

public class FrmChinh extends JFrame {

    private final Font titleFont = new Font("Arial", Font.BOLD, 19);
    private final Font itemFont = new Font("Arial", Font.PLAIN, 14);

    public FrmChinh() {
        setTitle("Quản lý Sinh viên - SQL Server");
        setSize(520, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        JMenuBar menuBar = new JMenuBar();

        JMenu mHeThong = new JMenu("Hệ thống");
        mHeThong.setFont(itemFont);
        JMenuItem miKiemTra = new JMenuItem("Kiểm tra kết nối SQL");
        JMenuItem miThoat = new JMenuItem("Thoát");
        miKiemTra.addActionListener(e -> JOptionPane.showMessageDialog(
                this, KetNoiSQL.checkConnection(), "Kiểm tra SQL Server", JOptionPane.INFORMATION_MESSAGE));
        miThoat.addActionListener(e -> System.exit(0));
        mHeThong.add(miKiemTra);
        mHeThong.addSeparator();
        mHeThong.add(miThoat);

        JMenu mQuanLy = new JMenu("Quản lý");
        mQuanLy.setFont(itemFont);
        JMenuItem miSV = new JMenuItem("Sinh viên");
        JMenuItem miHP = new JMenuItem("Học phần");
        JMenuItem miKQ = new JMenuItem("Kết quả học tập");
        miSV.addActionListener(e -> new FrmSinhVien().setVisible(true));
        miHP.addActionListener(e -> new FrmHocPhan().setVisible(true));
        miKQ.addActionListener(e -> new FrmKetQua().setVisible(true));
        mQuanLy.add(miSV);
        mQuanLy.add(miHP);
        mQuanLy.add(miKQ);

        menuBar.add(mHeThong);
        menuBar.add(mQuanLy);
        setJMenuBar(menuBar);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblTitle = new JLabel("CHƯƠNG TRÌNH QUẢN LÝ SINH VIÊN", SwingConstants.CENTER);
        lblTitle.setFont(titleFont);
        panel.add(lblTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 3, 12, 12));
        JButton btnSV = taoNut("Sinh viên");
        JButton btnHP = taoNut("Học phần");
        JButton btnKQ = taoNut("Kết quả");

        btnSV.addActionListener(e -> new FrmSinhVien().setVisible(true));
        btnHP.addActionListener(e -> new FrmHocPhan().setVisible(true));
        btnKQ.addActionListener(e -> new FrmKetQua().setVisible(true));

        grid.add(btnSV);
        grid.add(btnHP);
        grid.add(btnKQ);
        panel.add(grid, BorderLayout.CENTER);

        JLabel lblSub = new JLabel("CSDL: QuanLySinhVien (SQL Server)", SwingConstants.CENTER);
        lblSub.setFont(new Font("Arial", Font.ITALIC, 12));
        panel.add(lblSub, BorderLayout.SOUTH);

        setContentPane(panel);
    }

    private JButton taoNut(String ten) {
        JButton btn = new JButton(ten);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        return btn;
    }
}

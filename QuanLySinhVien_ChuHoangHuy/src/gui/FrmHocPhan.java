package gui;

import entity.HocPhan;
import service.HocPhanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class FrmHocPhan extends JFrame {

    private final HocPhanService hpService = new HocPhanService();
    private final Font uiFont = new Font("Arial", Font.PLAIN, 13);

    private JTextField txtMaHP, txtTenHP, txtTinChi, txtSoTiet, txtTim;
    private JTable tblHP;
    private DefaultTableModel model;

    public FrmHocPhan() {
        setTitle("Quản lý Học phần");
        setSize(820, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        taoGiaoDien();
        taiBang(null);
    }

    private void taoGiaoDien() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        searchBar.add(new JLabel("Tìm kiếm (Mã HP / Tên HP):"));
        txtTim = new JTextField(22);
        txtTim.setFont(uiFont);
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnTaiLai = new JButton("Hiện tất cả");
        btnTim.setFont(uiFont);
        btnTaiLai.setFont(uiFont);
        searchBar.add(txtTim);
        searchBar.add(btnTim);
        searchBar.add(btnTaiLai);
        root.add(searchBar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Mã học phần", "Tên học phần", "Số tín chỉ", "Số tiết"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblHP = new JTable(model);
        tblHP.setFont(uiFont);
        tblHP.setRowHeight(24);
        tblHP.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        root.add(new JScrollPane(tblHP), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Chi tiết học phần"));

        txtMaHP = new JTextField();
        txtTenHP = new JTextField();
        txtTinChi = new JTextField("3");
        txtSoTiet = new JTextField("45");

        themO(form, "Mã HP (*):", txtMaHP);
        themO(form, "Tên HP (*):", txtTenHP);
        themO(form, "Số tín chỉ (*):", txtTinChi);
        themO(form, "Số tiết (*):", txtSoTiet);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnMoi = new JButton("Làm mới");
        for (JButton b : new JButton[]{btnThem, btnSua, btnXoa, btnMoi}) {
            b.setFont(uiFont);
            btnBar.add(b);
        }

        bottomPanel.add(form, BorderLayout.CENTER);
        bottomPanel.add(btnBar, BorderLayout.SOUTH);
        root.add(bottomPanel, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> taiBang(txtTim.getText()));
        btnTaiLai.addActionListener(e -> {
            txtTim.setText("");
            taiBang(null);
        });
        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        btnMoi.addActionListener(e -> xoaTrangForm());
        tblHP.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                chonDong();
            }
        });

        setContentPane(root);
    }

    private void themO(JPanel p, String nhan, JComponent o) {
        JLabel lbl = new JLabel(nhan);
        lbl.setFont(uiFont);
        o.setFont(uiFont);
        p.add(lbl);
        p.add(o);
    }

    private void taiBang(String tuKhoa) {
        model.setRowCount(0);
        try {
            List<HocPhan> ds = (tuKhoa == null || tuKhoa.trim().isEmpty())
                    ? hpService.getAll()
                    : hpService.timKiem(tuKhoa);
            for (HocPhan hp : ds) {
                model.addRow(new Object[]{
                        hp.getMaHP(), hp.getTenHP(), hp.getSoTinChi(), hp.getSoTiet()
                });
            }
        } catch (SQLException e) {
            baoLoi("Lỗi tải danh sách học phần: " + e.getMessage());
        }
    }

    private HocPhan docForm() {
        String maHP = txtMaHP.getText().trim();
        String tenHP = txtTenHP.getText().trim();
        if (maHP.isEmpty() || tenHP.isEmpty()) {
            baoLoi("Vui lòng nhập đầy đủ Mã học phần và Tên học phần!");
            return null;
        }
        int tinChi, soTiet;
        try {
            tinChi = Integer.parseInt(txtTinChi.getText().trim());
            soTiet = Integer.parseInt(txtSoTiet.getText().trim());
        } catch (NumberFormatException ex) {
            baoLoi("Số tín chỉ và Số tiết phải là số nguyên!");
            return null;
        }
        if (tinChi <= 0 || soTiet <= 0) {
            baoLoi("Số tín chỉ và Số tiết phải lớn hơn 0!");
            return null;
        }
        return new HocPhan(maHP, tenHP, tinChi, soTiet);
    }

    private void xuLyThem() {
        HocPhan hp = docForm();
        if (hp == null) return;
        try {
            if (hpService.tonTaiMa(hp.getMaHP())) {
                baoLoi("Mã học phần '" + hp.getMaHP() + "' đã tồn tại!");
                return;
            }
            hpService.them(hp);
            taiBang(null);
            xoaTrangForm();
            JOptionPane.showMessageDialog(this, "Thêm học phần thành công!");
        } catch (SQLException e) {
            baoLoi("Lỗi khi thêm học phần: " + e.getMessage());
        }
    }

    private void xuLySua() {
        HocPhan hp = docForm();
        if (hp == null) return;
        try {
            if (!hpService.tonTaiMa(hp.getMaHP())) {
                baoLoi("Không tìm thấy học phần '" + hp.getMaHP() + "'!");
                return;
            }
            hpService.sua(hp);
            taiBang(null);
            JOptionPane.showMessageDialog(this, "Cập nhật học phần thành công!");
        } catch (SQLException e) {
            baoLoi("Lỗi khi sửa học phần: " + e.getMessage());
        }
    }

    private void xuLyXoa() {
        String maHP = txtMaHP.getText().trim();
        if (maHP.isEmpty()) {
            baoLoi("Vui lòng chọn học phần cần xóa!");
            return;
        }
        try {
            if (!hpService.tonTaiMa(maHP)) {
                baoLoi("Không tìm thấy học phần '" + maHP + "'!");
                return;
            }
            int chon = JOptionPane.showConfirmDialog(this,
                    "Xác nhận xóa học phần " + maHP + "?", "Xóa học phần", JOptionPane.YES_NO_OPTION);
            if (chon != JOptionPane.YES_OPTION) return;
            hpService.xoa(maHP);
            taiBang(null);
            xoaTrangForm();
            JOptionPane.showMessageDialog(this, "Đã xóa học phần!");
        } catch (SQLException e) {
            baoLoi("Không thể xóa (học phần đang có kết quả điểm liên kết): " + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tblHP.getSelectedRow();
        if (r < 0) return;
        txtMaHP.setText(model.getValueAt(r, 0).toString());
        txtMaHP.setEditable(false);
        txtTenHP.setText(model.getValueAt(r, 1).toString());
        txtTinChi.setText(model.getValueAt(r, 2).toString());
        txtSoTiet.setText(model.getValueAt(r, 3).toString());
    }

    private void xoaTrangForm() {
        txtMaHP.setText("");
        txtMaHP.setEditable(true);
        txtTenHP.setText("");
        txtTinChi.setText("3");
        txtSoTiet.setText("45");
        tblHP.clearSelection();
    }

    private void baoLoi(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.ERROR_MESSAGE);
    }
}

package gui;

import entity.SinhVien;
import service.SinhVienService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class FrmSinhVien extends JFrame {

    private final SinhVienService svService = new SinhVienService();
    private final Font uiFont = new Font("Arial", Font.PLAIN, 13);

    private JTextField txtMaSV, txtHoTen, txtNgaySinh, txtLop, txtQueQuan, txtSDT, txtTim;
    private JComboBox<String> cboGioiTinh;
    private JTable tblSV;
    private DefaultTableModel model;

    public FrmSinhVien() {
        setTitle("Quản lý Sinh viên");
        setSize(920, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        taoGiaoDien();
        taiBang(null);
    }

    private void taoGiaoDien() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Thanh tìm kiếm phía trên
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        searchBar.add(new JLabel("Tìm kiếm (Mã SV / Họ tên / Lớp):"));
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

        // Bảng ở giữa
        model = new DefaultTableModel(
                new String[]{"Mã SV", "Họ tên", "Ngày sinh", "Giới tính", "Lớp", "Quê quán", "Số điện thoại"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblSV = new JTable(model);
        tblSV.setFont(uiFont);
        tblSV.setRowHeight(24);
        tblSV.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        root.add(new JScrollPane(tblSV), BorderLayout.CENTER);

        // Form nhập + nút chức năng ở dưới
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Chi tiết sinh viên"));

        txtMaSV = new JTextField();
        txtHoTen = new JTextField();
        txtNgaySinh = new JTextField("2007-01-01");
        cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
        txtLop = new JTextField("TH30.23");
        txtQueQuan = new JTextField();
        txtSDT = new JTextField();

        themO(form, "Mã SV (*):", txtMaSV);
        themO(form, "Họ tên (*):", txtHoTen);
        themO(form, "Ngày sinh (yyyy-MM-dd) (*):", txtNgaySinh);
        themO(form, "Giới tính (*):", cboGioiTinh);
        themO(form, "Lớp (*):", txtLop);
        themO(form, "Quê quán:", txtQueQuan);
        themO(form, "Số điện thoại:", txtSDT);
        form.add(new JLabel());
        form.add(new JLabel());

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
        tblSV.addMouseListener(new MouseAdapter() {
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
            List<SinhVien> ds = (tuKhoa == null || tuKhoa.trim().isEmpty())
                    ? svService.getAll()
                    : svService.timKiem(tuKhoa);
            for (SinhVien sv : ds) {
                model.addRow(new Object[]{
                        sv.getMaSV(), sv.getHoTen(), sv.getNgaySinh(), sv.getGioiTinh(),
                        sv.getLop(), sv.getQueQuan(), sv.getSoDienThoai()
                });
            }
        } catch (SQLException e) {
            baoLoi("Lỗi tải danh sách sinh viên: " + e.getMessage());
        }
    }

    private SinhVien docForm() {
        String maSV = txtMaSV.getText().trim();
        String hoTen = txtHoTen.getText().trim();
        String ngayStr = txtNgaySinh.getText().trim();
        String lop = txtLop.getText().trim();

        if (maSV.isEmpty() || hoTen.isEmpty() || ngayStr.isEmpty() || lop.isEmpty()) {
            baoLoi("Vui lòng nhập đầy đủ Mã SV, Họ tên, Ngày sinh và Lớp!");
            return null;
        }
        Date ngaySinh;
        try {
            ngaySinh = Date.valueOf(ngayStr);
        } catch (IllegalArgumentException ex) {
            baoLoi("Ngày sinh phải theo định dạng yyyy-MM-dd (ví dụ: 2007-03-12)!");
            return null;
        }
        return new SinhVien(
                maSV, hoTen, ngaySinh,
                String.valueOf(cboGioiTinh.getSelectedItem()),
                lop, txtQueQuan.getText().trim(), txtSDT.getText().trim()
        );
    }

    private void xuLyThem() {
        SinhVien sv = docForm();
        if (sv == null) return;
        try {
            if (svService.tonTaiMa(sv.getMaSV())) {
                baoLoi("Mã sinh viên '" + sv.getMaSV() + "' đã tồn tại!");
                return;
            }
            svService.them(sv);
            taiBang(null);
            xoaTrangForm();
            JOptionPane.showMessageDialog(this, "Thêm sinh viên thành công!");
        } catch (SQLException e) {
            baoLoi("Lỗi khi thêm sinh viên: " + e.getMessage());
        }
    }

    private void xuLySua() {
        SinhVien sv = docForm();
        if (sv == null) return;
        try {
            if (!svService.tonTaiMa(sv.getMaSV())) {
                baoLoi("Không tìm thấy sinh viên '" + sv.getMaSV() + "'!");
                return;
            }
            svService.sua(sv);
            taiBang(null);
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
        } catch (SQLException e) {
            baoLoi("Lỗi khi sửa sinh viên: " + e.getMessage());
        }
    }

    private void xuLyXoa() {
        String maSV = txtMaSV.getText().trim();
        if (maSV.isEmpty()) {
            baoLoi("Vui lòng chọn sinh viên cần xóa!");
            return;
        }
        try {
            if (!svService.tonTaiMa(maSV)) {
                baoLoi("Không tìm thấy sinh viên '" + maSV + "'!");
                return;
            }
            int chon = JOptionPane.showConfirmDialog(this,
                    "Xác nhận xóa sinh viên " + maSV + "?", "Xóa sinh viên", JOptionPane.YES_NO_OPTION);
            if (chon != JOptionPane.YES_OPTION) return;
            svService.xoa(maSV);
            taiBang(null);
            xoaTrangForm();
            JOptionPane.showMessageDialog(this, "Đã xóa sinh viên!");
        } catch (SQLException e) {
            baoLoi("Không thể xóa (sinh viên đã có dữ liệu kết quả học tập): " + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tblSV.getSelectedRow();
        if (r < 0) return;
        txtMaSV.setText(layGiaTri(r, 0));
        txtMaSV.setEditable(false);
        txtHoTen.setText(layGiaTri(r, 1));
        txtNgaySinh.setText(layGiaTri(r, 2));
        cboGioiTinh.setSelectedItem(layGiaTri(r, 3));
        txtLop.setText(layGiaTri(r, 4));
        txtQueQuan.setText(layGiaTri(r, 5));
        txtSDT.setText(layGiaTri(r, 6));
    }

    private String layGiaTri(int r, int c) {
        Object v = model.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    private void xoaTrangForm() {
        txtMaSV.setText("");
        txtMaSV.setEditable(true);
        txtHoTen.setText("");
        txtNgaySinh.setText("2007-01-01");
        cboGioiTinh.setSelectedIndex(0);
        txtLop.setText("TH30.23");
        txtQueQuan.setText("");
        txtSDT.setText("");
        tblSV.clearSelection();
    }

    private void baoLoi(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.ERROR_MESSAGE);
    }
}

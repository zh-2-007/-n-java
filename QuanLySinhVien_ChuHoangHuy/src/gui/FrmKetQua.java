package gui;

import entity.HocPhan;
import entity.KetQua;
import entity.SinhVien;
import service.HocPhanService;
import service.KetQuaService;
import service.SinhVienService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class FrmKetQua extends JFrame {

    private final KetQuaService kqService = new KetQuaService();
    private final SinhVienService svService = new SinhVienService();
    private final HocPhanService hpService = new HocPhanService();
    private final Font uiFont = new Font("Arial", Font.PLAIN, 13);

    private JComboBox<SinhVien> cboSV;
    private JComboBox<HocPhan> cboHP;
    private JComboBox<Integer> cboHocKy;
    private JTextField txtDiemQT, txtDiemThi, txtDiemTK, txtTim;
    private JTable tblKQ;
    private DefaultTableModel model;

    public FrmKetQua() {
        setTitle("Quản lý Kết quả học tập");
        setSize(940, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        taoGiaoDien();
        napDanhMuc();
        taiBang(null);
    }

    private void taoGiaoDien() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        searchBar.add(new JLabel("Tìm kiếm (Sinh viên / Học phần):"));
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
                new String[]{"Mã SV", "Họ tên SV", "Mã HP", "Tên học phần", "Học kỳ", "Điểm QT", "Điểm thi", "Tổng kết"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblKQ = new JTable(model);
        tblKQ.setFont(uiFont);
        tblKQ.setRowHeight(24);
        tblKQ.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        root.add(new JScrollPane(tblKQ), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Chi tiết kết quả"));

        cboSV = new JComboBox<>();
        cboHP = new JComboBox<>();
        cboHocKy = new JComboBox<>(new Integer[]{1, 2, 3});
        txtDiemQT = new JTextField("0");
        txtDiemThi = new JTextField("0");
        txtDiemTK = new JTextField("0");

        themO(form, "Sinh viên (*):", cboSV);
        themO(form, "Học phần (*):", cboHP);
        themO(form, "Học kỳ (1-3) (*):", cboHocKy);
        themO(form, "Điểm quá trình:", txtDiemQT);
        themO(form, "Điểm thi:", txtDiemThi);
        themO(form, "Điểm tổng kết:", txtDiemTK);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnTinh = new JButton("Tính tổng kết");
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnMoi = new JButton("Làm mới");
        for (JButton b : new JButton[]{btnTinh, btnThem, btnSua, btnXoa, btnMoi}) {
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
        btnTinh.addActionListener(e -> tinhTongKet());
        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        btnMoi.addActionListener(e -> xoaTrangForm());
        tblKQ.addMouseListener(new MouseAdapter() {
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

    private void napDanhMuc() {
        cboSV.removeAllItems();
        cboHP.removeAllItems();
        try {
            for (SinhVien sv : svService.getAll()) {
                cboSV.addItem(sv);
            }
            for (HocPhan hp : hpService.getAll()) {
                cboHP.addItem(hp);
            }
        } catch (SQLException e) {
            baoLoi("Lỗi tải danh sách Sinh viên / Học phần: " + e.getMessage());
        }
    }

    private void taiBang(String tuKhoa) {
        model.setRowCount(0);
        try {
            List<KetQua> ds = (tuKhoa == null || tuKhoa.trim().isEmpty())
                    ? kqService.getAll()
                    : kqService.timKiem(tuKhoa);
            for (KetQua kq : ds) {
                model.addRow(new Object[]{
                        kq.getMaSV(), kq.getHoTenSV(), kq.getMaHP(), kq.getTenHP(),
                        kq.getHocKy(), kq.getDiemQuaTrinh(), kq.getDiemThi(), kq.getDiemTongKet()
                });
            }
        } catch (SQLException e) {
            baoLoi("Lỗi tải bảng kết quả: " + e.getMessage());
        }
    }

    private void tinhTongKet() {
        try {
            double qt = docDiem(txtDiemQT.getText(), "Điểm quá trình");
            double thi = docDiem(txtDiemThi.getText(), "Điểm thi");
            double tk = Math.round((qt * 0.4 + thi * 0.6) * 100.0) / 100.0;
            txtDiemTK.setText(String.valueOf(tk));
        } catch (IllegalArgumentException ex) {
            baoLoi(ex.getMessage());
        }
    }

    private double docDiem(String s, String tenTruong) {
        try {
            double d = Double.parseDouble(s.trim());
            if (d < 0 || d > 10) {
                throw new IllegalArgumentException(tenTruong + " phải từ 0 đến 10!");
            }
            return d;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(tenTruong + " phải là số hợp lệ!");
        }
    }

    private KetQua docForm() {
        SinhVien sv = (SinhVien) cboSV.getSelectedItem();
        HocPhan hp = (HocPhan) cboHP.getSelectedItem();
        if (sv == null || hp == null) {
            baoLoi("Vui lòng chọn Sinh viên và Học phần!");
            return null;
        }
        try {
            int hk = (Integer) cboHocKy.getSelectedItem();
            double qt = docDiem(txtDiemQT.getText(), "Điểm quá trình");
            double thi = docDiem(txtDiemThi.getText(), "Điểm thi");
            double tk = docDiem(txtDiemTK.getText(), "Điểm tổng kết");
            return new KetQua(sv.getMaSV(), hp.getMaHP(), hk, qt, thi, tk);
        } catch (IllegalArgumentException ex) {
            baoLoi(ex.getMessage());
            return null;
        }
    }

    private void xuLyThem() {
        KetQua kq = docForm();
        if (kq == null) return;
        try {
            if (kqService.tonTaiKhoa(kq.getMaSV(), kq.getMaHP(), kq.getHocKy())) {
                baoLoi("Sinh viên này đã có điểm học phần ở học kỳ đã chọn!");
                return;
            }
            kqService.them(kq);
            taiBang(null);
            xoaTrangForm();
            JOptionPane.showMessageDialog(this, "Thêm kết quả thành công!");
        } catch (SQLException e) {
            baoLoi("Lỗi khi thêm kết quả: " + e.getMessage());
        }
    }

    private void xuLySua() {
        KetQua kq = docForm();
        if (kq == null) return;
        try {
            if (!kqService.tonTaiKhoa(kq.getMaSV(), kq.getMaHP(), kq.getHocKy())) {
                baoLoi("Không tìm thấy dòng điểm cần cập nhật!");
                return;
            }
            kqService.sua(kq);
            taiBang(null);
            JOptionPane.showMessageDialog(this, "Cập nhật kết quả thành công!");
        } catch (SQLException e) {
            baoLoi("Lỗi khi sửa kết quả: " + e.getMessage());
        }
    }

    private void xuLyXoa() {
        SinhVien sv = (SinhVien) cboSV.getSelectedItem();
        HocPhan hp = (HocPhan) cboHP.getSelectedItem();
        if (sv == null || hp == null) {
            baoLoi("Vui lòng chọn dòng điểm cần xóa!");
            return;
        }
        int hk = (Integer) cboHocKy.getSelectedItem();
        try {
            if (!kqService.tonTaiKhoa(sv.getMaSV(), hp.getMaHP(), hk)) {
                baoLoi("Không tìm thấy dòng điểm cần xóa!");
                return;
            }
            int chon = JOptionPane.showConfirmDialog(this,
                    "Xác nhận xóa điểm " + hp.getMaHP() + " của " + sv.getMaSV() + "?",
                    "Xóa kết quả", JOptionPane.YES_NO_OPTION);
            if (chon != JOptionPane.YES_OPTION) return;
            kqService.xoa(sv.getMaSV(), hp.getMaHP(), hk);
            taiBang(null);
            xoaTrangForm();
            JOptionPane.showMessageDialog(this, "Đã xóa kết quả!");
        } catch (SQLException e) {
            baoLoi("Lỗi khi xóa kết quả: " + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tblKQ.getSelectedRow();
        if (r < 0) return;
        String maSV = model.getValueAt(r, 0).toString();
        String maHP = model.getValueAt(r, 2).toString();
        for (int i = 0; i < cboSV.getItemCount(); i++) {
            if (cboSV.getItemAt(i).getMaSV().equals(maSV)) {
                cboSV.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cboHP.getItemCount(); i++) {
            if (cboHP.getItemAt(i).getMaHP().equals(maHP)) {
                cboHP.setSelectedIndex(i);
                break;
            }
        }
        cboHocKy.setSelectedItem(Integer.parseInt(model.getValueAt(r, 4).toString()));

        cboSV.setEnabled(false);
        cboHP.setEnabled(false);
        cboHocKy.setEnabled(false);

        txtDiemQT.setText(model.getValueAt(r, 5).toString());
        txtDiemThi.setText(model.getValueAt(r, 6).toString());
        txtDiemTK.setText(model.getValueAt(r, 7).toString());
    }

    private void xoaTrangForm() {
        cboSV.setEnabled(true);
        cboHP.setEnabled(true);
        cboHocKy.setEnabled(true);
        if (cboSV.getItemCount() > 0) cboSV.setSelectedIndex(0);
        if (cboHP.getItemCount() > 0) cboHP.setSelectedIndex(0);
        cboHocKy.setSelectedIndex(0);
        txtDiemQT.setText("0");
        txtDiemThi.setText("0");
        txtDiemTK.setText("0");
        tblKQ.clearSelection();
    }

    private void baoLoi(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.ERROR_MESSAGE);
    }
}

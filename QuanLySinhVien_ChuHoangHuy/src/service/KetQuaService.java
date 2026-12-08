package service;

import connect.KetNoiSQL;
import entity.KetQua;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KetQuaService {

    public List<KetQua> getAll() throws SQLException {
        String sql = "SELECT kq.MaSV, sv.HoTen, kq.MaHP, hp.TenHP, kq.HocKy, "
                   + "kq.DiemQuaTrinh, kq.DiemThi, kq.DiemTongKet "
                   + "FROM KetQua kq "
                   + "INNER JOIN SinhVien sv ON kq.MaSV = sv.MaSV "
                   + "INNER JOIN HocPhan hp ON kq.MaHP = hp.MaHP "
                   + "ORDER BY kq.HocKy, kq.MaSV";
        List<KetQua> ds = new ArrayList<>();
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        }
        return ds;
    }

    public List<KetQua> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT kq.MaSV, sv.HoTen, kq.MaHP, hp.TenHP, kq.HocKy, "
                   + "kq.DiemQuaTrinh, kq.DiemThi, kq.DiemTongKet "
                   + "FROM KetQua kq "
                   + "INNER JOIN SinhVien sv ON kq.MaSV = sv.MaSV "
                   + "INNER JOIN HocPhan hp ON kq.MaHP = hp.MaHP "
                   + "WHERE kq.MaSV LIKE ? OR sv.HoTen LIKE N'%' + ? + N'%' "
                   + "   OR kq.MaHP LIKE ? OR hp.TenHP LIKE N'%' + ? + N'%' "
                   + "ORDER BY kq.HocKy, kq.MaSV";
        List<KetQua> ds = new ArrayList<>();
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String k = tuKhoa.trim();
            ps.setString(1, "%" + k + "%");
            ps.setNString(2, k);
            ps.setString(3, "%" + k + "%");
            ps.setNString(4, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(docDong(rs));
                }
            }
        }
        return ds;
    }

    public boolean tonTaiKhoa(String maSV, String maHP, int hocKy) throws SQLException {
        String sql = "SELECT 1 FROM KetQua WHERE MaSV = ? AND MaHP = ? AND HocKy = ?";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, maSV);
            ps.setString(2, maHP);
            ps.setInt(3, hocKy);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void them(KetQua kq) throws SQLException {
        String sql = "INSERT INTO KetQua (MaSV, MaHP, HocKy, DiemQuaTrinh, DiemThi, DiemTongKet) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, kq.getMaSV());
            ps.setString(2, kq.getMaHP());
            ps.setInt(3, kq.getHocKy());
            ps.setDouble(4, kq.getDiemQuaTrinh());
            ps.setDouble(5, kq.getDiemThi());
            ps.setDouble(6, kq.getDiemTongKet());
            ps.executeUpdate();
        }
    }

    public void sua(KetQua kq) throws SQLException {
        String sql = "UPDATE KetQua SET DiemQuaTrinh = ?, DiemThi = ?, DiemTongKet = ? "
                   + "WHERE MaSV = ? AND MaHP = ? AND HocKy = ?";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDouble(1, kq.getDiemQuaTrinh());
            ps.setDouble(2, kq.getDiemThi());
            ps.setDouble(3, kq.getDiemTongKet());
            ps.setString(4, kq.getMaSV());
            ps.setString(5, kq.getMaHP());
            ps.setInt(6, kq.getHocKy());
            ps.executeUpdate();
        }
    }

    public void xoa(String maSV, String maHP, int hocKy) throws SQLException {
        String sql = "DELETE FROM KetQua WHERE MaSV = ? AND MaHP = ? AND HocKy = ?";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, maSV);
            ps.setString(2, maHP);
            ps.setInt(3, hocKy);
            ps.executeUpdate();
        }
    }

    private KetQua docDong(ResultSet rs) throws SQLException {
        KetQua kq = new KetQua(
                rs.getString("MaSV"),
                rs.getString("MaHP"),
                rs.getInt("HocKy"),
                rs.getDouble("DiemQuaTrinh"),
                rs.getDouble("DiemThi"),
                rs.getDouble("DiemTongKet")
        );
        kq.setHoTenSV(rs.getNString("HoTen"));
        kq.setTenHP(rs.getNString("TenHP"));
        return kq;
    }
}

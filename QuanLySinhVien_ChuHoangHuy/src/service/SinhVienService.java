package service;

import connect.KetNoiSQL;
import entity.SinhVien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SinhVienService {

    public List<SinhVien> getAll() throws SQLException {
        String sql = "SELECT MaSV, HoTen, NgaySinh, GioiTinh, Lop, QueQuan, SoDienThoai "
                   + "FROM SinhVien ORDER BY MaSV";
        List<SinhVien> ds = new ArrayList<>();
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        }
        return ds;
    }

    public List<SinhVien> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT MaSV, HoTen, NgaySinh, GioiTinh, Lop, QueQuan, SoDienThoai "
                   + "FROM SinhVien "
                   + "WHERE MaSV LIKE ? OR HoTen LIKE N'%' + ? + N'%' OR Lop LIKE ? "
                   + "ORDER BY MaSV";
        List<SinhVien> ds = new ArrayList<>();
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String k = tuKhoa.trim();
            ps.setString(1, "%" + k + "%");
            ps.setNString(2, k);
            ps.setString(3, "%" + k + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(docDong(rs));
                }
            }
        }
        return ds;
    }

    public boolean tonTaiMa(String maSV) throws SQLException {
        String sql = "SELECT 1 FROM SinhVien WHERE MaSV = ?";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, maSV);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void them(SinhVien sv) throws SQLException {
        String sql = "INSERT INTO SinhVien (MaSV, HoTen, NgaySinh, GioiTinh, Lop, QueQuan, SoDienThoai) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, sv.getMaSV());
            ps.setNString(2, sv.getHoTen());
            ps.setDate(3, sv.getNgaySinh());
            ps.setNString(4, sv.getGioiTinh());
            ps.setString(5, sv.getLop());
            setNullableNString(ps, 6, sv.getQueQuan());
            setNullableString(ps, 7, sv.getSoDienThoai());
            ps.executeUpdate();
        }
    }

    public void sua(SinhVien sv) throws SQLException {
        String sql = "UPDATE SinhVien SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, Lop = ?, "
                   + "QueQuan = ?, SoDienThoai = ? WHERE MaSV = ?";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setNString(1, sv.getHoTen());
            ps.setDate(2, sv.getNgaySinh());
            ps.setNString(3, sv.getGioiTinh());
            ps.setString(4, sv.getLop());
            setNullableNString(ps, 5, sv.getQueQuan());
            setNullableString(ps, 6, sv.getSoDienThoai());
            ps.setString(7, sv.getMaSV());
            ps.executeUpdate();
        }
    }

    public void xoa(String maSV) throws SQLException {
        String sql = "DELETE FROM SinhVien WHERE MaSV = ?";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, maSV);
            ps.executeUpdate();
        }
    }

    private SinhVien docDong(ResultSet rs) throws SQLException {
        return new SinhVien(
                rs.getString("MaSV"),
                rs.getNString("HoTen"),
                rs.getDate("NgaySinh"),
                rs.getNString("GioiTinh"),
                rs.getString("Lop"),
                rs.getNString("QueQuan"),
                rs.getString("SoDienThoai")
        );
    }

    private void setNullableString(PreparedStatement ps, int idx, String val) throws SQLException {
        if (val == null || val.trim().isEmpty()) {
            ps.setNull(idx, Types.VARCHAR);
        } else {
            ps.setString(idx, val.trim());
        }
    }

    private void setNullableNString(PreparedStatement ps, int idx, String val) throws SQLException {
        if (val == null || val.trim().isEmpty()) {
            ps.setNull(idx, Types.NVARCHAR);
        } else {
            ps.setNString(idx, val.trim());
        }
    }
}

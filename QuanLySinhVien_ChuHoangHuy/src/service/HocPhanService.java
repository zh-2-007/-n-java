package service;

import connect.KetNoiSQL;
import entity.HocPhan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HocPhanService {

    public List<HocPhan> getAll() throws SQLException {
        String sql = "SELECT MaHP, TenHP, SoTinChi, SoTiet FROM HocPhan ORDER BY MaHP";
        List<HocPhan> ds = new ArrayList<>();
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        }
        return ds;
    }

    public List<HocPhan> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT MaHP, TenHP, SoTinChi, SoTiet FROM HocPhan "
                   + "WHERE MaHP LIKE ? OR TenHP LIKE N'%' + ? + N'%' ORDER BY MaHP";
        List<HocPhan> ds = new ArrayList<>();
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String k = tuKhoa.trim();
            ps.setString(1, "%" + k + "%");
            ps.setNString(2, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(docDong(rs));
                }
            }
        }
        return ds;
    }

    public boolean tonTaiMa(String maHP) throws SQLException {
        String sql = "SELECT 1 FROM HocPhan WHERE MaHP = ?";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, maHP);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void them(HocPhan hp) throws SQLException {
        String sql = "INSERT INTO HocPhan (MaHP, TenHP, SoTinChi, SoTiet) VALUES (?, ?, ?, ?)";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, hp.getMaHP());
            ps.setNString(2, hp.getTenHP());
            ps.setInt(3, hp.getSoTinChi());
            ps.setInt(4, hp.getSoTiet());
            ps.executeUpdate();
        }
    }

    public void sua(HocPhan hp) throws SQLException {
        String sql = "UPDATE HocPhan SET TenHP = ?, SoTinChi = ?, SoTiet = ? WHERE MaHP = ?";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setNString(1, hp.getTenHP());
            ps.setInt(2, hp.getSoTinChi());
            ps.setInt(3, hp.getSoTiet());
            ps.setString(4, hp.getMaHP());
            ps.executeUpdate();
        }
    }

    public void xoa(String maHP) throws SQLException {
        String sql = "DELETE FROM HocPhan WHERE MaHP = ?";
        try (Connection cn = KetNoiSQL.open();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, maHP);
            ps.executeUpdate();
        }
    }

    private HocPhan docDong(ResultSet rs) throws SQLException {
        return new HocPhan(
                rs.getString("MaHP"),
                rs.getNString("TenHP"),
                rs.getInt("SoTinChi"),
                rs.getInt("SoTiet")
        );
    }
}

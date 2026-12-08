package entity;

public class KetQua {
    private String maSV;
    private String maHP;
    private int hocKy;
    private double diemQuaTrinh;
    private double diemThi;
    private double diemTongKet;
    private String hoTenSV;
    private String tenHP;

    public KetQua() {
    }

    public KetQua(String maSV, String maHP, int hocKy,
                  double diemQuaTrinh, double diemThi, double diemTongKet) {
        this.maSV = maSV;
        this.maHP = maHP;
        this.hocKy = hocKy;
        this.diemQuaTrinh = diemQuaTrinh;
        this.diemThi = diemThi;
        this.diemTongKet = diemTongKet;
    }

    public String getMaSV() { return maSV; }
    public void setMaSV(String maSV) { this.maSV = maSV; }

    public String getMaHP() { return maHP; }
    public void setMaHP(String maHP) { this.maHP = maHP; }

    public int getHocKy() { return hocKy; }
    public void setHocKy(int hocKy) { this.hocKy = hocKy; }

    public double getDiemQuaTrinh() { return diemQuaTrinh; }
    public void setDiemQuaTrinh(double diemQuaTrinh) { this.diemQuaTrinh = diemQuaTrinh; }

    public double getDiemThi() { return diemThi; }
    public void setDiemThi(double diemThi) { this.diemThi = diemThi; }

    public double getDiemTongKet() { return diemTongKet; }
    public void setDiemTongKet(double diemTongKet) { this.diemTongKet = diemTongKet; }

    public String getHoTenSV() { return hoTenSV; }
    public void setHoTenSV(String hoTenSV) { this.hoTenSV = hoTenSV; }

    public String getTenHP() { return tenHP; }
    public void setTenHP(String tenHP) { this.tenHP = tenHP; }
}

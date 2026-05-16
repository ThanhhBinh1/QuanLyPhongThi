package model;

import java.util.HashSet;
import java.util.Set;

public class CanBo {
    private String maGV;
    private String hoTen;
    private String ngaySinh;
    private String donViCongTac;

    private Set<String> cacPhongDaGac = new HashSet<>();
    private Set<String> cacCanBoDaGhepCung = new HashSet<>();

    public CanBo(String maGV, String hoTen, String ngaySinh, String donViCongTac) {
        this.maGV = maGV;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.donViCongTac = donViCongTac;
    }

    public void themPhongDaGac(String tenPhong) { this.cacPhongDaGac.add(tenPhong); }
    public boolean daTungGacPhong(String tenPhong) { return this.cacPhongDaGac.contains(tenPhong); }
    public void themNguoiGhepCung(String maGVKhac) { this.cacCanBoDaGhepCung.add(maGVKhac); }
    public boolean daTungGhepCung(String maGVKhac) { return this.cacCanBoDaGhepCung.contains(maGVKhac); }

    public String getMaGV() { return maGV; }
    public String getHoTen() { return hoTen; }
    public String getNgaySinh() { return ngaySinh; }
    public String getDonViCongTac() { return donViCongTac; }
}
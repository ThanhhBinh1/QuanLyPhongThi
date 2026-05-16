package model;

public class PhongThi {
    private String tenPhong;
    private String ghiChu;

    public PhongThi(String tenPhong, String ghiChu) {
        this.tenPhong = tenPhong;
        this.ghiChu = ghiChu;
    }

    public String getTenPhong() { return tenPhong; }
    public String getGhiChu() { return ghiChu; }
}
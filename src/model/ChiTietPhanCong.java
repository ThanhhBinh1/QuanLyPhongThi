package model;

public class ChiTietPhanCong {
    private PhongThi phongThi;
    private CanBo giamThi1;
    private CanBo giamThi2;
    private int caThi;

    public ChiTietPhanCong(PhongThi phongThi, CanBo giamThi1, CanBo giamThi2, int caThi) {
        this.phongThi = phongThi;
        this.giamThi1 = giamThi1;
        this.giamThi2 = giamThi2;
        this.caThi = caThi;
    }

    public PhongThi getPhongThi() { return phongThi; }
    public CanBo getGiamThi1() { return giamThi1; }
    public CanBo getGiamThi2() { return giamThi2; }
    public int getCaThi() { return caThi; }
}
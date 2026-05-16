package model;

public class ChiTietGiamSat {
    private CanBo canBo;
    private String khuVucGiamSat;
    private int caThi;

    public ChiTietGiamSat(CanBo canBo, String khuVucGiamSat, int caThi) {
        this.canBo = canBo;
        this.khuVucGiamSat = khuVucGiamSat;
        this.caThi = caThi;
    }

    public CanBo getCanBo() { return canBo; }
    public String getKhuVucGiamSat() { return khuVucGiamSat; }
    public int getCaThi() { return caThi; }
}
package model;

import java.util.List;

public class KetQuaCaThi {
    private List<ChiTietPhanCong> dsPhanCong;
    private List<ChiTietGiamSat> dsGiamSat;

    public KetQuaCaThi(List<ChiTietPhanCong> dsPhanCong, List<ChiTietGiamSat> dsGiamSat) {
        this.dsPhanCong = dsPhanCong;
        this.dsGiamSat = dsGiamSat;
    }

    public List<ChiTietPhanCong> getDsPhanCong() { return dsPhanCong; }
    public List<ChiTietGiamSat> getDsGiamSat() { return dsGiamSat; }
}
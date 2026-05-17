package util;

import model.*;
import java.sql.*;
import java.util.*;

public class SchedulerService {
    public static int layCaThiTiepTheo() throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT COALESCE(MAX(CaThi), 0) + 1 AS TiepTheo FROM PhanCong";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("TiepTheo");
                }
            }
        }
        return 1;
    }

    public static KetQuaCaThi phanCongTuDong(List<CanBo> tatCaCanBo, List<PhongThi> dsPhong) throws Exception {
        int caThiHienTai = layCaThiTiepTheo();
        int soPhong = dsPhong.size();
        
        // Tải toàn bộ vết phân công lịch sử từ các ca trước lên bộ nhớ RAM
        napLichSuTuDatabase(tatCaCanBo, caThiHienTai);

        List<CanBo> pool = new ArrayList<>(tatCaCanBo);
        Collections.shuffle(pool);

        List<ChiTietPhanCong> dsPhanCong = new ArrayList<>();
        
        // Tiến hành lọc tìm Giám thị 1 và Giám thị 2 dựa theo các luật loại trừ ca trước
        for (PhongThi phong : dsPhong) {
            if (pool.size() < 2) {
                // Không đủ 2 người cho phòng này, dừng phân công phòng
                break;
            }

            CanBo gt1 = timCanBoPhuHop(pool, phong, null, caThiHienTai);
            pool.remove(gt1);
            
            CanBo gt2 = timCanBoPhuHop(pool, phong, gt1, caThiHienTai);
            pool.remove(gt2);
            
            dsPhanCong.add(new ChiTietPhanCong(phong, gt1, gt2, caThiHienTai));
        }

        // HƯỚNG MỚI: Chia giám sát hành lang theo cụm 5-7 phòng
        List<ChiTietGiamSat> dsGiamSat = chiaGiamSatHanhLang(pool, dsPhong, caThiHienTai);

        KetQuaCaThi ketQua = new KetQuaCaThi(dsPhanCong, dsGiamSat);
        
        // Lưu dữ liệu vào CSDL
        luuKetQuaVaoDatabase(caThiHienTai, ketQua);
        
        return ketQua;
    }

    private static CanBo timCanBoPhuHop(List<CanBo> pool, PhongThi phong, CanBo partner, int caThi) {
        for (CanBo cb : pool) {
            if (caThi == 1) return cb;
            
            boolean chuaTungCoiPhongNay = !cb.daTungGacPhong(phong.getTenPhong());
            boolean chuaTungChungVoiNguoiNay = (partner == null) || !cb.daTungGhepCung(partner.getMaGV());
            
            if (chuaTungCoiPhongNay && chuaTungChungVoiNguoiNay) {
                return cb;
            }
        }
        return pool.get(0); // Giải pháp dự phòng nếu tất cả cán bộ đều dính lịch sử
    }

    private static List<ChiTietGiamSat> chiaGiamSatHanhLang(List<CanBo> pool, List<PhongThi> dsPhong, int caThi) {
        List<ChiTietGiamSat> result = new ArrayList<>();
        if (pool.isEmpty() || dsPhong.isEmpty()) return result;

        int soP = dsPhong.size();
        
        // Mục tiêu lý tưởng là 6 phòng cho 1 người giám sát (để dao động trong khoảng 5-7)
        int TARGET_ROOMS_PER_SUPERVISOR = 6;
        
        // Tính số lượng giám sát viên cần thiết để đáp ứng
        int soGSCanThiet = (int) Math.ceil((double) soP / TARGET_ROOMS_PER_SUPERVISOR);
        
        // Nếu số cán bộ rảnh rỗi ít hơn số giám sát cần thiết, ta đành dùng hết những người đang có
        if (soGSCanThiet > pool.size()) {
            soGSCanThiet = pool.size();
        }

        int phongMoiNguoi = soP / soGSCanThiet;
        int du = soP % soGSCanThiet;
        int currentIdx = 0;

        // Chỉ lấy đúng số lượng cán bộ cần thiết để chia
        for (int i = 0; i < soGSCanThiet; i++) {
            CanBo cb = pool.get(i);
            
            // Chia đều số dư cho những người đầu tiên
            int take = phongMoiNguoi + (du > 0 ? 1 : 0);
            du--;
            
            int start = currentIdx;
            int end = currentIdx + take - 1;
            
            if (start >= soP) break;

            String khuVuc = (start == end) ? "Phòng " + dsPhong.get(start).getTenPhong() 
                            : "Từ " + dsPhong.get(start).getTenPhong() + " đến " + dsPhong.get(end).getTenPhong();
            
            result.add(new ChiTietGiamSat(cb, khuVuc, caThi));
            currentIdx = end + 1;
        }
        return result;
    }

    public static void dongBoDuLieuGoc(List<CanBo> dsCB, List<PhongThi> dsP) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            conn.createStatement().execute("SET FOREIGN_KEY_CHECKS=0;");

            // Đã fix: Bổ sung NgaySinh vào câu lệnh SQL
            String sqlCB = "INSERT INTO CanBo (MaGV, HoTen, NgaySinh, DonViCongTac) " +
                           "VALUES (?,?,?,?) ON DUPLICATE KEY UPDATE " +
                           "HoTen=VALUES(HoTen), NgaySinh=VALUES(NgaySinh), DonViCongTac=VALUES(DonViCongTac)";
            try (PreparedStatement ps = conn.prepareStatement(sqlCB)) {
                for (CanBo c : dsCB) {
                    ps.setString(1, c.getMaGV());
                    ps.setString(2, c.getHoTen());
                    ps.setString(3, c.getNgaySinh()); // Lấy ngày sinh chuẩn YYYY-MM-DD từ Model
                    ps.setString(4, c.getDonViCongTac());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // Đã fix: Khóa chặt 2 cột PhongThi và DiaDiem, tránh insert nhầm vào ID
            String sqlP = "INSERT INTO PhongThi (PhongThi, DiaDiem) VALUES (?,?) ON DUPLICATE KEY UPDATE DiaDiem=VALUES(DiaDiem)";
            try (PreparedStatement ps = conn.prepareStatement(sqlP)) {
                for (PhongThi p : dsP) {
                    ps.setString(1, p.getTenPhong());
                    ps.setString(2, p.getGhiChu());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.createStatement().execute("SET FOREIGN_KEY_CHECKS=1;");
        }
    }

    public static void luuKetQuaVaoDatabase(int caThi, KetQuaCaThi kq) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO PhanCong (MaGV, PhongThi, VaiTro, CaThi) VALUES (?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (ChiTietPhanCong pc : kq.getDsPhanCong()) {
                    ps.setString(1, pc.getGiamThi1().getMaGV());
                    ps.setString(2, pc.getPhongThi().getTenPhong());
                    ps.setString(3, "Giám thị 1");
                    ps.setInt(4, caThi);
                    ps.addBatch();

                    ps.setString(1, pc.getGiamThi2().getMaGV());
                    ps.setString(2, pc.getPhongThi().getTenPhong());
                    ps.setString(3, "Giám thị 2");
                    ps.setInt(4, caThi);
                    ps.addBatch();
                }
                for (ChiTietGiamSat gs : kq.getDsGiamSat()) {
                    ps.setString(1, gs.getCanBo().getMaGV());
                    ps.setNull(2, java.sql.Types.VARCHAR); 
                    ps.setString(3, "Giám sát");
                    ps.setInt(4, caThi);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
    }

    public static void napLichSuTuDatabase(List<CanBo> dsCanBo, int caThi) throws Exception {
        if (caThi <= 1) return;
        Map<String, CanBo> map = new HashMap<>();
        for (CanBo cb : dsCanBo) map.put(cb.getMaGV(), cb);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT MaGV, PhongThi, VaiTro, CaThi FROM PhanCong WHERE CaThi < ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, caThi);
                try (ResultSet rs = ps.executeQuery()) {
                    Map<String, List<String>> capGiamThi = new HashMap<>();

                    while (rs.next()) {
                        String maGV = rs.getString("MaGV");
                        String phong = rs.getString("PhongThi");
                        String vaiTro = rs.getString("VaiTro");
                        int ca = rs.getInt("CaThi");

                        CanBo cb = map.get(maGV);
                        if (cb != null && phong != null) {
                            cb.themPhongDaGac(phong);
                        }

                        if (vaiTro != null && vaiTro.startsWith("Giám thị") && phong != null) {
                            String key = ca + "_" + phong;
                            capGiamThi.putIfAbsent(key, new ArrayList<>());
                            capGiamThi.get(key).add(maGV);
                        }
                    }

                    for (List<String> listGV : capGiamThi.values()) {
                        if (listGV.size() == 2) {
                            CanBo cb1 = map.get(listGV.get(0));
                            CanBo cb2 = map.get(listGV.get(1));
                            if (cb1 != null && cb2 != null) {
                                cb1.themNguoiGhepCung(cb2.getMaGV());
                                cb2.themNguoiGhepCung(cb1.getMaGV());
                            }
                        }
                    }
                }
            }
        }
    }
}
package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import model.CanBo;
import model.KetQuaCaThi;
import model.PhongThi;
import util.ExcelHelper;
import util.SchedulerService;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@WebServlet("/PhanCongServlet")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, maxFileSize = 1024 * 1024 * 10)
public class PhanCongServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        try {
            Part fileCanBoPart = request.getPart("fileCanBo");
            Part filePhongThiPart = request.getPart("filePhongThi");

            InputStream isCanBo = fileCanBoPart.getInputStream();
            InputStream isPhong = filePhongThiPart.getInputStream();

            List<CanBo> dsCanBo = ExcelHelper.docDanhSachCanBo(isCanBo);
            List<PhongThi> dsPhong = ExcelHelper.docDanhSachPhongThi(isPhong);

            // Đồng bộ ghi đè dữ liệu Excel gốc vào bảng Danh mục chính trước
            SchedulerService.dongBoDuLieuGoc(dsCanBo, dsPhong);

            // Thuật toán tự xác định số ca thi bằng cách check dữ liệu SQL cũ
            int caThiHienTai = SchedulerService.layCaThiTiepTheo();
            KetQuaCaThi ketQua = SchedulerService.phanCongTuDong(dsCanBo, dsPhong);

            byte[] bytesPhanCong = ExcelHelper.xuatFilePhanCongBytes(ketQua.getDsPhanCong());
            byte[] bytesGiamSat = ExcelHelper.xuatFileGiamSatBytes(ketQua.getDsGiamSat());

            // Thiết lập đóng gói và ép xuất file ZIP tải về máy
            response.setContentType("application/zip");
            response.setHeader("Content-Disposition", "attachment; filename=\"KetQuaPhanCong_Ca" + caThiHienTai + ".zip\"");

            try (ZipOutputStream zos = new ZipOutputStream(response.getOutputStream())) {
                zos.putNextEntry(new ZipEntry("DANHSACHPHANCONG.xlsx"));
                zos.write(bytesPhanCong);
                zos.closeEntry();

                zos.putNextEntry(new ZipEntry("DANHSACHGIAMSAT.xlsx"));
                zos.write(bytesGiamSat);
                zos.closeEntry();
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("index.jsp").forward(request, response);
        }
    }
}
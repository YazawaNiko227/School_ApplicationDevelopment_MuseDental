package dao;

import connectDB.ConnectDB;
import entity.BaoCaoDoanhThu;
import entity.BaoCaoDoanhThu.NhomDoanhThu;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Thống kê doanh thu theo ngày / theo tháng từ hóa đơn đã thanh toán hoặc đang
 * trả góp.
 */
public class ThongKeDoanhThuDAO {
    public static final String THEO_NGAY = "Theo ngày";
    public static final String THEO_THANG = "Theo tháng";

    public BaoCaoDoanhThu thongKe(LocalDate tuNgay, LocalDate denNgay, String cachNhom)
            throws SQLException {
        if (tuNgay == null || denNgay == null || tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException("Khoảng ngày báo cáo không hợp lệ.");
        }
        List<NhomDoanhThu> dsNhom = layNhomDoanhThu(tuNgay, denNgay, bieuThucNhom(cachNhom));

        int soHoaDon = 0;
        double tong = 0;
        double tienDichVu = 0;
        double tienThuoc = 0;
        for (NhomDoanhThu nhom : dsNhom) {
            soHoaDon += nhom.getSoHoaDon();
            tong += nhom.getTongDoanhThu();
            tienDichVu += nhom.getTienDichVu();
            tienThuoc += nhom.getTienThuoc();
        }
        return new BaoCaoDoanhThu(soHoaDon, tong, tienDichVu, tienThuoc, dsNhom);
    }

    private static String bieuThucNhom(String cachNhom) {
        if (THEO_NGAY.equals(cachNhom)) {
            return "CONVERT(char(10), hd.NgayLap, 23)";
        }
        if (THEO_THANG.equals(cachNhom)) {
            return "CONVERT(char(7), hd.NgayLap, 126)";
        }
        throw new IllegalArgumentException("Cách nhóm báo cáo không hợp lệ.");
    }

    private List<NhomDoanhThu> layNhomDoanhThu(LocalDate tuNgay, LocalDate denNgay,
            String bieuThucNhom) throws SQLException {
        // Mỗi hóa đơn: tiền dịch vụ (ChiTietHoaDon) + tiền thuốc (ChiTietHoaDonThuoc),
        // sau đó gom theo ngày/tháng.
        String sql = "SELECT " + bieuThucNhom + " AS TenNhom, "
                + "COUNT(*) AS SoHoaDon, "
                + "SUM(ISNULL(dv.Tien, 0) + ISNULL(th.Tien, 0)) AS TongDoanhThu, "
                + "SUM(ISNULL(dv.Tien, 0)) AS TienDichVu, "
                + "SUM(ISNULL(th.Tien, 0)) AS TienThuoc "
                + "FROM HoaDon hd "
                + "OUTER APPLY (SELECT SUM(SoLuong * DonGiaTaiThoiDiem) AS Tien "
                + "FROM ChiTietHoaDon WHERE MaHoaDon = hd.MaHoaDon) dv "
                + "OUTER APPLY (SELECT SUM(SoLuong * DonGiaTaiThoiDiem) AS Tien "
                + "FROM ChiTietHoaDonThuoc WHERE MaHoaDon = hd.MaHoaDon) th "
                + "WHERE hd.NgayLap BETWEEN ? AND ? "
                + "AND hd.TrangThaiThanhToan IN (N'Da thanh toan', N'Dang tra gop') "
                + "GROUP BY " + bieuThucNhom + " ORDER BY TenNhom";

        List<NhomDoanhThu> ds = new ArrayList<>();
        try (PreparedStatement ps = ConnectDB.getConnection().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tuNgay));
            ps.setDate(2, Date.valueOf(denNgay));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new NhomDoanhThu(rs.getString("TenNhom"), rs.getInt("SoHoaDon"),
                            rs.getDouble("TongDoanhThu"), rs.getDouble("TienDichVu"),
                            rs.getDouble("TienThuoc")));
                }
            }
        }
        return ds;
    }
}
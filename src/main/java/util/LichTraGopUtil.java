package util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LichTraGopUtil {
    private static final String LOI_SO_DOT = "Số đợt trả góp phải từ 2 đến 12.";

    private LichTraGopUtil() {
    }

    public static String loiNeuSoDotKhongHopLe(int soDot) {
        return soDot < 0 || soDot == 1 || soDot > 12 ? LOI_SO_DOT : null;
    }

    public static List<Double> chia(double tongTien, int soDot) {
        if (!Double.isFinite(tongTien) || tongTien <= 0) {
            throw new IllegalArgumentException("Tổng tiền phải lớn hơn 0.");
        }
        if (soDot < 2 || soDot > 12) {
            throw new IllegalArgumentException(LOI_SO_DOT);
        }

        double soTienMoiDot = Math.floor(tongTien / soDot);
        List<Double> soTienCacDot = new ArrayList<>(soDot);
        for (int i = 0; i < soDot; i++) {
            double soTienDot = i == soDot - 1
                    ? tongTien - soTienMoiDot * (soDot - 1)
                    : soTienMoiDot;
            soTienCacDot.add(soTienDot);
        }
        return Collections.unmodifiableList(soTienCacDot);
    }
}

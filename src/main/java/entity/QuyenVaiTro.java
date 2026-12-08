package entity;

import java.util.Objects;

public class QuyenVaiTro {
    private VaiTro vaiTro;
    private String tenChucNang;

    public QuyenVaiTro() {
    }

    public QuyenVaiTro(String maVaiTro, String tenChucNang) {
        setMaVaiTro(maVaiTro);
        setTenChucNang(tenChucNang);
    }

    public QuyenVaiTro(VaiTro vaiTro, String tenChucNang) {
        setVaiTro(vaiTro);
        setTenChucNang(tenChucNang);
    }

    public VaiTro getMaVaiTro() {
        return vaiTro;
    }

    public String getMaVaiTroId() {
        return vaiTro == null ? null : vaiTro.getMaVaiTro();
    }

    public VaiTro getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(VaiTro vaiTro) {
        if (vaiTro == null) {
            throw new IllegalArgumentException("VaiTro không được null.");
        }
        this.vaiTro = vaiTro;
    }

    public void setMaVaiTro(VaiTro vaiTro) {
        setVaiTro(vaiTro);
    }

    public void setMaVaiTro(String maVaiTro) {
        if (maVaiTro == null || maVaiTro.trim().isEmpty()) {
            throw new IllegalArgumentException("MaVaiTro không được để trống.");
        }
        if (maVaiTro.length() > 20) {
            throw new IllegalArgumentException("MaVaiTro tối đa 20 ký tự.");
        }
        this.vaiTro = new VaiTro(maVaiTro);
    }

    public String getTenChucNang() {
        return tenChucNang;
    }

    public void setTenChucNang(String tenChucNang) {
        if (tenChucNang == null || tenChucNang.trim().isEmpty()) {
            throw new IllegalArgumentException("TenChucNang không được để trống.");
        }
        if (tenChucNang.length() > 150) {
            throw new IllegalArgumentException("TenChucNang tối đa 150 ký tự.");
        }
        this.tenChucNang = tenChucNang;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof QuyenVaiTro)) {
            return false;
        }
        QuyenVaiTro other = (QuyenVaiTro) o;
        return Objects.equals(getMaVaiTroId(), other.getMaVaiTroId())
                && Objects.equals(tenChucNang, other.tenChucNang);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getMaVaiTroId(), tenChucNang);
    }

    @Override
    public String toString() {
        return "QuyenVaiTro{maVaiTro='" + getMaVaiTroId()
                + "', tenChucNang='" + tenChucNang + "'}";
    }
}

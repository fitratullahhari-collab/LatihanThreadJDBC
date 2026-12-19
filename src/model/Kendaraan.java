package model;

public class Kendaraan {
    private int id;
    private String platNomor;
    private String merk;
    private String jenis;
    private double tarifPerHari;

    public Kendaraan() {}

    public Kendaraan(int id, String platNomor, String merk, String jenis, double tarifPerHari) {
        this.id = id;
        this.platNomor = platNomor;
        this.merk = merk;
        this.jenis = jenis;
        this.tarifPerHari = tarifPerHari;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPlatNomor() { return platNomor; }
    public void setPlatNomor(String platNomor) { this.platNomor = platNomor; }

    public String getMerk() { return merk; }
    public void setMerk(String merk) { this.merk = merk; }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    public double getTarifPerHari() { return tarifPerHari; }
    public void setTarifPerHari(double tarifPerHari) { this.tarifPerHari = tarifPerHari; }
}

package thread;

public interface StatusListener {
    void onWaktuBerubah(String waktuSekarang);
    void onStatusDatabaseBerubah(boolean terhubung);
}

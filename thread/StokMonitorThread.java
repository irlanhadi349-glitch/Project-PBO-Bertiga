package thread;

import dao.BarangDAO;
import java.util.List;
import model.Barang;

public class StokMonitorThread extends Thread {
    private BarangDAO barangDAO;
    private StokListener listener;
    private int intervalMs;
    private volatile boolean running;

    public StokMonitorThread(BarangDAO barangDAO, StokListener listener, int intervalMs) {
        this.barangDAO = barangDAO;
        this.listener = listener;
        this.intervalMs = intervalMs;
        this.running = true;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (running) {
            try {
                List<Barang> daftarKosong = barangDAO.getStokKosong();
                List<Barang> daftarMenipis = barangDAO.getStokMenipis();
                if (listener != null) {
                    listener.onStokKosong(daftarKosong);
                    listener.onStokMenipis(daftarMenipis);
                }
                Thread.sleep(intervalMs);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void berhenti() {
        running = false;
        this.interrupt();
    }
}

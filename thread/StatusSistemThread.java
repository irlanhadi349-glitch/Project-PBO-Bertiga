package thread;

import database.DatabaseConnection;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StatusSistemThread extends Thread {
    private final StatusListener listener;
    private final int intervalCekDbMs;
    private volatile boolean running;
    private Thread dbMonitorThread;

    public StatusSistemThread(StatusListener listener, int intervalCekDbMs) {
        this.listener = listener;
        this.intervalCekDbMs = intervalCekDbMs;
        this.running = true;
        setName("Clock-Thread");
        setDaemon(true);
    }

    @Override
    public synchronized void start() {
        super.start();
        dbMonitorThread = new Thread(this::jalankanMonitorDatabase, "DB-Health-Thread");
        dbMonitorThread.setDaemon(true);
        dbMonitorThread.start();
    }

    @Override
    public void run() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMM yyyy | HH:mm:ss", Locale.forLanguageTag("id-ID"));
        while (running) {
            try {
                if (listener != null) {
                    listener.onWaktuBerubah(sdf.format(new Date()));
                }
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            }
        }
    }

    private void jalankanMonitorDatabase() {
        while (running) {
            try {
                boolean terhubung = DatabaseConnection.cekKoneksi();
                if (listener != null) {
                    listener.onStatusDatabaseBerubah(terhubung);
                }
                Thread.sleep(intervalCekDbMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void berhenti() {
        running = false;
        this.interrupt();
        if (dbMonitorThread != null) {
            dbMonitorThread.interrupt();
        }
    }
}

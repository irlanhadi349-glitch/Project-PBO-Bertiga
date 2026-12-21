package thread;

import java.util.List;
import model.Barang;

public interface StokListener {
    void onStokMenipis(List<Barang> daftar);
    default void onStokKosong(List<Barang> daftar) {}
}

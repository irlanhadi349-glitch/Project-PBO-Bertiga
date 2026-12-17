package model;

public abstract class User {
    private int idUser;
    private String nama;
    private String username;
    private String password;

    public User() {}

    public User(int idUser, String nama, String username, String password) {
        this.idUser = idUser;
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    public abstract String getRole();

    public abstract String[] getHakAkses();

    public boolean memilikiAkses(String kodeAkses) {
        for (String akses : getHakAkses()) {
            if (akses.equalsIgnoreCase(kodeAkses)) {
                return true;
            }
        }
        return false;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return nama + " (" + getRole() + ")";
    }
}

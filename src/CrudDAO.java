import java.util.List;


// Interface generik CrudDAO<T> untuk standarisasi operasi CRUD seluruh DAO.
public interface CrudDAO<T> {
    boolean insert(T obj);
    boolean update(T obj);
    boolean delete(int id);
    T getById(int id);
    List<T> getAll();
}

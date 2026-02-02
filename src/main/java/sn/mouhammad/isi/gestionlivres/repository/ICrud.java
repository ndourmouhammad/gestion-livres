package sn.mouhammad.isi.gestionlivres.repository;

import java.util.List;

public interface ICrud<T> {

    public List<T> findAll();
    public void save(T t);
    public void update(T t);
    public void delete(Long id);
    public T findById(Long id);
    public List<T> searchByAll (String mot);
}

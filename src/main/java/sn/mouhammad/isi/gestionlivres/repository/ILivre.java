package sn.mouhammad.isi.gestionlivres.repository;

import sn.mouhammad.isi.gestionlivres.entity.Livre;

import java.util.List;

public interface ILivre {

    public void save(Livre livre);
    public void delete(Long id);
    public void update(Livre livre);
    public Livre findById(Long id);
    public List<Livre> findAll();
    public List<Livre> searchByAll (String mot);
}

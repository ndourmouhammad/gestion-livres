package sn.mouhammad.isi.gestionlivres.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.gestionlivres.entity.Livre;
import sn.mouhammad.isi.gestionlivres.repository.ICrud;
import sn.mouhammad.isi.gestionlivres.utils.JPAUtil;

import java.util.List;

public class LivreRepository implements ICrud<Livre> {

    private EntityManager em;

    public LivreRepository() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<Livre> findAll() {
        em.clear();
        return em.createQuery("from Livre", Livre.class).getResultList();
    }

    @Override
    public void save(Livre livre) {
        this.em.getTransaction().begin();
        this.em.persist(livre);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(Livre livre) {
        this.em.getTransaction().begin();
        this.em.merge(livre);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(Long id) {
        this.em.getTransaction().begin();
        Livre l = em.find(Livre.class, id);
        if (l != null) {
            this.em.remove(l);
        }
        this.em.getTransaction().commit();
    }

    @Override
    public Livre findById(Long id) {
        return em.find(Livre.class, id);
    }


    @Override
    public List<Livre> searchByAll(String mot) {
        try {
            return em.createQuery("SELECT l FROM Livre l JOIN l.typeLivre tl WHERE " +
                            "LOWER(l.titre) LIKE LOWER(:m) OR " +
                            "LOWER(l.auteur) LIKE LOWER(:m) OR " +
                            "CAST(l.annee AS string) LIKE :m OR " +
                            "CAST(l.prix AS string) LIKE :m OR " +
                            "LOWER(tl.nom) LIKE LOWER(:m)", Livre.class)
                    .setParameter("m", "%" + mot + "%")
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}

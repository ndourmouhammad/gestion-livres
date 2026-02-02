package sn.mouhammad.isi.gestionlivres.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.gestionlivres.entity.TypeLivre;
import sn.mouhammad.isi.gestionlivres.repository.ITypeLivre;
import sn.mouhammad.isi.gestionlivres.utils.JPAUtil;

import java.util.List;

public class TypeLivreRepository implements ITypeLivre {

    private EntityManager em;

    public TypeLivreRepository() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<TypeLivre> findAll() {
        em.clear();
        return em.createQuery("from TypeLivre", TypeLivre.class).getResultList();
    }

    @Override
    public void save(TypeLivre typeLivre) {
        this.em.getTransaction().begin();
        this.em.persist(typeLivre);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(TypeLivre typeLivre) {
        this.em.getTransaction().begin();
        this.em.merge(typeLivre);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(Long id) {
        this.em.getTransaction().begin();
        TypeLivre tl = em.find(TypeLivre.class, id);
        if (tl != null) {
            this.em.remove(tl);
        }
        this.em.getTransaction().commit();
    }

    @Override
    public TypeLivre findById(Long id) {
        return em.find(TypeLivre.class, id);
    }

    @Override
    public List<TypeLivre> searchByAll(String mot) {
        try {
            return em.createQuery("SELECT tl FROM TypeLivre tl WHERE tl.nom LIKE :m", TypeLivre.class)
                    .setParameter("m", "%" + mot + "%")
                    .getResultList();
        } catch (Exception e) {
            return List.of();
        }
    }
}

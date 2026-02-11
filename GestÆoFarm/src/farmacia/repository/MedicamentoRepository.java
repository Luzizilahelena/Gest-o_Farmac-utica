package farmacia.repository;

import farmacia.model.Medicamento;
import farmacia.util.JPAUtil;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.ArrayList;

public class MedicamentoRepository {

    public MedicamentoRepository() {
        // No longer need to initialize a List or proximoId. 
        // Postgres handles IDs via @GeneratedValue.
    }

    // --- CRUD Operations ---

    public void adicionar(Medicamento medicamento) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(medicamento);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Medicamento> listarTodos() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT m FROM Medicamento m", Medicamento.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Medicamento buscarPorId(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(Medicamento.class, id);
        } finally {
            em.close();
        }
    }

    public boolean atualizar(Medicamento medicamentoAtualizado) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(medicamentoAtualizado);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            return false;
        } finally {
            em.close();
        }
    }

    public boolean remover(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            Medicamento m = em.find(Medicamento.class, id);
            if (m != null) {
                em.remove(m);
                em.getTransaction().commit();
                return true;
            }
            return false;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            return false;
        } finally {
            em.close();
        }
    }

    // --- Buscas ---

    public List<Medicamento> buscarPorNome(String nome) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT m FROM Medicamento m WHERE LOWER(m.nome) LIKE LOWER(:nome)";
            return em.createQuery(jpql, Medicamento.class)
                     .setParameter("nome", "%" + nome + "%")
                     .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Medicamento> buscarPorCategoria(String categoria) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT m FROM Medicamento m WHERE LOWER(m.categoria) = LOWER(:cat)";
            return em.createQuery(jpql, Medicamento.class)
                     .setParameter("cat", categoria)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    public List<String> getCategorias() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT DISTINCT m.categoria FROM Medicamento m", String.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    // --- Estatísticas ---

    public int getTotalMedicamentos() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(m) FROM Medicamento m", Long.class).getSingleResult();
            return count.intValue();
        } finally {
            em.close();
        }
    }

    public double getValorTotalEstoque() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            Double total = em.createQuery("SELECT SUM(m.preco * m.quantidade) FROM Medicamento m", Double.class)
                             .getSingleResult();
            return total != null ? total : 0.0;
        } finally {
            em.close();
        }
    }

    public int getTotalUnidades() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            Long total = em.createQuery("SELECT SUM(m.quantidade) FROM Medicamento m", Long.class)
                           .getSingleResult();
            return total != null ? total.intValue() : 0;
        } finally {
            em.close();
        }
    }

    public List<Medicamento> getMaisVendidos() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT m FROM Medicamento m ORDER BY m.totalVendido DESC", Medicamento.class)
                     .setMaxResults(10)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    public int getEstoqueBaixo() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(m) FROM Medicamento m WHERE m.quantidade <= 10", Long.class)
                           .getSingleResult();
            return count.intValue();
        } finally {
            em.close();
        }
    }

    public List<Medicamento> getMedicamentosEstoqueBaixo() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT m FROM Medicamento m WHERE m.quantidade <= 10", Medicamento.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    public void registrarVenda(int medicamentoId, int quantidade) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            Medicamento m = em.find(Medicamento.class, medicamentoId);
            if (m != null) {
                m.adicionarVenda(quantidade); // Updates the object
                em.merge(m); // Syncs with DB
                em.getTransaction().commit();
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
        } finally {
            em.close();
        }
    }
}
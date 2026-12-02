package com.aula;
import java.math.BigDecimal;
import java.util.List;

import org.hibernate.Session;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Main2 {

    public static void main(String[] args) {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("aulaPU");
                EntityManager em = emf.createEntityManager()) {

            ejercicio1(em);
            ejercicio2(em);
            ejercicio3(em);
            ejercicio4(em);
            ejercicio5(emf);
        }
    }

    //AulaPU es el nombre de la unidad de persitencia
    public static void ejercicio1(EntityManager em) {
        Object nombreBD = em.createNativeQuery("SELECT DATABASE()").getSingleResult();
        System.out.println("Conectado a la base de datos "+nombreBD);

        Actor actorExiste = em.find(Actor.class, 1);
        if (actorExiste != null) {
            System.out.println("Actor encontrado: " + actorExiste.getFirst_name() + " " + actorExiste.getLast_name());
        } else {
            System.out.println("El actor con ID 1 no existe.");
        }

        Actor actorNoExiste = em.find(Actor.class, 9999);
        if (actorNoExiste != null) {
            System.out.println("El actor con ID 9999 existe: " + actorNoExiste.getFirst_name());
        } else {
            System.out.println("El actor con ID 9999 no existe.");
        }
    }

    public static void ejercicio2(EntityManager em) {
        Session session = em.unwrap(Session.class);

        String hql = """
                SELECT f FROM Film f JOIN f.language l WHERE f.title LIKE :prefijo AND f.rental_rate BETWEEN :minimo AND :maximo AND l.name IN (:idiomas) ORDER BY f.title ASC, f.filmId ASC
                """;

        List<Film> peliculas = session.createQuery(hql, Film.class)
                .setParameter("prefijo", "B%")
                .setParameter("minimo", new BigDecimal("0.99"))
                .setParameter("maximo", new BigDecimal("2.99"))
                .setParameterList("idiomas", List.of("English", "French"))
                .getResultList();

        for (Film f : peliculas) {
            System.out.println(f.getFilmId() + " | " + f.getTitle() + " | " + f.getRental_rate() + " | "
                    + f.getLanguage().getName());
        }
        System.out.println("Total de películas encontradas: " + peliculas.size());
    }

    public static void ejercicio3(EntityManager em) {
        Session session = em.unwrap(Session.class);

        System.out.println("--- PÁGINA 1 (Offset 0) ---");
        List<Film> pagina1 = obtenerPaginaPeliculas(session, 0, 5);
        for (Film f : pagina1) {
            System.out.println(f.getFilmId() + " | " + f.getTitle());
        }

        System.out.println("--- PÁGINA 2 (Offset 5) ---");
        List<Film> pagina2 = obtenerPaginaPeliculas(session, 5, 5);
        for (Film f : pagina2) {
            System.out.println(f.getFilmId() + " | " + f.getTitle());
        }
    }

    private static List<Film> obtenerPaginaPeliculas(Session session, int desplazamiento, int tamano) {
        String hql = "select f from Film f join f.language l where f.title like :prefijo and f.rental_rate between :minimo and :maximo and l.name in (:idiomas) order by f.title, f.filmId";

        return session.createQuery(hql, Film.class)
                .setParameter("prefijo", "B%")
                .setParameter("minimo", new BigDecimal("0.99"))
                .setParameter("maximo", new BigDecimal("2.99"))
                .setParameterList("idiomas", List.of("English", "French"))
                .setFirstResult(desplazamiento)
                .setMaxResults(tamano)
                .getResultList();
    }

    public static void ejercicio4(EntityManager em) {
        Session session = em.unwrap(Session.class);

        String hql = "select l.name, count(f), max(f.rental_rate) from Film f join f.language l group by l.name having count(f) >= 2";

        List<Object[]> resultados = session.createQuery(hql, Object[].class).getResultList();

        for (Object[] fila : resultados) {
            String idioma = (String) fila[0];
            Long cantidad = (Long) fila[1];
            BigDecimal tarifaMax = (BigDecimal) fila[2];
            System.out.println("Idioma: " + idioma + " | Películas: " + cantidad + " | Tarifa máxima: " + tarifaMax);
        }
    }

    public static void ejercicio5(EntityManagerFactory emf) {
        Integer idGenerado = operacionA_Alta(emf);
        operacionB_SetterConfirmado(emf, idGenerado);
        operacionC_Rollback(emf, idGenerado);
        operacionD_UpdateHQL(emf, idGenerado);
    }

    private static Integer operacionA_Alta(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Actor nuevo = new Actor("PRUEBA", "ALTA");
        em.persist(nuevo);

        em.getTransaction().commit();
        Integer id = nuevo.getActor_id();
        System.out.println("Operación A (Alta) - ID generado: " + id);

        em.close();
        return id;
    }

    private static void operacionB_SetterConfirmado(EntityManagerFactory emf, Integer id) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Actor actor = em.find(Actor.class, id);
        actor.setFirst_name("CAMBIADO");

        System.out.println("Operación B - Antes de commit");
        em.getTransaction().commit();
        System.out.println("Operación B - Después de commit");

        em.close();
    }

    private static void operacionC_Rollback(EntityManagerFactory emf, Integer id) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Actor actor = em.find(Actor.class, id);
        actor.setFirst_name("SE_DESHACE");
        em.flush();

        em.getTransaction().rollback();
        em.close();

        EntityManager emVerificacion = emf.createEntityManager();
        Actor verificado = emVerificacion.find(Actor.class, id);
        System.out.println("Operación C (Tras Rollback) - Nombre en BD: " + verificado.getFirst_name());
        emVerificacion.close();
    }

    private static void operacionD_UpdateHQL(EntityManagerFactory emf, Integer id) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        int filas = em.createQuery("update Actor set last_name = :nuevoApellido where actor_id = :id")
                .setParameter("nuevoApellido", "MODIFICADO_HQL")
                .setParameter("id", id)
                .executeUpdate();

        System.out.println("Operación D (Update HQL) - Filas modificadas: " + filas);
        em.getTransaction().commit();
        em.close();
    }
}
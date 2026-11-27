package com.aula;

import java.math.BigDecimal;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.hibernate.Session;

public class EscrituraSakila {
    public static void main(String[] args) {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("aulaPU")) {
            int id;

            // PRIMER GESTOR: Ejecuta la operación de escritura dentro de una transacción
            try (EntityManager em = emf.createEntityManager()) {
                EntityTransaction tx = em.getTransaction();
                try {
                    tx.begin();
                    id = operar(em);
                    tx.commit(); // Confirma los cambios en la BD
                } catch (RuntimeException e) {
                    if (tx.isActive()) {
                        tx.rollback(); // Deshace si hay error
                    }
                    throw e;
                }
            }

            // SEGUNDO GESTOR: Verifica en la BD el resultado confirmado
            try (EntityManager em = emf.createEntityManager()) {
                Pelicula p = em.find(Pelicula.class, id);
                System.out.println(p == null 
                    ? "Sin fila para ID " + id 
                    : "Confirmado en BD -> " + id + " | " + p.getTitulo() + " | " + p.getTarifa());
            }
        }
    }

    private static int operar(EntityManager em) {
        // --- PASO 1: ALTA (INSERT) ---
        // Ejecuta esto primero, anota el ID que sale por consola y luego comenta este bloque
        int idiomaId = 1;
        if (em.find(Idioma.class, idiomaId) == null) {
            throw new IllegalStateException("El idioma debe existir");
        }
        Pelicula nueva = new Pelicula("PRACTICA HQL 2DAM", idiomaId, new BigDecimal("2.99"));
        em.persist(nueva);
        em.flush(); // Fuerza el INSERT para obtener el ID autogenerado
        return nueva.getId();

        /* 
        // --- PASO 2: MODIFICACIÓN POR SETTER ---
        // Descomenta este bloque y sustituye 1001 por el ID generado en el Paso 1
        int id = 1001; 
        Pelicula p = em.find(Pelicula.class, id);
        if (p == null || !"PRACTICA HQL 2DAM".equals(p.getTitulo())) {
            throw new IllegalStateException("Comprueba el ID de tu película");
        }
        p.setTarifa(new BigDecimal("3.49"));
        return id;
        */

        /*
        // --- PASO 3: UPDATE MASIVO CON HQL ---
        int id = 1001; // Sustituye por tu ID
        Session sesion = em.unwrap(Session.class);
        int total = sesion.createMutationQuery("""
                update Pelicula p
                set p.tarifa = :tarifa
                where p.id = :id and p.titulo = :titulo
                """)
            .setParameter("tarifa", new BigDecimal("3.99"))
            .setParameter("id", id)
            .setParameter("titulo", "PRACTICA HQL 2DAM")
            .executeUpdate();
            
        if (total != 1) {
            throw new IllegalStateException("Entidades afectadas: " + total);
        }
        return id;
        */

        /*
        // --- PASO 4: BORRADO (DELETE) ---
        int id = 1001; // Sustituye por tu ID
        Pelicula p = em.find(Pelicula.class, id);
        if (p != null) {
            em.remove(p);
        }
        return id;
        */
    }
}
package com.aula;

import java.math.BigDecimal;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.Tuple;
import org.hibernate.Session;

public class Main {
    public static void main(String[] args) {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("aulaPU");
             EntityManager em = emf.createEntityManager()) {

            // 1. Comprobación de conexión
            Object base = em.createNativeQuery("SELECT DATABASE()").getSingleResult();
            System.out.println("Base de datos conectada: " + base);

            // 2. Búsqueda directa por clave primaria (find)
            Pelicula pelicula = em.find(Pelicula.class, 1);
            if (pelicula == null) {
                System.out.println("No existe la película 1.");
            } else {
                System.out.println("Película 1: " + pelicula.getTitulo() + " | " + pelicula.getTarifa());
            }

            // 3. Obtener la sesión de Hibernate para ejecutar HQL
            Session sesion = em.unwrap(Session.class);

            // Ejemplo de consulta completa (Reto de la pág. 25: Join + Parámetros + Proyección Tuple + Límite)
            System.out.println("\n--- Catálogo en inglés hasta 2.99 ---");
            List<Tuple> filas = sesion.createSelectionQuery("""
                    select p.id as id, p.titulo as titulo, p.tarifa as tarifa
                    from Pelicula p
                    join p.idioma i
                    where i.nombre = :idioma and p.tarifa <= :tope
                    order by p.tarifa, p.id
                    """, Tuple.class)
                .setParameter("idioma", "English")
                .setParameter("tope", new BigDecimal("2.99"))
                .setMaxResults(5)
                .getResultList();

            for (Tuple fila : filas) {
                System.out.println(
                    fila.get("id", Integer.class) + " | " +
                    fila.get("titulo", String.class) + " | " +
                    fila.get("tarifa", BigDecimal.class)
                );
            }
        }
    }
}
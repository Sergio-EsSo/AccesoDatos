package com.aula;

import java.util.Comparator;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("aulaPU");
        EntityManager em = emf.createEntityManager();

        try {
            Object nombreBD = em.createNativeQuery("SELECT DATABASE()").getSingleResult();
            System.out.println("Conectado a la base de datos "+nombreBD);

            // actores ordenados por id
            List<Actor> actores = em.createQuery("""
                    SELECT a FROM Actor a ORDER BY a.actor_id
                    """, Actor.class).getResultList();

            System.out.println("ID | NOMBRE | APELLIDO");
            for (Actor a : actores) {
                System.out.println(a.getActor_id()+" | "+a.getFirst_name()+" | "+a.getLast_name());
            }
            System.out.println("El número de actores es: "+actores.size());
            System.out.println("=====================================");

            // peliculas del actor con id 1 ordenadas
            Actor actor = em.find(Actor.class, 1);
            if (actor == null) {
                System.out.println("NO existe un actor con ID 1");
            } 
            else {
                System.out.println(actor.getFirst_name()+" | "+actor.getLast_name()+":");
                
                List<Film> peliculasOrdenadas = actor.getFilms().stream()
                        .sorted(Comparator.comparing(Film::getTitle)).toList();

                for (Film f : peliculasOrdenadas) {
                    System.out.println(" - " + f.getTitle());
                }
                System.out.println("Existe un total de "+peliculasOrdenadas.size()+" películas en la base.");
            }
        } finally {
            em.close();
            emf.close();
        }
    }
}
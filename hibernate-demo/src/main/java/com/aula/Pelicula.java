package com.aula;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
@Table(name = "film")
public class Pelicula {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "film_id")
    private Integer id;

    @Column(name = "title")
    private String titulo;

    @Column(name = "language_id")
    private Integer idiomaId;

    @Column(name = "rental_rate")
    private BigDecimal tarifa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id", insertable = false, updatable = false)
    private Idioma idioma;

    protected Pelicula() {}

    public Pelicula(String titulo, Integer idiomaId, BigDecimal tarifa) {
        this.titulo = titulo;
        this.idiomaId = idiomaId;
        this.tarifa = tarifa;
    }

    // Getters y Setters necesarios (getId, getTitulo, getTarifa, getIdioma, setTarifa)
    public Integer getId() {
        return id;
    }
    /*public void setId(Integer id) {
        this.id = id;
    }*/
    public String getTitulo() {
        return titulo;
    }
    /*public void setTitulo(String titulo) {
        this.titulo = titulo;
    }*/
    /*public Integer getIdiomaId() {
        return idiomaId;
    }*/
    /*public void setIdiomaId(Integer idiomaId) {
        this.idiomaId = idiomaId;
    }*/
    public BigDecimal getTarifa() {
        return tarifa;
    }
    public void setTarifa(BigDecimal tarifa) {
        this.tarifa = tarifa;
    }
    public Idioma getIdioma() {
        return idioma;
    }
    /*public void setIdioma(Idioma idioma) {
        this.idioma = idioma;
    }*/   
}
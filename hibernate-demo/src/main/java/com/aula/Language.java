package com.aula;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name="language")
public class Language {
    @Id 
    @Column (name="language_id")
    private Integer language_id;

    @Column (name="name")
    private String name;

    // constructor + getters y setters
    protected Language(){}

    public Integer getLanguage_id() {
        return language_id;
    }
    public String getName() {
        return name;
    }
}
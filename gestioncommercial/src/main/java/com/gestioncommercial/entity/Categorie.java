package com.gestioncommercial.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Categorie {
    private int id;
    private String nom;
    private String description;

    public Categorie(String nom, String description) {
        this.nom = nom;
        this.description = description;
    }
}

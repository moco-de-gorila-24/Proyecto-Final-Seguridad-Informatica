/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalseguridadinformatica.Entidades;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Jorge
 */
@Entity
@Table(name = "eleccion")
public class Eleccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 20)
    private String estado = "CREADA";

    @OneToMany(mappedBy = "eleccion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Candidato> candidatos = new ArrayList<>();

    private Eleccion() { }

    public Eleccion(int id,String nombre) {
        this.nombre = nombre;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List<Candidato> getCandidatos() {
        return candidatos;
    }

    public void agregarCandidato(Candidato candidato) {
        candidatos.add(candidato);
    }

    public Candidato buscarCandidato(int idCandidato) {
        for (Candidato candidato : candidatos) {
            if (candidato.getId() == idCandidato) {
                return candidato;
            }
        }

        return null;
    }

    @Override
    public String toString() {
        return id + " - " + nombre + " [" + estado + "]";
    }
}

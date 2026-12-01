/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalseguridadinformatica;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Jorge
 */
public class Eleccion {
    private int id;
    private String nombre;
    private String estado;
    private List<Candidato> candidatos;

    public Eleccion(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        this.estado = "CREADA";
        this.candidatos = new ArrayList<>();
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

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalseguridadinformatica;

import java.time.LocalDateTime;

/**
 *
 * @author Jorge
 */
public class Voto {
    private int idEleccion;
    private int idCandidato;
    private LocalDateTime fechaHora;
    private String hash;
    private String hashAnterior;
    private String contenidoOriginal;

    public Voto(int idEleccion, int idCandidato, LocalDateTime fechaHora, String hash, String hashAnterior, String contenidoOriginal) {
        this.idEleccion = idEleccion;
        this.idCandidato = idCandidato;
        this.fechaHora = fechaHora;
        this.hash = hash;
        this.hashAnterior = hashAnterior;
        this.contenidoOriginal = contenidoOriginal;
    }
    
    public int getIdEleccion() {
        return idEleccion;
    }

    public int getIdCandidato() {
        return idCandidato;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getHash() {
        return hash;
    }

    public String getHashAnterior() {
        return hashAnterior;
    }
    
    public String getContenidoOriginal() {
        return contenidoOriginal;
    }
}

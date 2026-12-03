/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalseguridadinformatica.Entidades;

import java.time.LocalDateTime;

/**
 *
 * @author Jorge
 */
import java.time.LocalDateTime;
import javax.persistence.*;

@Entity
@Table(name = "voto",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_usuario", "id_eleccion"}))
public class Voto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_candidato", nullable = false, updatable = false)
    private Integer candidato;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_eleccion", nullable = false, updatable = false)
    private Integer eleccion;

    @Column(name = "fecha_hora", nullable = false, updatable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false, length = 64, updatable = false)
    private String hash;

    @Column(name = "hash_anterior", length = 64, updatable = false)
    private String hashAnterior;

    @Column(name = "contenido_original", nullable = false, length = 500, updatable = false)
    private String contenidoOriginal;

    public Voto(Integer id,Integer idCantidato, Integer idEleccion, LocalDateTime fechaHora, String hash) {
        this.id = id;
        this.candidato = idCantidato;
        this.eleccion = idEleccion;
        this.fechaHora = fechaHora;
        this.hash = hash;
    }

    public Integer getCandidato() {
        return candidato;
    }

    public void setCandidato(Integer candidato) {
        this.candidato = candidato;
    }

    public Integer getEleccion() {
        return eleccion;
    }

    public void setEleccion(Integer eleccion) {
        this.eleccion = eleccion;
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

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalseguridadinformatica;

import com.mycompany.proyectofinalseguridadinformatica.Entidades.Candidato;
import com.mycompany.proyectofinalseguridadinformatica.Entidades.Eleccion;
import com.mycompany.proyectofinalseguridadinformatica.Entidades.Voto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author Jorge
 */
public class SistemaVotaciones {
    
    private static final Map<Integer, Eleccion> elecciones = new HashMap<>();

    // Votos anonimos
    private static final Map<Integer, List<Voto>> votos = new HashMap<>();

    // Usuarios que ya votaron
    private static final Map<Integer, Set<String>> votantesPorEleccion = new HashMap<>();
    
    private static final AtomicInteger siguienteEleccion = new AtomicInteger(1);
    private static final AtomicInteger siguienteCandidato = new AtomicInteger(1);
    private static final SecureRandom random = new SecureRandom();

    public static synchronized String crearEleccion(String nombre) {
        nombre = nombre == null ? "" : nombre.trim();

        if (nombre.length() < 3 || nombre.length() > 100) {
            return "ERROR|El nombre debe tener entre 3 y 100 caracteres.";
        }

        int id = siguienteEleccion.getAndIncrement();
        Eleccion eleccion = new Eleccion(id, nombre);
        elecciones.put(id, eleccion);
        votos.put(id, new ArrayList<>());
        votantesPorEleccion.put(id, new HashSet<>());

        return "OK|Eleccion creada correctamente. ID: " + id;
    }

    public static synchronized String agregarCandidato(int idEleccion, String nombre, String descripcion) {
        Eleccion eleccion = elecciones.get(idEleccion);

        if (eleccion == null) {
            return "ERROR|La eleccion no existe.";
        }

        if (!eleccion.getEstado().equals("CREADA")) {
            return "ERROR|No se pueden agregar candidatos en este estado.";
        }

        nombre = nombre == null ? "" : nombre.trim();
        descripcion = descripcion == null ? "" : descripcion.trim();

        if (nombre.length() < 2 || nombre.length() > 80) {
            return "ERROR|Nombre de candidato invalido.";
        }

        if (descripcion.length() > 250) {
            return "ERROR|Descripcion demasiado larga.";
        }

        int id = siguienteCandidato.getAndIncrement();
        Candidato candidato = new Candidato(id, nombre, descripcion);
        eleccion.agregarCandidato(candidato);

        return "OK|Candidato registrado. ID: " + id;
    }

    public static synchronized String abrirEleccion(int idEleccion) {
        Eleccion eleccion = elecciones.get(idEleccion);

        if (eleccion == null) {
            return "ERROR|La eleccion no existe.";
        }

        if (!eleccion.getEstado().equals("CREADA")) {
            return "ERROR|La eleccion no puede abrirse.";
        }

        if (eleccion.getCandidatos().size() < 2) {
            return "ERROR|Debe haber al menos dos candidatos.";
        }

        eleccion.setEstado("ABIERTA");

        return "OK|La votacion ha sido abierta.";
    }

    public static synchronized String cerrarEleccion(int idEleccion) {
        Eleccion eleccion = elecciones.get(idEleccion);

        if (eleccion == null) {
            return "ERROR|La eleccion no existe.";
        }

        if (!eleccion.getEstado().equals("ABIERTA")) {
            return "ERROR|La eleccion no esta abierta.";
        }

        eleccion.setEstado("CERRADA");

        return "OK|La votacion ha sido cerrada.";
    }

    public static synchronized String listarElecciones() {
        if (elecciones.isEmpty()) {
            return "INFO|No hay elecciones registradas.";
        }

        StringBuilder resultado = new StringBuilder("OK|");

        for (Eleccion eleccion : elecciones.values()) {
            resultado.append(eleccion.toString()).append("\n");
        }

        return resultado.toString();
    }

    public static synchronized String listarCandidatos(int idEleccion) {
        Eleccion eleccion = elecciones.get(idEleccion);

        if (eleccion == null) {
            return "ERROR|La eleccion no existe.";
        }

        StringBuilder resultado = new StringBuilder("OK|");
        resultado.append("Candidatos de ").append(eleccion.getNombre()).append(":\n");

        for (Candidato candidato : eleccion.getCandidatos()) {
            resultado.append(candidato.toString()).append("\n");
        }

        return resultado.toString();
    }

    public static synchronized String emitirVoto(String usuario, int idEleccion, int idCandidato) {
        Eleccion eleccion = elecciones.get(idEleccion);

        if (eleccion == null) {
            return "ERROR|La eleccion no existe.";
        }

        if (!eleccion.getEstado().equals("ABIERTA")) {
            return "ERROR|La votacion no esta abierta.";
        }

        Candidato candidato = eleccion.buscarCandidato(idCandidato);

        if (candidato == null) {
            return "ERROR|El candidato no pertenece a esta eleccion.";
        }

        String usuarioNormalizado = usuario.trim().toLowerCase();
        Set<String> votantes = votantesPorEleccion.get(idEleccion);

        if (votantes.contains(usuarioNormalizado)) {
            return "ERROR|Ya has votado en esta eleccion.";
        }

        List<Voto> listaVotos = votos.get(idEleccion);
        String hashAnterior = "GENESIS";

        if (!listaVotos.isEmpty()) {
            hashAnterior = listaVotos.get(listaVotos.size() - 1).getHash();
        }

        LocalDateTime fecha = LocalDateTime.now();
        String nonce = generarNonce();
        String contenido = idEleccion + "|" + idCandidato + "|" + fecha + "|" + nonce + "|" + hashAnterior;
        String hash = generarHash(contenido);
        
        Voto voto = new Voto(idEleccion, idCandidato, fecha, hash, hashAnterior, contenido);

        // Guardar el voto anonimo
        listaVotos.add(voto);

        // Registrar que el usuario ya voto
        votantes.add(usuarioNormalizado);

        return "OK|Voto registrado correctamente.\nComprobante: " + hash + "\nFecha: " + fecha;
    }

    public static synchronized String publicarResultados(int idEleccion) {
        Eleccion eleccion = elecciones.get(idEleccion);

        if (eleccion == null) {
            return "ERROR|La eleccion no existe.";
        }

        if (!eleccion.getEstado().equals("CERRADA")) {
            return "ERROR|Primero debe cerrarse la votacion.";
        }

        List<Voto> listaVotos = votos.get(idEleccion);
        StringBuilder resultado = new StringBuilder();
        resultado.append("RESULTADOS|").append(eleccion.getNombre()).append("\n");

        int total = 0;

        for (Candidato candidato : eleccion.getCandidatos()) {
            int cantidad = 0;

            for (Voto voto : listaVotos) {
                if (voto.getIdCandidato() == candidato.getId()) {
                    cantidad++;
                }
            }

            total += cantidad;
            resultado.append(candidato.getNombre()).append(": ").append(cantidad).append(" votos\n");
        }

        resultado.append("Total de votos: ").append(total).append("\n\nHASHES DE LOS VOTOS:\n");

        for (Voto voto : listaVotos) {
            resultado.append(voto.getHash()).append("\n");
        }

        eleccion.setEstado("PUBLICADA");

        return resultado.toString();
    }

    private static String generarHash(String contenido) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(contenido.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexadecimal = new StringBuilder();

            for (byte b : hash) {
                hexadecimal.append(String.format("%02x", b & 0xff));
            }

            return hexadecimal.toString();

        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el hash.");
        }
    }

    // GENERAR VALOR ALEATORIO PARA EL VOTO
    private static String generarNonce() {
        byte[] datos = new byte[32];
        random.nextBytes(datos);
        StringBuilder resultado = new StringBuilder();

        for (byte b : datos) {
            resultado.append(String.format("%02x", b & 0xff));
        }

        return resultado.toString();
    }

    public static synchronized String verificarCadenaHashes(int idEleccion) {
        List<Voto> listaVotos = votos.get(idEleccion);

        if (listaVotos == null) {
            return "ERROR|La eleccion no existe.";
        }

        String hashAnterior = "GENESIS";

        for (Voto voto : listaVotos) {

            // Comprobar enlace con el voto anterior
            if (!voto.getHashAnterior().equals(hashAnterior)) {
                return "ERROR|La cadena de hashes fue alterada.";
            }

            // Recalcular el hash original
            String hashCalculado = generarHash(voto.getContenidoOriginal());

            if (!hashCalculado.equals(voto.getHash())) {
                return "ERROR|Se detecto una modificacion en un voto.";
            }

            hashAnterior = voto.getHash();
        }

        return "OK|Todos los hashes son correctos.";
    }
}

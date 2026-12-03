/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalseguridadinformatica.Servidor;

import com.mycompany.proyectofinalseguridadinformatica.Entidades.Usuario;
import com.mycompany.proyectofinalseguridadinformatica.SistemaVotaciones;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author Jorge
 */
public class ServerTCP {
    private static final int PUERTO = 5000;
    private static final int MAX_CONEXIONES = 10;
    private static final Semaphore limite = new Semaphore(MAX_CONEXIONES);
    private static final AtomicInteger conexionesActivas = new AtomicInteger(0);
    private static final Set<String> usuariosConectados = ConcurrentHashMap.newKeySet();

    private static final Usuario[] usuarios = {

        new Usuario("admin", "Admin123!", "ADMIN"),

        new Usuario("Angel", "12345", "VOTANTE"),
        new Usuario("Jorge", "abc123", "VOTANTE"),
        new Usuario("Luis", "password", "VOTANTE"),

        new Usuario("4", "password", "VOTANTE"),
        new Usuario("5", "password", "VOTANTE"),
        new Usuario("6", "password", "VOTANTE"),
        new Usuario("7", "password", "VOTANTE"),
        new Usuario("8", "password", "VOTANTE"),
        new Usuario("9", "password", "VOTANTE"),
        new Usuario("10", "password", "VOTANTE"),
        new Usuario("11", "password", "VOTANTE")
    };

    public static void main(String[] args) {
        System.out.println("Iniciando servidor de votaciones...");

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor escuchando en el puerto " + PUERTO);

            while (true) {
                Socket cliente = servidor.accept();

                if (limite.tryAcquire()) {

                    Thread hilo = new Thread(new ManejadorCliente(cliente));
                    hilo.start();
                } else {
                    try (PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)) {
                        salida.println("RECHAZADO|Servidor lleno. Maximo 10 conexiones.");
                    }

                    cliente.close();
                }
            }
        } catch (IOException e) {
            System.out.println("Error al iniciar el servidor:");
            e.printStackTrace();
        }
    }

    private static class ManejadorCliente implements Runnable {
        private final Socket cliente;

        public ManejadorCliente(Socket cliente) {
            this.cliente = cliente;
        }

        @Override
        public void run() {

            boolean autenticado = false;
            String nombreUsuarioActivo = null;

            try (
                BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
                PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)
            ) {
                
                salida.println("AUTENTICACION");

                String nombre = entrada.readLine();
                String contrasenia = entrada.readLine();
                Usuario usuario = autenticar(nombre, contrasenia);

                if (usuario == null) {
                    salida.println("RECHAZADO|Credenciales incorrectas.");
                    return;
                }

                String nombreNormalizado = usuario.getNombre().toLowerCase(Locale.ROOT);

                if (!usuariosConectados.add(nombreNormalizado)) {
                    salida.println("RECHAZADO|Este usuario ya tiene una sesion activa.");
                    return;
                }

                nombreUsuarioActivo = nombreNormalizado;
                autenticado = true;
                int cantidad = conexionesActivas.incrementAndGet();

                System.out.println("Usuario conectado: " + usuario.getNombre() + " | Rol: " + usuario.getRol() + " | Conexiones: " + cantidad);
                salida.println("ACEPTADO|" + usuario.getRol() + "|Bienvenido " + usuario.getNombre() + ". Conexiones: " + cantidad + "/" + MAX_CONEXIONES);
                String comando;

                while ((comando = entrada.readLine()) != null) {
                    if (comando.equalsIgnoreCase("SALIR")) {
                        salida.println("OK|Sesion finalizada.");
                        break;
                    }
                    
                    String respuesta = procesarComando(comando, usuario);
                    salida.println(respuesta.replace("\n", " ; "));
                }

            } catch (IOException e) {
                System.out.println("Se perdio la conexion con un cliente.");

            } finally {

                try {
                    cliente.close();
                } catch (IOException e) {
                }

                if (autenticado) {
                    usuariosConectados.remove(nombreUsuarioActivo);
                    int cantidad = conexionesActivas.decrementAndGet();
                    System.out.println("Cliente desconectado. Conexiones: " + cantidad);
                }

                limite.release();
            }
        }
    }

    private static Usuario autenticar(String nombre, String contrasenia) {
        if (nombre == null || contrasenia == null) {
            return null;
        }

        for (Usuario usuario : usuarios) {
            if (usuario.getNombre().equalsIgnoreCase(nombre.trim()) && usuario.getContrasenia().equals(contrasenia)) {
                return usuario;
            }
        }

        return null;
    }

    private static String procesarComando(String comando, Usuario usuario) {
        
        try {
            
            String[] partes = comando.split("\\|", -1);
            String accion = partes[0].toUpperCase(Locale.ROOT);

            boolean esAdmin = usuario.getRol().equals("ADMIN");
            boolean esVotante = usuario.getRol().equals("VOTANTE");

            switch (accion) {

                case "CREAR_ELECCION":
                    if (!esAdmin) {
                        return "ERROR|No tienes permisos de administrador.";
                    }

                    if (partes.length != 2) {
                        return "ERROR|Datos incorrectos.";
                    }

                    return SistemaVotaciones.crearEleccion(partes[1]);

                case "AGREGAR_CANDIDATO":
                    if (!esAdmin) {
                        return "ERROR|Acceso denegado.";
                    }

                    if (partes.length != 4) {
                        return "ERROR|Datos incorrectos.";
                    }

                    return SistemaVotaciones.agregarCandidato(Integer.parseInt(partes[1]), partes[2], partes[3]);

                case "ABRIR_ELECCION":
                    if (!esAdmin) {
                        return "ERROR|Acceso denegado.";
                    }

                    return SistemaVotaciones.abrirEleccion(Integer.parseInt(partes[1]));

                case "CERRAR_ELECCION":
                    if (!esAdmin) {
                        return "ERROR|Acceso denegado.";
                    }

                    return SistemaVotaciones.cerrarEleccion(Integer.parseInt(partes[1]));

                case "PUBLICAR_RESULTADOS":
                    if (!esAdmin) {
                        return "ERROR|Acceso denegado.";
                    }

                    return SistemaVotaciones.publicarResultados(Integer.parseInt(partes[1]));

                case "VERIFICAR_HASHES":
                    if (!esAdmin) {
                        return "ERROR|Acceso denegado.";
                    }

                    return SistemaVotaciones.verificarCadenaHashes(Integer.parseInt(partes[1]));

                case "LISTAR_ELECCIONES":
                    return SistemaVotaciones.listarElecciones();

                case "LISTAR_CANDIDATOS":
                    if (!esVotante && !esAdmin) {
                        return "ERROR|Rol no autorizado.";
                    }

                    return SistemaVotaciones.listarCandidatos(Integer.parseInt(partes[1]));

                case "VOTAR":
                    if (!esVotante) {
                        return "ERROR|Solo los votantes pueden emitir votos.";
                    }

                    if (partes.length != 3) {
                        return "ERROR|Datos incorrectos.";
                    }

                    return SistemaVotaciones.emitirVoto(usuario.getNombre(), Integer.parseInt(partes[1]), Integer.parseInt(partes[2]));

                default:
                    return "ERROR|Comando no reconocido.";
            }

        } catch (NumberFormatException e) {
            return "ERROR|Identificador invalido.";

        } catch (Exception e) {
            return "ERROR|No se pudo procesar la solicitud.";
        }
    }
}

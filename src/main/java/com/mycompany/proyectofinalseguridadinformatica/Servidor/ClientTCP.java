/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalseguridadinformatica.Servidor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 *
 * @author Jorge
 */
public class ClientTCP {

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);

        System.out.print("Direccion del servidor: ");
        String direccion = teclado.nextLine();
        System.out.print("Puerto: ");
        int puerto = Integer.parseInt(teclado.nextLine());

        try (Socket socket = new Socket(direccion, puerto)) {
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
            String respuesta = entrada.readLine();

            if (respuesta.startsWith("RECHAZADO")) {
                System.out.println(respuesta);
                return;
            }

            if ("AUTENTICACION".equals(respuesta)) {
                System.out.print("Nombre de usuario: ");
                String nombre = teclado.nextLine();

                System.out.print("Contrasena: ");
                String contrasenia = teclado.nextLine();
                salida.println(nombre);
                salida.println(contrasenia);
                respuesta = entrada.readLine();
            }

            if (respuesta == null) {
                System.out.println("El servidor cerro la conexion.");
                return;
            }

            if (respuesta.startsWith("RECHAZADO")) {
                System.out.println(respuesta.substring(respuesta.indexOf("|") + 1));

                return;
            }

            if (!respuesta.startsWith("ACEPTADO")) {
                System.out.println("Respuesta inesperada del servidor.");
                return;
            }

            String[] datos = respuesta.split("\\|", 3);
            String rol = datos[1];
            System.out.println(datos[2]);

            if (rol.equals("ADMIN")) {
                menuAdministrador(teclado, entrada, salida);

            } else {
                menuVotante(teclado, entrada, salida);
            }

        } catch (IOException e) {
            System.out.println("No se pudo conectar al servidor.");
            System.out.println("Verifica que el servidor este iniciado.");

        } catch (NumberFormatException e) {
            System.out.println("Puerto invalido.");
        }
    }

    private static void menuAdministrador(Scanner teclado, BufferedReader entrada, PrintWriter salida) throws IOException {
        while (true) {

            System.out.println("\n===== MENU ADMINISTRADOR =====");
            System.out.println("1. Crear eleccion");
            System.out.println("2. Registrar candidato");
            System.out.println("3. Listar elecciones");
            System.out.println("4. Abrir votacion");
            System.out.println("5. Cerrar votacion");
            System.out.println("6. Publicar resultados");
            System.out.println("7. Verificar cadena de hashes");
            System.out.println("8. Cerrar sesion");

            System.out.print("Selecciona una opcion: ");

            String opcion = teclado.nextLine();
            String comando;

            switch (opcion) {
                case "1":
                    System.out.print("Nombre de la eleccion: ");
                    String nombre = teclado.nextLine();

                    comando = "CREAR_ELECCION|" + nombre;
                    break;

                case "2":
                    System.out.print("ID de la eleccion: ");
                    String idEleccion = teclado.nextLine();

                    System.out.print("Nombre del candidato: ");
                    String nombreCandidato = teclado.nextLine();

                    System.out.print("Descripcion: ");
                    String descripcion = teclado.nextLine();

                    comando = "AGREGAR_CANDIDATO|" + idEleccion + "|" + nombreCandidato + "|" + descripcion;
                    break;

                case "3":
                    comando = "LISTAR_ELECCIONES";
                    break;

                case "4":
                    System.out.print("ID de la eleccion: ");
                    comando = "ABRIR_ELECCION|" + teclado.nextLine();
                    break;

                case "5":
                    System.out.print("ID de la eleccion: ");
                    comando = "CERRAR_ELECCION|" + teclado.nextLine();
                    break;

                case "6":
                    System.out.print("ID de la eleccion: ");
                    comando = "PUBLICAR_RESULTADOS|" + teclado.nextLine();
                    break;

                case "7":
                    System.out.print("ID de la eleccion: ");
                    comando = "VERIFICAR_HASHES|" + teclado.nextLine();
                    break;

                case "8":
                    salida.println("SALIR");
                    System.out.println(entrada.readLine());
                    return;

                default:
                    System.out.println("Opcion no valida.");
                    continue;
            }

            salida.println(comando);

            System.out.println("\nRespuesta del servidor:");
            System.out.println(entrada.readLine());
        }
    }

    private static void menuVotante(Scanner teclado, BufferedReader entrada, PrintWriter salida) throws IOException {
        while (true) {
            System.out.println("\n===== MENU VOTANTE =====");
            System.out.println("1. Consultar elecciones");
            System.out.println("2. Consultar candidatos");
            System.out.println("3. Emitir voto");
            System.out.println("4. Cerrar sesion");

            System.out.print("Selecciona una opcion: ");

            String opcion = teclado.nextLine();
            String comando;

            switch (opcion) {
                case "1":
                    comando = "LISTAR_ELECCIONES";
                    break;

                case "2":
                    System.out.print("ID de la eleccion: ");
                    comando = "LISTAR_CANDIDATOS|" + teclado.nextLine();
                    break;

                case "3":
                    System.out.print("ID de la eleccion: ");
                    String idEleccion = teclado.nextLine();

                    System.out.print("ID del candidato: ");
                    String idCandidato = teclado.nextLine();

                    comando = "VOTAR|" + idEleccion + "|" + idCandidato;
                    break;

                case "4":
                    salida.println("SALIR");
                    System.out.println(entrada.readLine());
                    return;

                default:
                    System.out.println("Opcion no valida.");
                    continue;
            }

            salida.println(comando);

            System.out.println("\nRespuesta del servidor:");
            System.out.println(entrada.readLine());
        }
    }
}

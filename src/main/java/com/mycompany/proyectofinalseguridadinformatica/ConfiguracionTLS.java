/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalseguridadinformatica;

import java.io.FileInputStream;
import java.security.KeyStore;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManagerFactory;

/**
 *
 * @author Jorge
 */
public class ConfiguracionTLS {
    private static final String PROTOCOLO = "TLSv1.3";
    private static final String TIPO_ALMACEN = "PKCS12";

    private static final String ARCHIVO_SERVIDOR = "servidor.p12";
    private static final String ARCHIVO_TRUSTSTORE = "cliente-truststore.p12";

    private ConfiguracionTLS() {

    }

    /**
     * Obtiene la contraseña de los almacenes TLS desde TLS_PASS.
     */
    private static char[] obtenerContrasena() {
        String contrasena = System.getenv("TLS_PASS");

        if (contrasena == null || contrasena.isEmpty()) {
            throw new IllegalStateException("Debes definir la variable de entorno TLS_PASS.");
        }

        return contrasena.toCharArray();
    }

    /**
     * Configura TLS para el servidor.
     * Carga la llave privada y el certificado del servidor.
     */
    private static SSLContext crearContextoServidor() throws Exception {
        char[] contrasena = obtenerContrasena();
        KeyStore keystore = KeyStore.getInstance(TIPO_ALMACEN);

        try (FileInputStream entrada = new FileInputStream(ARCHIVO_SERVIDOR)) {
            keystore.load(entrada, contrasena);
        }

        javax.net.ssl.KeyManagerFactory kmf = javax.net.ssl.KeyManagerFactory.getInstance(javax.net.ssl.KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keystore, contrasena);

        SSLContext contexto = SSLContext.getInstance(PROTOCOLO);
        contexto.init(kmf.getKeyManagers(), null, null);

        return contexto;
    }

    /**
     * Configura TLS para el cliente.
     * Carga el truststore que contiene el certificado en el que confía el cliente.
     */
    private static SSLContext crearContextoCliente() throws Exception {
        char[] contrasena = obtenerContrasena();
        KeyStore truststore = KeyStore.getInstance(TIPO_ALMACEN);

        try (FileInputStream entrada = new FileInputStream(ARCHIVO_TRUSTSTORE)) {
            truststore.load(entrada, contrasena);
        }

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(truststore);
        SSLContext contexto = SSLContext.getInstance(PROTOCOLO);
        contexto.init(null, tmf.getTrustManagers(), null);

        return contexto;
    }

    /**
     * Crea el socket que utilizará el servidor para recibir conexiones TLS.
     */
    public static SSLServerSocket crearServidor(int puerto) throws Exception {
        SSLContext contexto = crearContextoServidor();
        SSLServerSocket servidor = (SSLServerSocket) contexto.getServerSocketFactory().createServerSocket(puerto);

        servidor.setEnabledProtocols(new String[]{PROTOCOLO});

        return servidor;
    }

    /**
     * Crea el socket que utilizará el cliente para conectarse al servidor.
     */
    public static SSLSocket crearCliente(String host, int puerto) throws Exception {
        SSLContext contexto = crearContextoCliente();
        SSLSocket cliente = (SSLSocket) contexto.getSocketFactory().createSocket(host, puerto);
        cliente.setEnabledProtocols(new String[]{PROTOCOLO});

        SSLParameters parametros = cliente.getSSLParameters();
        parametros.setEndpointIdentificationAlgorithm("HTTPS");

        cliente.setSSLParameters(parametros);
        cliente.startHandshake();

        return cliente;
    }
}

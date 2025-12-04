package org.example;
import java.io.*;
import java.net.*;
import java.util.*;

/**
 * ChatServidor
 * -------------
 * Inicia un servidor TCP que acepta múltiples clientes.
 * Cada cliente se maneja con un hilo independiente (ClienteHandler).
 */
public class ChatServidor {

    private static final int PUERTO = 5000;

    // Lista de clientes conectados (protegida con synchronizedList)
    private static final List<ClienteHandler> clientes =
            Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        System.out.println("Servidor de chat iniciado...");

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {

            // Bucle principal: aceptar clientes indefinidamente
            while (true) {
                Socket socket = serverSocket.accept();

                // Crear handler para el cliente
                ClienteHandler handler = new ClienteHandler(socket, clientes);

                // Guardar en la lista
                clientes.add(handler);

                // Iniciar su hilo
                handler.start();
            }

        } catch (IOException e) {
            System.out.println("Servidor cerrado.");
        }
    }

    /**
     * eliminarCliente
     * ----------------
     * Elimina un cliente de la lista cuando se desconecta.
     */
    public static void eliminarCliente(ClienteHandler cliente) {
        clientes.remove(cliente);
    }
}

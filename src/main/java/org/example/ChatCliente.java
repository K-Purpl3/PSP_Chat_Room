package org.example;

import java.io.*;
import java.net.*;

/**
 * ChatCliente
 * Se conecta al servidor, envía mensajes
 * y ejecuta un hilo secundario para escuchar mensajes.
 */
public class ChatCliente {

    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 5000)) {

            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out    = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));

            // Hilo que escucha y muestra mensajes del servidor
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException ignored) {}
            }).start();

            // Bucle para enviar mensajes escritos en consola
            String linea;
            while ((linea = teclado.readLine()) != null) {
                out.println(linea);
            }

        } catch (IOException e) {
            System.out.println("Conexión cerrada o servidor no disponible.");
        }
    }
}

package org.example;
import java.io.*;
import java.net.*;

public class ChatClienteAuto implements Runnable {

    private String nombre;

    public ChatClienteAuto(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public void run() {
        try (Socket socket = new Socket("localhost", 5000)) {

            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out    = new PrintWriter(socket.getOutputStream(), true);

            // Enviar nombre automáticamente
            out.println(nombre);

            // Hilo para leer mensajes del servidor
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println("[" + nombre + "] -> " + msg);
                    }
                } catch (IOException ignored) {}
            }).start();

            // Enviar mensajes automáticos
            for (int i = 0; i < 3; i++) {
                out.println("Mensaje " + i + " de " + nombre);
                Thread.sleep(1000);
            }

            out.println("bye"); // cierra voluntariamente
        } catch (Exception e) {
            System.out.println(nombre + " desconectado.");
        }
    }

    public static void main(String[] args) {

        // Lanzar 3 clientes automáticos
        new Thread(new ChatClienteAuto("user_pepe")).start();
        new Thread(new ChatClienteAuto("mod_luis")).start();
        new Thread(new ChatClienteAuto("admin_mario")).start();
    }
}

package org.example;

import java.io.*;
import java.net.*;
import java.util.*;

/**
 * ClienteHandler
 * ---------------
 * Hilo que se encarga de gestionar un cliente:
 * recibe su nombre, determina su rol (user/mod/admin),
 * procesa sus mensajes y los distribuye correctamente.
 */
public class ClienteHandler extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private List<ClienteHandler> clientes;

    private String nombre; // Nombre completo introducido
    private String tipo;   // Rol: user / mod / admin

    public ClienteHandler(Socket socket, List<ClienteHandler> clientes) {
        this.socket = socket;
        this.clientes = clientes;
    }

    @Override
    public void run() {
        try {
            // Streams de entrada y salida
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Pedir nombre
            out.println("Introduce tu nombre:");
            nombre = in.readLine();

            // Determinar rol
            if (nombre.startsWith("admin_")) {
                tipo = "admin";
            } else if (nombre.startsWith("mod_")) {
                tipo = "mod";
            } else {
                tipo = "user";
            }

            out.println("Bienvenido " + nombre + " (Rol: " + tipo + ")");

            // Notificar al staff que el usuario entró
            enviarMensajeGlobal(nombre + " se ha conectado.", "mod");

            // Bucle para recibir mensajes del cliente
            String mensaje;
            while ((mensaje = in.readLine()) != null) {
                procesarMensaje(mensaje);
            }

        } catch (IOException e) {
            System.out.println(nombre + " desconectado.");
        } finally {
            // Limpieza cuando el cliente se va
            ChatServidor.eliminarCliente(this);

            enviarMensajeGlobal(nombre + " ha salido.", "mod");

            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    /**
     * procesarMensaje
     * ----------------
     * Decide a quién enviar el mensaje según el rol del usuario.
     */
    private void procesarMensaje(String msg) {

        if (tipo.equals("user")) {
            // Usuarios solo envían al chat de usuarios
            enviarMensajeGlobal(nombre + ": " + msg, "user");

        } else {
            // Staff (mods/admins) envían al chat del staff
            enviarMensajeGlobal(nombre + " [STAFF]: " + msg, "mod");
        }
    }

    /**
     * enviarMensajeGlobal
     * --------------------
     * Envía un mensaje a todos los clientes correctos según el tag:
     *   - "user": solo clientes user
     *   - "mod": todos (usuarios + staff)
     */
    /*private void enviarMensajeGlobal(String msg, String tag) {
        synchronized (clientes) { // evitar problemas de concurrencia
            for (ClienteHandler c : clientes) {

                if (tag.equals("user")) {
                    // Solo clientes user pueden ver este mensaje
                    if (!c.tipo.equals("user")) continue;
                }

                // Si tag es "mod", todos ven el mensaje
                c.out.println(msg);
            }
        }
    }*/
    /**
     * enviarMensajeGlobal
     * --------------------
     * Envía un mensaje según el tag:
     *  tag = "user" → SOLO clientes tipo user
     *  tag = "mod"  → SOLO mods y admins
     */
    private void enviarMensajeGlobal(String msg, String tag) {
        synchronized (clientes) {
            for (ClienteHandler c : clientes) {

                if (tag.equals("user")) {
                    // Solo los users ven el chat de users
                    if (c.tipo.equals("user")) {
                        c.out.println(msg);
                    }
                    continue;
                }

                if (tag.equals("mod")) {
                    // Solo el staff ve el chat del staff
                    if (c.tipo.equals("mod") || c.tipo.equals("admin")) {
                        c.out.println(msg);
                    }
                    continue;
                }
            }
        }
    }

}
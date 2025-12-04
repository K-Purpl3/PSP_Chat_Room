package org.example;

public class ChatClienteMulti {

    public static void main(String[] args) {

        int numClientes = 3; // Número de clientes simultáneos que quieres lanzar

        for (int i = 0; i < numClientes; i++) {
            int id = i;

            new Thread(() -> {
                try {
                    ChatCliente.main(null); // Llama a ChatCliente como si fuera una instancia normal
                } catch (Exception e) {
                    System.out.println("Error iniciando cliente " + id);
                }
            }).start();
        }
    }
}

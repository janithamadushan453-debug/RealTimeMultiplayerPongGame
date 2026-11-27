
package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class NetworkTestClient {

    public static void main(String[] args) {

        String serverAddress = "localhost";
        int port = 5000;

        if (args.length >= 1) {
            serverAddress = args[0];
        }

        try (
            Socket socket = new Socket(serverAddress, port);

            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true
            );

            Scanner scanner = new Scanner(System.in)
        ) {

            System.out.println("Connected to Pong Server!");

            Thread receiver = new Thread(() -> {
                try {
                    String message;

                    while ((message = input.readLine()) != null) {
                        System.out.println("SERVER: " + message);
                    }

                } catch (IOException e) {
                    System.out.println("Connection closed.");
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            System.out.println("Type messages. Type QUIT to exit.");

            while (scanner.hasNextLine()) {

                String message = scanner.nextLine();

                output.println(message);

                if ("QUIT".equalsIgnoreCase(message)) {
                    break;
                }
            }

        } catch (IOException e) {

            System.out.println("Could not connect to server.");
            System.out.println("Error: " + e.getMessage());
        }
    }
}

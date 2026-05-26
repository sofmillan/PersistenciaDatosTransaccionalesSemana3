import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Poli01 {
    public static void main(String[] args) {
        final String SERVERIP = "127.0.0.1";
        final int SERVERPORT = 8080;
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.println("....Starting client....");
            System.out.print("Enter username: ");
            String user = scanner.nextLine();

            Socket socket = new Socket(SERVERIP, SERVERPORT);
            DataInputStream input = new DataInputStream(socket.getInputStream());
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());


            output.writeUTF(user);


            String connectedLogs = input.readUTF();
            System.out.println("\n" + connectedLogs);

            System.out.print("Enter user to start conversation: ");
            String targetUser = scanner.nextLine();
            output.writeUTF(targetUser);

            System.out.println("\n--- Chat started with " + targetUser + " (Type chao to exit) ---");


            Thread thread = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = input.readUTF()) != null) {
                        System.out.println("\n" + msg);
                        System.out.print("[" + user + "]: ");
                    }
                } catch (IOException e) {
                    System.out.println("\n[System] Chat connection ended");
                }
            });
            thread.start();

            String message = "";
            while (!message.equalsIgnoreCase("chao")) {
                System.out.print("[" + user + "]: ");
                message = scanner.nextLine();
                output.writeUTF(message);
            }

            System.out.println("You have left the chat.");
            Thread.sleep(500);
            socket.close();

        } catch (IOException | InterruptedException e) {
            System.err.println("Error in client communication: " + e.getMessage());
        }
    }
}
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;

public class Server {
    private static final int PORT = 8080;
    public static final ConcurrentHashMap<String, ClientHandler> CONNECTED_CLIENTS = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("..........STARTING CHAT..........");
            System.out.println("Waiting for connections on port " + PORT + "...");

            while (true) {
                Socket socket = serverSocket.accept();

                ClientHandler handler = new ClientHandler(socket);
                Thread thread = new Thread(handler);
                thread.start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
    public static String getUsers() {
        if (CONNECTED_CLIENTS.isEmpty()) {
            return "There are no users connected";
        }
        return String.join(", ", CONNECTED_CLIENTS.keySet());
    }
}

class ClientHandler implements Runnable {
    private final Socket SOCKET;
    private String username;
    private String targetUser;
    private DataInputStream input;
    private DataOutputStream output;

    public ClientHandler(Socket socket) {
        this.SOCKET = socket;
        try {
            this.input = new DataInputStream(socket.getInputStream());
            this.output = new DataOutputStream(socket.getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(String mensaje) {
        try {
            output.writeUTF(mensaje);
        } catch (IOException e) {
            System.err.println("Error while sending message to  " + username);
        }
    }

    @Override
    public void run() {
        try {
            this.username = input.readUTF().trim();

            Server.CONNECTED_CLIENTS.put(username, this);
            System.out.println("\n-Server---> Registered user: " + username);
            System.out.println("-Server---> Users: " + Server.CONNECTED_CLIENTS.keySet());

            String lista = Server.getUsers();
            output.writeUTF("Connected users: [" + lista + "]");

            this.targetUser = input.readUTF().trim();
            System.out.println("-Server---> " + username + " started chatting with -> " + targetUser);

            String receivedMessage;
            while ((receivedMessage = input.readUTF()) != null) {

                if (receivedMessage.equalsIgnoreCase("chao")) {
                    break;
                }

                System.out.println("[" + username + " to " + targetUser + "]: " + receivedMessage);

                ClientHandler target = Server.CONNECTED_CLIENTS.get(targetUser);
                if (target != null) {
                    target.sendMessage("[" + username + "]: " + receivedMessage);
                } else {
                    output.writeUTF("-Server--->: User " + targetUser + " is not available anymore");
                }
            }

        } catch (IOException e) {
            System.out.println(e);
        } finally {
            if (username != null) {
                Server.CONNECTED_CLIENTS.remove(username);
                System.out.println("\n-Server---> " + username + " has left the chat");
                System.out.println("-Server---> Updated list: " + Server.CONNECTED_CLIENTS.keySet());

                ClientHandler target = Server.CONNECTED_CLIENTS.get(targetUser);
                if (target != null) {
                    target.sendMessage("-Server--->: " + username + " has left the chat (Chao sent).");
                }
            }
            try {
                SOCKET.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.List;
import java.util.ArrayList;

public class Peer implements Runnable {
    private ServerSocket server;
    private int port;
    private boolean running = true;
    private final List<ConnectionHandler> clients = new ArrayList<>();
    private final ExecutorService pool = Executors.newCachedThreadPool();

    public Peer(final int port) {
        try {
            this.server = new ServerSocket(port);
            this.port = port;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            this.shutdown();
        }
    }

    @Override
    public void run() {
        try {
            System.out.println("Peer auf Port " + this.port + " gestartet...");

            final InputHandler inputHandler = new InputHandler();
            final Thread thread = new Thread(inputHandler);
            thread.start();

            while (running) {
                final Socket client = server.accept();
                final ConnectionHandler connectionHandler = new ConnectionHandler(client, this);
                this.clients.add(connectionHandler);
                this.pool.execute(connectionHandler);
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            this.shutdown();
        }
    }

    private void shutdown() {
        try {
            this.pool.shutdown();

            for(final ConnectionHandler client : this.clients)
                client.shutdownConnection();

            if(!this.server.isClosed())
                this.server.close();

            this.clients.clear();
            this.running = false;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public void removeClient(Socket client) {
        this.clients.removeIf(connection -> connection.getClient() == client);
    }
}
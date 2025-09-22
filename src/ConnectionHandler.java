import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class ConnectionHandler implements Runnable {
    private Socket client;
    private DataInputStream in;
    private DataOutputStream out;
    private Peer peer;

    public ConnectionHandler(Socket client, Peer peer) {
        try {
            this.client = client;
            this.peer = peer;
            this.in = new DataInputStream(client.getInputStream());
            this.out = new DataOutputStream(client.getOutputStream());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            this.shutdownConnection();
        }
    }

    @Override
    public void run() {
        try {
            String message;
            final OutputHandler outputHandler = new OutputHandler(this.client, this.out);

            while((message = this.receiveMessageFromClient()) != null) {
                final String response = outputHandler.commands(message);

                if(response != null) {
                    if(response.equals("DISCONNECT")) {
                        peer.removeClient(this.client);
                    } else {
                        this.sendMessageToClient(response);
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            this.shutdownConnection();
        }
    }

    public void shutdownConnection() {
        try {
            if(!this.client.isClosed())
                this.client.close();

            this.in.close();
            this.out.close();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public Socket getClient() {
        return this.client;
    }

    private void sendMessageToClient(String message) throws Exception {
        this.out.writeByte(0);
        this.out.writeUTF(message);
        this.out.flush();
    }

    private String receiveMessageFromClient() throws Exception {
        byte messageType = this.in.readByte();

        if (messageType == 0)
            return this.in.readUTF();

        if (messageType == 1)
            return "No Message! File? (ConnectionHandler - Serverside)";

        return null;
    }
}
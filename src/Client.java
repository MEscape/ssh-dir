import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.net.Socket;

public class Client implements Runnable {
    private final String ip;
    private final int port;
    private Socket client;
    private DataInputStream in;
    private DataOutputStream out;
    private String label = "";
    private String downlaodPath = System.getProperty("user.home") + File.separator + "Downloads";

    public Client(String ip, int port) {
        this.ip = ip;
        this.port = port;
    }

    @Override
    public void run() {
        try {
            this.client = new Socket(this.ip, this.port);
            this.in = new DataInputStream(this.client.getInputStream());
            this.out = new DataOutputStream(this.client.getOutputStream());

            this.sendMessage("CONNECT");
            String message;

            while((message = this.receiveMessage()) != null) {
                if(message.startsWith("LABEL:")) {
                    this.setLabel(message.substring(6));
                } else {
                    System.out.println(message);
                }

                if(this.client != null)
                    System.out.print("\u001B[32m" + this.label + "\u001B[0m");
            }

            this.shutdown();
        } catch (Exception e) {
            if(!e.getMessage().equals("Socket closed"))
                System.err.println("Error: " + e.getMessage());
        }
    }

    public void setDownlaodPath(final String downlaodPath) {
        this.downlaodPath = downlaodPath;
    }

    public String getDownloadPath() {
        return this.downlaodPath;
    }

    public String getLabel() {
        return this.label;
    }

    private void setLabel(final String newLabel) {
        this.label = newLabel;
    }

    public void shutdown() throws Exception {
        this.sendMessage("DISCONNECT");

        if(!this.client.isClosed())
            this.client.close();

        this.in.close();
        this.out.close();
    }

    public Socket getClient() {
        return this.client;
    }

    public void sendMessage(final String message) throws Exception {
        this.out.writeByte(0);
        this.out.writeUTF(message);
        this.out.flush();
    }

    private String receiveMessage() throws Exception {
        byte messageType = this.in.readByte();

        if (messageType == 0)
            return this.in.readUTF();

        if (messageType == 1) {
            FileReceiveHandler fileReceiveHandler = new FileReceiveHandler(this);
            Thread fileReceiveThread = new Thread(fileReceiveHandler);
            fileReceiveThread.start();
            return "DOWNLOAD STARTED";
        }

        return null;
    }
}
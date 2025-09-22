import java.io.File;
import java.util.Scanner;

public class InputHandler implements Runnable {
    private Scanner input;
    private Client client;

    public InputHandler() {
        try {
            this.input = new Scanner(System.in);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            while(this.input.hasNextLine()) {
                final String message = this.input.nextLine();
                this.processMessage(message);
            }

            this.input.close();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            this.input.close();
        }
    }

    private void processMessage(final String message) throws Exception {
        if(message.startsWith("/connect")) {
            this.handleConnectCommand(message);
        } else if(message.startsWith("/message")) {
            this.handleMessageCommand(message);
        } else if(message.equals("/disconnect")) {
            this.handleDisconnectCommand();
        } else if(message.equals("/ls")) {
            this.handleListCommand();
        } else if(message.startsWith("/cd")) {
            this.handleCdCommand(message);
        } else if(message.startsWith("/download")) {
            this.handleDownloadCommand(message);
        } else if(message.equals("/help")) {
            this.printHelp();
        } else {
            this.handleInvalidCommand();
        }
    }

    private void handleConnectCommand(String message) {
        if(this.client == null || this.client.getClient() == null) {
            String[] parts = message.split(" ");

            if(parts.length > 1 && parts.length < 4) {
                final String targetIp = parts[1];
                final int targetPort = parts.length == 3 ? Integer.parseInt(parts[2]) : 3000;

                this.client = new Client(targetIp, targetPort);
                final Thread clientThread = new Thread(this.client);
                clientThread.start();
            } else {
                System.err.println("Falscher Syntax: /connect <ip> <port>");
            }
        } else {
            System.err.println("Bereits Verbunden mit " + this.client.getClient().getInetAddress() + ": /disconnect");
            System.out.print("\u001B[32m" + this.client.getLabel() + "\u001B[0m");
        }
    }

    private void handleMessageCommand(String message) throws Exception {
        if(this.client != null) {
            int pos = message.indexOf(" ");
            message = pos != -1 ? message.substring(pos + 1).trim() : "";

            if(!message.isEmpty()) {
                this.client.sendMessage("MESSAGE: " + message);
            } else {
                System.err.println("Falscher Syntax: /message <message>");
            }

            System.out.print("\u001B[32m" + this.client.getLabel() + "\u001B[0m");
        } else {
            System.err.println("Fehlende Verbindung, Zuerst /connect <ip> <port>");
        }
    }

    private void handleDisconnectCommand() throws Exception {
        if(this.client != null) {
            this.client.shutdown();
            this.client = null;
        } else {
            System.err.println("Fehlende Verbindung, Zuerst /connect <ip> <port>");
        }
    }

    private void handleListCommand() throws Exception {
        if(this.client != null) {
            this.client.sendMessage("LS");
        } else {
            System.err.println("Fehlende Verbindung, Zuerst /connect <ip> <port>");
        }
    }

    private void handleCdCommand(String message) throws Exception {
        if(this.client != null) {
            int pos = message.indexOf(" ");
            message = pos != -1 ? message.substring(pos + 1).trim() : "";
            message = this.convertPath(message);

            if(!message.isEmpty()) {
                this.client.sendMessage("CD:" + message);
            } else {
                System.err.println("Falscher Syntax: /cd <directory>");
                System.out.print("\u001B[32m" + this.client.getLabel() + "\u001B[0m");
            }
        } else {
            System.err.println("Fehlende Verbindung, Zuerst /connect <ip> <port>");
        }
    }

    private void handleDownloadCommand(final String message) throws Exception {
        if(this.client != null) {
            int fileIndex = message.indexOf("--f ");
            int dirIndex = message.indexOf("--d ");

            if ((dirIndex == -1 && fileIndex != -1) || (fileIndex < dirIndex && fileIndex != -1)) {
                String file = message.substring(fileIndex + 4, dirIndex != -1 ? dirIndex : message.length()).trim();
                String dir = dirIndex != -1 ? message.substring(dirIndex + 4).trim() : "";

                this.downloadOperation(file, dir);
            } else {
                System.err.println("Falscher Syntax: /download f:<file> d:<directory:download>");
                System.out.print("\u001B[32m" + this.client.getLabel() + "\u001B[0m");
            }
        } else {
            System.err.println("Fehlende Verbindung, Zuerst /connect <ip> <port>");
        }
    }

    private void downloadOperation(String file, String dir) throws Exception {
        file = this.convertPath(file);
        dir = this.convertPath(dir);

        String fileName = file.substring(file.lastIndexOf(File.separator) + 1);

        if(dir.isEmpty()) {
            this.client.setDownlaodPath(System.getProperty("user.home") + File.separator + "Downloads" + File.separator + fileName);
            this.client.sendMessage("DOWNLOAD:" + file);
        } else {
            File fileRef = new File(dir);

            if(fileRef.isDirectory()) {
                this.client.setDownlaodPath(dir + File.separator + fileName);
                this.client.sendMessage("DOWNLOAD:" + file);
            } else {
                System.out.println("Verzeichnis existiert nicht");
            }
        }
    }

    private void printHelp() {
        System.out.println(
                """
                    Liste aller Befehle:\s
                    /connect <ip> <port:3000> - Verbinden\s
                    /disconnect - Verbindung auflösen\s
                    /cd <directory> - Verzeichnis wechseln\s
                    /ls - Auflistung innerhalb vom Verzeichnis\s
                    /message <message> - Nachricht an Verbindung\s
                    /download --f <file> --d <directory:download> - Download von Verbindung\s
                """
        );

        if(this.client != null)
            System.out.print("\u001B[32m" + this.client.getLabel() + "\u001B[0m");
    }

    private void handleInvalidCommand() {
        System.err.println("Falscher Syntax: /help");

        if(this.client != null)
            System.out.print("\u001B[32m" + this.client.getLabel() + "\u001B[0m");
    }

    private String convertPath(String path) {
        path = path.replace("/", File.separator);
        path = path.replace("\\", File.separator);

        if(path.startsWith(File.separator))
            path = path.substring(1, path.length()+1);

        if(path.endsWith(File.separator))
            path = path.substring(0, path.length()-1);

        return path;
    }
}
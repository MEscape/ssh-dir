import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Collectors;
import java.net.Socket;

public class OutputHandler {
    private final Socket client;
    private final DataOutputStream out;
    private String currentDirectory = System.getProperty("user.home");

    public OutputHandler(Socket client, DataOutputStream out) {
        this.client = client;
        this.out = out;
    }

    public String commands(final String message) throws Exception {
        if(message.equals("CONNECT")) {
            return this.getLabel();
        } else if(message.equals("DISCONNECT")) {
            return "DISCONNECT";
        } else if(message.equals("LS")) {
            return this.listDirectory();
        } else if(message.startsWith("MESSAGE:")) {
            System.out.println("Nachricht von " + this.client.getInetAddress() + ": " + message.substring(8));
        } else if(message.startsWith("CD:")) {
            String newDir = message.substring(3);
            newDir = this.changeDirectory(newDir);

            return this.getLabel(newDir);
        } else if(message.startsWith("DOWNLOAD:")) {
            new Thread(() -> {
                try {
                    this.sendFile(message.substring(9));
                } catch (Exception e) {
                    try {
                        this.out.writeByte(0);
                        this.out.writeUTF("Error: " + e.getMessage());
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                }
            }).start();
        } else {
            System.out.println(message + " " + this.client.getInetAddress());
        }

        return null;
    }

    private String getLabel() {
        return "LABEL:" + this.currentDirectory + "> - " + this.client.getInetAddress() + " ";
    }

    private String getLabel(final String dir) {
        if(dir == null)
            return "LABEL:" + this.currentDirectory + "> - " + this.client.getInetAddress() + " ";

        return "LABEL:" + dir + "> - " + this.client.getInetAddress() + " ";
    }

    private String listDirectory() throws Exception {
        return Files.list(Paths.get(this.currentDirectory))
                .map(path -> path.getFileName().toString())
                .collect(Collectors.joining("\t"));
    }

    private String changeDirectory(final String newDir) {
        if (newDir.equals("..")) {
            final File file = new File(this.currentDirectory);
            this.currentDirectory = file.getParent();
            return this.currentDirectory;
        } else {
            final String newPath = this.currentDirectory + File.separator + newDir;
            File file = new File(newPath);

            if (file.isDirectory()) {
                this.currentDirectory = newPath;
                return this.currentDirectory;
            } else if(!file.exists()) {
                file = new File(newDir);

                if(file.isDirectory()) {
                    this.currentDirectory = newDir;
                    return this.currentDirectory;
                }
            }
        }

        return null;
    }

    private void sendFile(final String filepath) throws Exception {
        final String newPath = this.currentDirectory + File.separator + filepath;
        File file = new File(newPath);

        if(!file.exists())
            file = new File(filepath);

        if(file.exists()) {
            int bytes;
            FileInputStream fileInputStream = new FileInputStream(file);
            this.out.writeByte(1);

            byte[] buffer = new byte[8 * 1024];
            while ((bytes = fileInputStream.read(buffer)) != -1) {
                this.out.write(buffer, 0, bytes);
                this.out.flush();
            }

            fileInputStream.close();
        } else {
            throw new Exception(filepath + " existiert nicht.");
        }
    }
}
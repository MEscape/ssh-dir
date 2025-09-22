import java.io.FileOutputStream;
import java.io.InputStream;

public class FileReceiveHandler implements Runnable {
    private final Client client;

    public FileReceiveHandler(final Client client) {
        this.client = client;
    }

    @Override
    public void run() {
        try {
            int bytesRead;
            InputStream inputStream = this.client.getClient().getInputStream();
            FileOutputStream fileOutputStream = new FileOutputStream(this.client.getDownloadPath());

            byte[] buffer = new byte[8 * 1024];

            while ((bytesRead = inputStream.read(buffer)) != -1)
                fileOutputStream.write(buffer, 0, bytesRead);

            fileOutputStream.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

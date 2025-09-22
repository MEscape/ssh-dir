public class Main {
    public static void main(String[] args) {
        try {
            int port = args.length == 1 ? Integer.parseInt(args[0]) : 3000;

            Peer peer = new Peer(port);
            peer.run();
        } catch (Exception e) {
            System.err.println("Falscher Syntax: java main.java <port>");
        }
    }
}
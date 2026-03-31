// 90_DnsClient.java

import java.net.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class DnsClient {
    private final DatagramSocket socket;

    public DnsClient() throws SocketException {
        this.socket = new DatagramSocket();
    }

    public void sendQuery(String domain, String dnsServer) throws UnknownHostException, IOException {
        byte[] query = buildQuery(domain);
        InetAddress address = InetAddress.getByName(dnsServer);
        DatagramPacket packet = new DatagramPacket(query, query.length, address, 53);
        socket.send(packet);
    }

    public void receiveResponse() throws IOException {
        byte[] buffer = new byte[1024];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet);
        parseResponse(packet.getData());
    }

    private byte[] buildQuery(String domain) {
        byte[] query = new byte[domain.length() + 5];
        int index = 0;
        for (String part : domain.split("\\.")) {
            query[index++] = (byte) part.length();
            for (char c : part.toCharArray()) {
                query[index++] = (byte) c;
            }
        }
        query[index++] = 0;
        query[index++] = 0;
        query[index++] = 1;
        query[index++] = 0;
        query[index++] = 1;
        return query;
    }

    private void parseResponse(byte[] response) {
        ByteBuffer buffer = ByteBuffer.wrap(response);
        buffer.order(ByteOrder.BIG_ENDIAN);
        int id = buffer.getShort() & 0xFFFF;
        int flags = buffer.getShort() & 0xFFFF;
        int qdCount = buffer.getShort() & 0xFFFF;
        int anCount = buffer.getShort() & 0xFFFF;
        int nsCount = buffer.getShort() & 0xFFFF;
        int arCount = buffer.getShort() & 0xFFFF;

        System.out.println("ID: " + id);
        System.out.println("Flags: " + flags);
        System.out.println("QD Count: " + qdCount);
        System.out.println("AN Count: " + anCount);
        System.out.println("NS Count: " + nsCount);
        System.out.println("AR Count: " + arCount);

        for (int i = 0; i < anCount; i++) {
            int name = buffer.getShort() & 0xFFFF;
            int type = buffer.getShort() & 0xFFFF;
            int class_ = buffer.getShort() & 0xFFFF;
            int ttl = buffer.getInt();
            int rdLength = buffer.getShort() & 0xFFFF;

            System.out.println("Name: " + name);
            System.out.println("Type: " + type);
            System.out.println("Class: " + class_);
            System.out.println("TTL: " + ttl);
            System.out.println("RD Length: " + rdLength);

            for (int j = 0; j < rdLength; j++) {
                System.out.print(buffer.get() + " ");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) throws SocketException, UnknownHostException, IOException {
        DnsClient client = new DnsClient();
        client.sendQuery("example.com", "8.8.8.8");
        client.receiveResponse();
    }
}
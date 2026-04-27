package ru.proga.managers;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class NetworkManager implements Closeable {
    private static final int DEFAULT_POLL_DELAY_MS = 10;

    private final String host;
    private final int port;
    private final int pollDelayMs;
    private final PrintManager printer;

    private SocketChannel channel;

    public NetworkManager(String host, int port) {
        this(host, port, DEFAULT_POLL_DELAY_MS, new PrintManager());
    }

    public NetworkManager(String host, int port, int pollDelayMs) {
        this(host, port, pollDelayMs, new PrintManager());
    }

    public NetworkManager(String host, int port, int pollDelayMs, PrintManager printer) {
        this.host = host;
        this.port = port;
        this.pollDelayMs = pollDelayMs;
        this.printer = printer;
    }

    public void connect() throws IOException {
        channel = SocketChannel.open();
        channel.configureBlocking(false);
        channel.connect(new InetSocketAddress(host, port));

        while (!channel.finishConnect()) {
            sleepPollDelay();
        }
        printer.println("Соединение с сервером установлено: " + host + ":" + port);
    }

    public void sendRequest(Request request) throws IOException {
        ensureConnected();
        byte[] payload = serialize(request);

        ByteBuffer buffer = ByteBuffer.allocate(Integer.BYTES + payload.length);
        buffer.putInt(payload.length);
        buffer.put(payload);
        buffer.flip();

        while (buffer.hasRemaining()) {
            channel.write(buffer);
            if (buffer.hasRemaining()) {
                sleepPollDelay();
            }
        }
    }

    public Response receiveResponse() throws IOException, ClassNotFoundException {
        ensureConnected();

        ByteBuffer headerBuffer = ByteBuffer.allocate(Integer.BYTES);
        readFully(headerBuffer);
        headerBuffer.flip();

        int payloadLength = headerBuffer.getInt();
        if (payloadLength <= 0) {
            throw new IOException("Некорректный размер ответа: " + payloadLength);
        }

        ByteBuffer payloadBuffer = ByteBuffer.allocate(payloadLength);
        readFully(payloadBuffer);

        return deserialize(payloadBuffer.array(), Response.class);
    }

    public Response sendAndReceive(Request request) throws IOException, ClassNotFoundException {
        sendRequest(request);
        return receiveResponse();
    }

    private void readFully(ByteBuffer buffer) throws IOException {
        while (buffer.hasRemaining()) {
            int read = channel.read(buffer);
            if (read == -1) {
                throw new IOException("Сервер закрыл соединение.");
            }
            if (read == 0) {
                sleepPollDelay();
            }
        }
    }

    private static byte[] serialize(Object object) throws IOException {
        try (ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
             ObjectOutputStream objectOutput = new ObjectOutputStream(byteOutput)) {
            objectOutput.writeObject(object);
            objectOutput.flush();
            return byteOutput.toByteArray();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T deserialize(byte[] data, Class<T> targetType) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream byteInput = new ByteArrayInputStream(data);
             ObjectInputStream objectInput = new ObjectInputStream(byteInput)) {
            Object object = objectInput.readObject();
            if (!targetType.isInstance(object)) {
                throw new IOException("Получен объект неожиданного типа: " + object.getClass().getName());
            }
            return (T) object;
        }
    }

    private void ensureConnected() throws IOException {
        if (channel == null || !channel.isOpen()) {
            throw new IOException("Сетевой канал не подключен.");
        }
    }

    private void sleepPollDelay() throws IOException {
        try {
            Thread.sleep(pollDelayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Поток прерван во время ожидания данных канала.", e);
        }
    }

    @Override
    public void close() throws IOException {
        if (channel != null && channel.isOpen()) {
            channel.close();
            printer.println("Соединение с сервером закрыто.");
        }
    }
}

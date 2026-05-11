package ru.proga.managers;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class NetworkManager implements AutoCloseable {
    private static final int TEN_MS = 10;
    private static final int RECONNECT_ATTEMPTS = 3;
    private static final int RECONNECT_MS = 2000;
    private static final int COUNTDOWN_SECONDS = 3;
    private SocketChannel channel;
    private String host;
    private int port;
    private final PrintManager printer = new PrintManager();

    public void connect(String host, int port) throws IOException {
        this.host = host;
        this.port = port;
        reconnectWithRetry();
    }

    private void openChannel() throws IOException {
        if (channel != null && channel.isOpen()) {
            channel.close();
        }
        channel = SocketChannel.open();
        channel.configureBlocking(false);
        channel.connect(new InetSocketAddress(host, port));
        while (!channel.finishConnect()) {
            sleepPoll();
        }
    }

    private void reconnectWithRetry() throws IOException {
        IOException lastException = null;
        for (int attempt = 1; attempt <= RECONNECT_ATTEMPTS; attempt++) {
            try {
                openChannel();
                return;
            } catch (IOException e) {
                lastException = e;
                if (attempt < RECONNECT_ATTEMPTS) {
                    sleepReconnect();
                }
            }
        }
        printCountdownBeforeFailure();
        throw new IOException("Не удалось подключиться к серверу после " + RECONNECT_ATTEMPTS + " попыток.", lastException);
    }

    public Response sendAndReceive(Request request) throws IOException, ClassNotFoundException {
        try {
            ensureConnected();
            byte[] requestBytes = serialize(request);
            ByteBuffer requestBuffer = ByteBuffer.allocate(Integer.BYTES + requestBytes.length);
            requestBuffer.putInt(requestBytes.length);
            requestBuffer.put(requestBytes);
            requestBuffer.flip();

            while (requestBuffer.hasRemaining()) {
                channel.write(requestBuffer);
                if (requestBuffer.hasRemaining()) {
                    sleepPoll();
                }
            }

            ByteBuffer headerBuffer = ByteBuffer.allocate(Integer.BYTES);
            readFully(headerBuffer);
            headerBuffer.flip();
            int responseLength = headerBuffer.getInt();
            if (responseLength <= 0) {
                throw new IOException("Получен некорректный размер ответа: " + responseLength);
            }

            ByteBuffer responseBuffer = ByteBuffer.allocate(responseLength);
            readFully(responseBuffer);
            responseBuffer.flip();
            byte[] responseBytes = new byte[responseBuffer.remaining()];
            responseBuffer.get(responseBytes);
            return deserialize(responseBytes);
        } catch (IOException e) {
            if (channel != null) {
                try {
                    channel.close();
                } catch (IOException ignored) {
                }
                channel = null;
            }
            throw e;
        }
    }

    private void readFully(ByteBuffer target) throws IOException {
        while (target.hasRemaining()) {
            int bytesRead = channel.read(target);
            if (bytesRead == -1) {
                throw new IOException("Сервер разорвал соединение во время чтения ответа.");
            }
            if (bytesRead == 0) {
                sleepPoll();
            }
        }
    }

    private static byte[] serialize(Request request) throws IOException {
        try (ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
             ObjectOutputStream objectStream = new ObjectOutputStream(byteStream)) {
            objectStream.writeObject(request);
            objectStream.flush();
            return byteStream.toByteArray();
        }
    }

    private static Response deserialize(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream byteStream = new ByteArrayInputStream(bytes);
             ObjectInputStream objectStream = new ObjectInputStream(byteStream)) {
            Object response = objectStream.readObject();
            if (!(response instanceof Response casted)) {
                throw new IOException("Получен объект неверного типа: " + response.getClass().getName());
            }
            return casted;
        }
    }

    private void ensureConnected() throws IOException {
        if (channel != null && channel.isOpen() && channel.isConnected()) {
            return;
        }
        if (host == null || host.isBlank() || port <= 0) {
            throw new IOException("Параметры подключения к серверу не заданы.");
        }
        reconnectWithRetry();
    }

    private static void sleepReconnect() throws IOException {
        try {
            Thread.sleep(RECONNECT_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Прерывание во время ожидания повторного подключения.", e);
        }
    }

    private void printCountdownBeforeFailure() throws IOException {
        printer.println("Подключение не удалось. Завершение через:");
        for (int i = COUNTDOWN_SECONDS; i >= 1; i--) {
            printer.println(i);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Прерывание во время обратного отсчета перед ошибкой подключения.", e);
            }
        }
    }

    private static void sleepPoll() throws IOException {
        try {
            Thread.sleep(TEN_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Поток прерван во время ожидания сетевого ответа.", e);
        }
    }

    @Override
    public void close() throws IOException {
        if (channel != null && channel.isOpen()) {
            channel.close();
        }
    }
}

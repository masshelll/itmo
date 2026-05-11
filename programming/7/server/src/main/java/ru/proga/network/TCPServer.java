package ru.proga.network;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.logging.ServerLogger;
import ru.proga.managers.CommandManager;
import ru.proga.managers.PrintManager;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Future;

public class TCPServer {
    private static final int RESPONSE_POOL_SIZE = 4;
    private final int port;
    private final PrintManager printer;
    private final CommandManager commandManager;
    private final ForkJoinPool requestProcessingPool;
    private final ExecutorService responseSendingPool;

    public TCPServer(int port, CommandManager commandManager) {
        this(port, commandManager, new PrintManager());
    }

    public TCPServer(int port, CommandManager commandManager, PrintManager printer) {
        this.port = port;
        this.commandManager = commandManager;
        this.printer = printer;
        this.requestProcessingPool = new ForkJoinPool();
        this.responseSendingPool = Executors.newFixedThreadPool(RESPONSE_POOL_SIZE);
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            ServerLogger.logServerStarted(port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ServerLogger.logNewConnection(String.valueOf(clientSocket.getRemoteSocketAddress()));
                Thread readThread = new Thread(() -> handleClient(clientSocket));
                readThread.start();
            }
        } finally {
            requestProcessingPool.shutdown();
            responseSendingPool.shutdown();
        }
    }

    private void handleClient(Socket clientSocket) {
        try (Socket socket = clientSocket;
             DataInputStream input = new DataInputStream(socket.getInputStream());
             DataOutputStream output = new DataOutputStream(socket.getOutputStream())) {

            while (true) {
                Request request = readRequest(input);
                if (request == null) {
                    printer.println("Клиент завершил соединение.");
                    break;
                }
                ServerLogger.logRequestReceived(request.getCommandName());
                Response response = processRequestInForkJoinPool(request);
                sendResponseInFixedPool(output, response);
                ServerLogger.logResponseSent();
            }
        } catch (IOException e) {
            printer.println("Ошибка соединения с клиентом: " + e.getMessage());
            ServerLogger.logError("Ошибка соединения с клиентом.", e);
        }
    }

    private Response processRequestInForkJoinPool(Request request) throws IOException {
        try {
            return requestProcessingPool.submit(() -> commandManager.executeRequest(request)).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Поток обработки запроса был прерван.", e);
        } catch (ExecutionException e) {
            throw new IOException("Ошибка обработки запроса в ForkJoinPool.", e);
        }
    }

    private void sendResponseInFixedPool(DataOutputStream output, Response response) throws IOException {
        Future<?> sendFuture = responseSendingPool.submit(() -> {
            try {
                writeResponse(output, response);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        try {
            sendFuture.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Поток отправки ответа был прерван.", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException && runtimeException.getCause() instanceof IOException ioException) {
                throw ioException;
            }
            throw new IOException("Ошибка отправки ответа в пуле потоков.", e);
        }
    }

    private Request readRequest(DataInputStream input) throws IOException {
        try {
            int length = input.readInt();
            if (length <= 0) {
                throw new IOException("Получена некорректная длина запроса: " + length);
            }

            byte[] payload = input.readNBytes(length);
            if (payload.length < length) {
                throw new IOException("Сервер не получил полный запрос от клиента.");
            }

            try (ObjectInputStream objectInput = new ObjectInputStream(new ByteArrayInputStream(payload))) {
                Object object = objectInput.readObject();
                if (object instanceof Request request) {
                    return request;
                }
                throw new IOException("Получен объект неожиданного типа: " + object.getClass().getName());
            } catch (ClassNotFoundException e) {
                throw new IOException("Не удалось прочитать запрос", e);
            }
        } catch (java.io.EOFException e) {
            return null;
        }
    }

    private void writeResponse(DataOutputStream output, Response response) throws IOException {
        byte[] payload;
        try (ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
             ObjectOutputStream objectOutput = new ObjectOutputStream(byteStream)) {
            objectOutput.writeObject(response);
            objectOutput.flush();
            payload = byteStream.toByteArray();
        }
        output.writeInt(payload.length);
        output.write(payload);
        output.flush();
    }
}

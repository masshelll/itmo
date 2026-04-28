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

public class TCPServer {
    private final int port;
    private final PrintManager printer;
    private final CommandManager commandManager;

    public TCPServer(int port, CommandManager commandManager) {
        this(port, commandManager, new PrintManager());
    }

    public TCPServer(int port, CommandManager commandManager, PrintManager printer) {
        this.port = port;
        this.commandManager = commandManager;
        this.printer = printer;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            ServerLogger.logServerStarted(port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ServerLogger.logNewConnection(String.valueOf(clientSocket.getRemoteSocketAddress()));
                handleClient(clientSocket);
            }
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
                Response response = commandManager.executeRequest(request);
                writeResponse(output, response);
                ServerLogger.logResponseSent();
            }
        } catch (IOException e) {
            printer.println("Ошибка соединения с клиентом: " + e.getMessage());
            ServerLogger.logError("Ошибка соединения с клиентом.", e);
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
                throw new IOException("Не удалось восстановить класс Request.", e);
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

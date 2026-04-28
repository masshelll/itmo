package ru.proga.network;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;
import ru.proga.logging.ServerLogger;
import ru.proga.managers.CommandManager;
import ru.proga.managers.PrintManager;

import java.io.EOFException;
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
             ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream input = new ObjectInputStream(socket.getInputStream())) {

            while (true) {
                Request request = readRequest(input);
                if (request == null) {
                    printer.println("Клиент завершил соединение.");
                    break;
                }

                ServerLogger.logRequestReceived(request.getCommandName());
                Response response = commandManager.executeRequest(request);
                output.writeObject(response);
                output.flush();
                ServerLogger.logResponseSent();
            }
        } catch (IOException | ClassNotFoundException e) {
            printer.println("Ошибка соединения с клиентом: " + e.getMessage());
            ServerLogger.logError("Ошибка соединения с клиентом.", e);
        }
    }

    private Request readRequest(ObjectInputStream input) throws IOException, ClassNotFoundException {
        try {
            Object payload = input.readObject();
            if (payload instanceof Request) {
                return (Request) payload;
            }
            return null;
        } catch (EOFException e) {
            return null;
        }
    }
}

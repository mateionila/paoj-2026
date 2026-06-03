package com.pao.laboratory13.exercise2;

import com.pao.laboratory13.exercise1.ProtocolEngine;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class Main {
    private static final int PORT = 9000;

    public static void main(String[] args) throws Exception {
        CountDownLatch clientsDone = new CountDownLatch(2);
        Thread server = new Thread(() -> runServer(clientsDone), "lab13-server");
        server.start();

        Thread.sleep(200);
        Thread c1 = new Thread(() -> runClient("CLIENT-1",
                List.of("AUTH alice", "OPEN", "SEND salut", "HISTORY", "CLOSE")), "client-1");
        Thread c2 = new Thread(() -> runClient("CLIENT-2",
                List.of("AUTH bob", "OPEN", "BROADCAST ping", "CLOSE")), "client-2");

        c1.start();
        c2.start();
        c1.join();
        c2.join();
        server.join();
        System.out.println("[SERVER] All clients done. Shutting down.");
    }

    private static void runServer(CountDownLatch clientsDone) {
        System.out.println("[SERVER] Listening on port " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            for (int i = 0; i < 2; i++) {
                Socket socket = serverSocket.accept();
                new Thread(() -> handleClient(socket, clientsDone)).start();
            }
            clientsDone.await();
        } catch (Exception e) {
            System.out.println("[SERVER] " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket, CountDownLatch clientsDone) {
        ProtocolEngine engine = new ProtocolEngine();
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            String line;
            while ((line = in.readLine()) != null) {
                out.println(engine.execute(line));
            }
        } catch (IOException e) {
            System.out.println("[SERVER] client error: " + e.getMessage());
        } finally {
            clientsDone.countDown();
        }
    }

    private static void runClient(String name, List<String> commands) {
        try (Socket socket = new Socket("localhost", PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            System.out.println("[" + name + "] Connected");
            for (String command : commands) {
                out.println(command);
                String response = in.readLine();
                System.out.println("[" + name + "] >> " + command + " => " + response);
            }
            System.out.println("[" + name + "] Disconnected");
        } catch (IOException e) {
            System.out.println("[" + name + "] " + e.getMessage());
        }
    }
}

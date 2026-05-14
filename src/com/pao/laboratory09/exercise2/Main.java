package com.pao.laboratory09.exercise2;

import com.pao.laboratory09.exercise1.TipTranzactie;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

public class Main {
    private static final String OUTPUT_FILE = "output/lab09_ex2.bin";
    private static final int RECORD_SIZE = 32;

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        File file = new File(OUTPUT_FILE);
        file.getParentFile().mkdirs();
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file))) {
            for (int i = 0; i < n; i++) {
                int id = scanner.nextInt();
                double suma = scanner.nextDouble();
                String data = scanner.next();
                TipTranzactie tip = TipTranzactie.valueOf(scanner.next());
                scrieInregistrare(out, id, suma, data, tip);
            }
        }

        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            while (scanner.hasNext()) {
                String comanda = scanner.next();
                if (comanda.equals("READ")) {
                    int index = scanner.nextInt();
                    System.out.println(citesteInregistrare(raf, index));
                } else if (comanda.equals("UPDATE")) {
                    int index = scanner.nextInt();
                    String status = scanner.next();
                    raf.seek((long) index * RECORD_SIZE + 23);
                    raf.write(statusToByte(status));
                    System.out.println("Updated [" + index + "]: " + status);
                } else if (comanda.equals("PRINT_ALL")) {
                    for (int i = 0; i < n; i++) {
                        System.out.println(citesteInregistrare(raf, i));
                    }
                }
            }
        }
    }

    private static void scrieInregistrare(DataOutputStream out, int id, double suma, String data, TipTranzactie tip) throws IOException {
        out.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(id).array());
        out.write(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(suma).array());

        byte[] dataBytes = new byte[10];
        Arrays.fill(dataBytes, (byte) ' ');
        byte[] inputData = data.getBytes();
        for (int i = 0; i < inputData.length && i < dataBytes.length; i++) {
            dataBytes[i] = inputData[i];
        }
        out.write(dataBytes);

        out.write(tip == TipTranzactie.CREDIT ? 0 : 1);
        out.write(0);
        out.write(new byte[8]);
    }

    private static String citesteInregistrare(RandomAccessFile raf, int index) throws IOException {
        byte[] bytes = new byte[RECORD_SIZE];
        raf.seek((long) index * RECORD_SIZE);
        raf.readFully(bytes);

        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int id = buffer.getInt();
        double suma = buffer.getDouble();

        byte[] dataBytes = new byte[10];
        buffer.get(dataBytes);
        String data = new String(dataBytes).trim();

        TipTranzactie tip = buffer.get() == 0 ? TipTranzactie.CREDIT : TipTranzactie.DEBIT;
        String status = byteToStatus(buffer.get());

        return String.format(Locale.US, "[%d] id=%d data=%s tip=%s suma=%.2f RON status=%s",
                index, id, data, tip, suma, status);
    }

    private static int statusToByte(String status) {
        if (status.equals("PROCESSED")) {
            return 1;
        }
        if (status.equals("REJECTED")) {
            return 2;
        }
        return 0;
    }

    private static String byteToStatus(byte status) {
        if (status == 1) {
            return "PROCESSED";
        }
        if (status == 2) {
            return "REJECTED";
        }
        return "PENDING";
    }
}

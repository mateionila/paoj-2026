package com.pao.laboratory13.exercise1;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ProtocolEngine engine = new ProtocolEngine();

        int q = 0;
        if (scanner.hasNextLine()) {
            String firstLine = scanner.nextLine().trim();
            if (!firstLine.isEmpty()) {
                q = Integer.parseInt(firstLine);
            }
        }

        int processed = 0;
        while (scanner.hasNextLine() && processed < q) {
            String answer = engine.execute(scanner.nextLine());
            if (!answer.isEmpty()) {
                System.out.println(answer);
            }
            processed++;
        }
    }
}

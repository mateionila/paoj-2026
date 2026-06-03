package com.pao.laboratory14.exercise2;

import com.pao.laboratory14.exercise1.TipBilet;
import com.pao.laboratory14.exercise2.model.Eveniment;
import com.pao.laboratory14.exercise2.repository.EvenimentRepository;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        EvenimentRepository repository = new EvenimentRepository();
        repository.initSchema();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            switch (parts[0]) {
                case "ADD": {
                    Eveniment eveniment = new Eveniment(
                            parts[1],
                            parts[2],
                            Integer.parseInt(parts[3]),
                            TipBilet.valueOf(parts[4])
                    );
                    repository.save(eveniment);
                    System.out.println("Adaugat: [" + eveniment.getId() + "] " + eveniment.getNume());
                    break;
                }
                case "LIST":
                    repository.findAll().forEach(System.out::println);
                    break;
                case "DELETE": {
                    int id = Integer.parseInt(parts[1]);
                    int rows = repository.deleteImpl(id);
                    System.out.println(rows > 0 ? "Sters: " + id : "Nu exista: " + id);
                    break;
                }
                case "COUNT":
                    System.out.println("Total: " + repository.count());
                    break;
                default:
                    break;
            }
        }
    }
}

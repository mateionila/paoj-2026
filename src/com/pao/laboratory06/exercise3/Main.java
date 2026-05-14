package com.pao.laboratory06.exercise3;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        Inginer[] ingineri = {
                new Inginer("Popescu", "Ana", "0711111111", 9000, 12000),
                new Inginer("Ionescu", "Vlad", "0722222222", 7500, 8000),
                new Inginer("Georgescu", "Mihai", null, 10000, 15000)
        };

        System.out.println("Sortare naturală:");
        Arrays.sort(ingineri);
        for (Inginer inginer : ingineri) {
            System.out.println(inginer);
        }

        System.out.println();
        System.out.println("Sortare după salariu:");
        Arrays.sort(ingineri, new ComparatorInginerSalariu());
        for (Inginer inginer : ingineri) {
            System.out.println(inginer);
        }

        System.out.println();
        System.out.println("Plată prin interfață:");
        PlataOnline plata = ingineri[0];
        plata.autentificare("ana", "parola");
        System.out.println("Sold: " + plata.consultareSold());
        System.out.println("Plată 500: " + plata.efectuarePlata(500));

        System.out.println();
        System.out.println("SMS firmă:");
        PersoanaJuridica firma = new PersoanaJuridica("TechSRL", "SRL", "0733333333", 50000);
        PlataOnlineSMS plataSMS = firma;
        plataSMS.autentificare("firma", "1234");
        System.out.println("SMS trimis: " + plataSMS.trimiteSMS("Plata confirmată"));
        System.out.println("SMS invalid: " + plataSMS.trimiteSMS(""));
        System.out.println("Mesaje: " + firma.getSmsTrimise());

        PersoanaJuridica faraTelefon = new PersoanaJuridica("NoPhone", "SRL", "", 10000);
        System.out.println("SMS fără telefon: " + faraTelefon.trimiteSMS("Test"));

        System.out.println();
        System.out.println("Constantă: TVA = " + ConstanteFinanciare.TVA.getValoare());

        System.out.println();
        System.out.println("Erori:");
        try {
            plata.autentificare(null, "x");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        try {
            throw new UnsupportedOperationException("Clientul nu are suport SMS");
        } catch (UnsupportedOperationException e) {
            System.out.println(e.getMessage());
        }
    }
}

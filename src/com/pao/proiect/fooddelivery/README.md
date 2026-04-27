# Food Delivery

Proiectul modeleaza o platforma simpla de food delivery pentru restaurante locale. Aplicatia ruleaza in consola si gestioneaza restaurante, meniuri, clienti, livratori si comenzi.

## Actiuni disponibile

1. Adauga un restaurant nou
2. Adauga produse in meniul unui restaurant
3. Listeaza toate restaurantele
4. Cauta restaurante dupa tipul de bucatarie
5. Afiseaza meniul unui restaurant
6. Inregistreaza un client
7. Inregistreaza un livrator
8. Plaseaza o comanda
9. Calculeaza totalul unei comenzi
10. Atribuie un livrator unei comenzi
11. Schimba statusul unei comenzi
12. Afiseaza istoricul comenzilor unui client

## Tipuri de obiecte

1. Persoana
2. Client
3. Angajat
4. Livrator
5. Restaurant
6. Meniu
7. Produs
8. ProdusMancare
9. ProdusBautura
10. Comanda
11. ItemComanda
12. Adresa

## Organizare

Codul este impartit in pachete pentru model, servicii si exceptii:

```text
com.pao.proiect.fooddelivery
├── Main.java
├── model
├── service
└── exception
```

Serviciile sunt implementate ca Singleton si expun operatii de adaugare, stergere, cautare si listare. Aplicatia foloseste colectii de tip `Map`, `List`, `Set` sortat si `Queue`.

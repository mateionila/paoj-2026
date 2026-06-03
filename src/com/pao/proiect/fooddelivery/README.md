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
├── repository
├── util
├── audit
├── resources
└── exception
```

Serviciile sunt implementate ca Singleton si expun operatii de adaugare, stergere, cautare si listare. Aplicatia foloseste colectii de tip `Map`, `List`, `Set` sortat si `Queue`.

## Etapa II

Etapa II adauga persistenta JDBC peste modelul din Etapa I.

### Fisiere adaugate

- `schema.sql` in folderul proiectului
- `resources/db.properties`
- `util/DatabaseConnection.java`
- `util/SchemaInitializer.java`
- `repository/Repository.java`
- repository-uri pentru `Restaurant`, `Client`, `Livrator`, `Comanda`
- `ProdusRepository` pentru produsele din meniu
- `service/FoodDeliveryJdbcService.java`
- `audit/AuditService.java`

### Tabele

- `restaurant`
- `client`
- `livrator`
- `produs`
- `comanda`
- `item_comanda`

Schema are chei primare pentru toate tabelele si relatii FK intre:

- `produs` si `restaurant`
- `comanda` si `client`
- `comanda` si `restaurant`
- `comanda` si `livrator`
- `item_comanda` si `comanda`
- `item_comanda` si `produs`

### Operatii JDBC demonstrate

1. Initializeaza schema
2. Salveaza restaurant
3. Salveaza client
4. Salveaza livrator
5. Salveaza produse
6. Listeaza restaurante
7. Listeaza clienti
8. Listeaza livratori
9. Plaseaza comanda intr-o tranzactie JDBC
10. Genereaza rapoarte cu JOIN

Tranzactia JDBC este in `FoodDeliveryJdbcService.plaseazaComanda(...)` si insereaza comanda, insereaza item-urile si actualizeaza livratorul.

Rapoarte JOIN:

- comenzi cu client si restaurant
- numar produse pe restaurant
- total comenzi pe client

### Configurare baza de date

Fisierul `resources/db.properties` foloseste MySQL:

```properties
db.url=jdbc:mysql://localhost:3306/paoj_fooddelivery?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=
```

Pentru rulare reala trebuie adaugat driverul MySQL JDBC in classpath-ul proiectului din IntelliJ.

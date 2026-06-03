DROP TABLE IF EXISTS item_comanda;
DROP TABLE IF EXISTS comanda;
DROP TABLE IF EXISTS produs;
DROP TABLE IF EXISTS livrator;
DROP TABLE IF EXISTS client;
DROP TABLE IF EXISTS restaurant;

CREATE TABLE restaurant (
    id INT PRIMARY KEY,
    nume VARCHAR(100) NOT NULL,
    tip_bucatarie VARCHAR(40) NOT NULL,
    oras VARCHAR(80) NOT NULL,
    strada VARCHAR(120) NOT NULL,
    numar VARCHAR(20) NOT NULL,
    rating DOUBLE NOT NULL
);

CREATE TABLE client (
    id INT PRIMARY KEY,
    nume VARCHAR(100) NOT NULL,
    telefon VARCHAR(30) NOT NULL,
    oras VARCHAR(80) NOT NULL,
    strada VARCHAR(120) NOT NULL,
    numar VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL
);

CREATE TABLE livrator (
    id INT PRIMARY KEY,
    nume VARCHAR(100) NOT NULL,
    telefon VARCHAR(30) NOT NULL,
    oras VARCHAR(80) NOT NULL,
    strada VARCHAR(120) NOT NULL,
    numar VARCHAR(20) NOT NULL,
    salariu DOUBLE NOT NULL,
    rating DOUBLE NOT NULL,
    disponibil BOOLEAN NOT NULL
);

CREATE TABLE produs (
    id INT PRIMARY KEY,
    restaurant_id INT NOT NULL,
    nume VARCHAR(100) NOT NULL,
    pret DOUBLE NOT NULL,
    tip_produs VARCHAR(20) NOT NULL,
    disponibil BOOLEAN NOT NULL,
    gramaj INT,
    vegetarian BOOLEAN,
    volum_ml INT,
    alcoolica BOOLEAN,
    FOREIGN KEY (restaurant_id) REFERENCES restaurant(id)
);

CREATE TABLE comanda (
    id INT PRIMARY KEY,
    client_id INT NOT NULL,
    restaurant_id INT NOT NULL,
    livrator_id INT,
    status VARCHAR(40) NOT NULL,
    metoda_plata VARCHAR(20) NOT NULL,
    data_plasare VARCHAR(40) NOT NULL,
    FOREIGN KEY (client_id) REFERENCES client(id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurant(id),
    FOREIGN KEY (livrator_id) REFERENCES livrator(id)
);

CREATE TABLE item_comanda (
    id INT AUTO_INCREMENT PRIMARY KEY,
    comanda_id INT NOT NULL,
    produs_id INT NOT NULL,
    cantitate INT NOT NULL,
    pret_unitar DOUBLE NOT NULL,
    FOREIGN KEY (comanda_id) REFERENCES comanda(id),
    FOREIGN KEY (produs_id) REFERENCES produs(id)
);

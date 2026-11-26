# ---------------------------------------------------------------------- #
# DELI-cious database (MySQL)                                            #
# Run this whole file in MySQL Workbench. It deletes and recreates the   #
# delicious database, so only run it again if you want a fresh start.   #
# ---------------------------------------------------------------------- #
DROP DATABASE IF EXISTS delicious;
CREATE DATABASE delicious;
USE delicious;

# ---------------------------------------------------------------------- #
# Menu                                                                   #
# ---------------------------------------------------------------------- #

CREATE TABLE sandwich_sizes (
    inches             INT           NOT NULL,
    base_price         DECIMAL(10,2) NOT NULL,
    meat_price         DECIMAL(10,2) NOT NULL,
    extra_meat_price   DECIMAL(10,2) NOT NULL,
    cheese_price       DECIMAL(10,2) NOT NULL,
    extra_cheese_price DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (inches)
);

CREATE TABLE breads (
    bread_id INT         NOT NULL AUTO_INCREMENT,
    name     VARCHAR(50) NOT NULL UNIQUE,
    active   BOOLEAN     NOT NULL DEFAULT TRUE,
    PRIMARY KEY (bread_id)
);

CREATE TABLE toppings (
    topping_id INT                              NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50)                      NOT NULL UNIQUE,
    category   ENUM ('REGULAR', 'MEAT', 'CHEESE') NOT NULL,
    active     BOOLEAN                          NOT NULL DEFAULT TRUE,
    PRIMARY KEY (topping_id)
);

CREATE TABLE drink_sizes (
    name  VARCHAR(20)   NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (name)
);

CREATE TABLE drink_flavors (
    drink_flavor_id INT         NOT NULL AUTO_INCREMENT,
    name            VARCHAR(50) NOT NULL UNIQUE,
    active          BOOLEAN     NOT NULL DEFAULT TRUE,
    PRIMARY KEY (drink_flavor_id)
);

CREATE TABLE chip_flavors (
    chip_flavor_id INT           NOT NULL AUTO_INCREMENT,
    name           VARCHAR(50)   NOT NULL UNIQUE,
    price          DECIMAL(10,2) NOT NULL,
    active         BOOLEAN       NOT NULL DEFAULT TRUE,
    PRIMARY KEY (chip_flavor_id)
);

# ---------------------------------------------------------------------- #
# Orders (each line stores the price charged at the time of the order)   #
# ---------------------------------------------------------------------- #

CREATE TABLE orders (
    order_id      INT           NOT NULL AUTO_INCREMENT,
    customer_name VARCHAR(100)  NOT NULL,
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total         DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_id)
);

CREATE TABLE order_sandwiches (
    order_sandwich_id INT           NOT NULL AUTO_INCREMENT,
    order_id          INT           NOT NULL,
    size_inches       INT           NOT NULL,
    bread             VARCHAR(50)   NOT NULL,
    toasted           BOOLEAN       NOT NULL,
    price             DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_sandwich_id),
    FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE CASCADE
);

CREATE TABLE order_sandwich_toppings (
    order_topping_id  INT           NOT NULL AUTO_INCREMENT,
    order_sandwich_id INT           NOT NULL,
    topping           VARCHAR(50)   NOT NULL,
    category          VARCHAR(10)   NOT NULL,
    quantity          INT           NOT NULL,
    price             DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_topping_id),
    FOREIGN KEY (order_sandwich_id) REFERENCES order_sandwiches (order_sandwich_id) ON DELETE CASCADE
);

CREATE TABLE order_drinks (
    order_drink_id INT           NOT NULL AUTO_INCREMENT,
    order_id       INT           NOT NULL,
    size           VARCHAR(20)   NOT NULL,
    flavor         VARCHAR(50)   NOT NULL,
    price          DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_drink_id),
    FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE CASCADE
);

CREATE TABLE order_chips (
    order_chips_id INT           NOT NULL AUTO_INCREMENT,
    order_id       INT           NOT NULL,
    flavor         VARCHAR(50)   NOT NULL,
    price          DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_chips_id),
    FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE CASCADE
);

# ---------------------------------------------------------------------- #
# Menu data (same as Menu.standard() in the Java code)                   #
# ---------------------------------------------------------------------- #

INSERT INTO sandwich_sizes (inches, base_price, meat_price, extra_meat_price, cheese_price, extra_cheese_price)
VALUES (4, 5.50, 1.00, 0.50, 0.75, 0.30),
       (8, 7.00, 2.00, 1.00, 1.50, 0.60),
       (12, 8.50, 3.00, 1.50, 2.25, 0.90);

INSERT INTO breads (name)
VALUES ('white'), ('wheat'), ('rye'), ('wrap');

INSERT INTO toppings (name, category)
VALUES ('lettuce', 'REGULAR'), ('tomato', 'REGULAR'), ('onion', 'REGULAR'), ('pickles', 'REGULAR'),
       ('peppers', 'REGULAR'), ('cucumber', 'REGULAR'), ('spinach', 'REGULAR'),
       ('steak', 'MEAT'), ('ham', 'MEAT'), ('salami', 'MEAT'), ('roast beef', 'MEAT'),
       ('chicken', 'MEAT'), ('bacon', 'MEAT'), ('turkey', 'MEAT'),
       ('american', 'CHEESE'), ('provolone', 'CHEESE'), ('cheddar', 'CHEESE'), ('swiss', 'CHEESE');

INSERT INTO drink_sizes (name, price)
VALUES ('small', 2.00), ('medium', 2.50), ('large', 3.00);

INSERT INTO drink_flavors (name)
VALUES ('Coke'), ('Sprite'), ('Water'), ('Lemonade'), ('Iced Tea');

INSERT INTO chip_flavors (name, price)
VALUES ('BBQ', 1.50), ('Sour Cream', 1.50), ('Jalapeño', 1.50), ('Regular', 1.50), ('Cheddar', 1.50);

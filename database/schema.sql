-- Database for Rehri
-- make sure to run the whole file only once cuz running it again deletes everything and starts fresh

DROP DATABASE IF EXISTS rehri;
CREATE DATABASE rehri;
USE rehri;

-- the places where vendors are seen
CREATE TABLE zone (
    zone_id INT PRIMARY KEY,
    name    VARCHAR(60) NOT NULL UNIQUE
);

-- the rehri walay
CREATE TABLE vendor (
    vendor_id INT PRIMARY KEY,
    name      VARCHAR(60) NOT NULL,
    category  VARCHAR(20) NOT NULL,
    listed    BOOLEAN NOT NULL DEFAULT TRUE,   -- TRUE means that they agreed to be shown
    CHECK (category IN ('FOOD', 'CLOTHES_SHOES', 'PRODUCE', 'OTHER'))
);

-- the customers who report
CREATE TABLE reporter (
    reporter_id INT PRIMARY KEY,
    label       VARCHAR(40) NOT NULL
);

-- sighting of a vendor
CREATE TABLE sighting (
    sighting_id INT AUTO_INCREMENT PRIMARY KEY,
    vendor_id   INT NOT NULL,
    zone_id     INT NOT NULL,
    reporter_id INT NOT NULL,
    seen_at     DATETIME NOT NULL,
    FOREIGN KEY (vendor_id)   REFERENCES vendor (vendor_id),
    FOREIGN KEY (zone_id)     REFERENCES zone (zone_id),
    FOREIGN KEY (reporter_id) REFERENCES reporter (reporter_id)
);

-- base rows
INSERT INTO zone (zone_id, name) VALUES
    (1, 'Chinnar Road'),
    (2, 'Jadoon Plaza Phase 2'),
    (3, 'Dhamtour Mour'),
    (4, 'University Road'),
    (5, 'Main Bazaar');

INSERT INTO vendor (vendor_id, name, category) VALUES
    (1, 'Kulfi Wala', 'FOOD'),
    (2, 'Chaat Wala', 'FOOD'),
    (3, 'Sabzi Wala', 'PRODUCE'),
    (4, 'Shoes Wala', 'CLOTHES_SHOES'),
    (5, 'Challi/Sitte Wala', 'FOOD'),
    (6, 'Thrift Jackets', 'CLOTHES_SHOES');

INSERT INTO reporter (reporter_id, label) VALUES
    (1, 'Reporter 1'), (2, 'Reporter 2'), (3, 'Reporter 3'), (4, 'Reporter 4'),
    (5, 'Reporter 5'), (6, 'Reporter 6'), (7, 'Reporter 7'), (8, 'Reporter 8');
    
    
SELECT * FROM sighting LIMIT 10;
SELECT * FROM sighting ORDER BY sighting_id DESC LIMIT 3;

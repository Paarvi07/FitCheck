CREATE DATABASE IF NOT EXISTS fitcheck_db;
USE fitcheck_db;

CREATE TABLE IF NOT EXISTS outfits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vibe VARCHAR(50) NOT NULL,
    title VARCHAR(100) NOT NULL,
    pieces VARCHAR(255) NOT NULL,
    colors VARCHAR(100) NOT NULL
);

INSERT INTO outfits (vibe, title, pieces, colors) VALUES
('clean-minimal', 'Soft Monochrome', 'Ribbed Knit Top + Tailored Linen Trousers + Loafers + Gold Hoops', 'Ivory, Beige, Gold'),
('clean-minimal', 'Crisp Layered Classic', 'Oversized White Poplin Shirt + Straight-Leg Jeans + Minimal Sneakers', 'Crisp White, Light Wash, Tan'),
('retro-y2k', '2000s Indie Street', 'Graphic Baby Tee + Baggy Low-Rise Denim + Chunky Sneakers + Patchwork Tote', 'Washed Blue, Cherry Red, Silver'),
('retro-y2k', 'Track & Cargo Mix', 'Cropped Zip-Up Hoodie + Parachute Cargo Pants + Retro Trainers', 'Charcoal, Forest Green, White'),
('campus-chic', 'Lecture-Ready Layers', 'Oversized Sweatshirt + Relaxed Cotton Trousers + Canvas Tote + Claw Clip', 'Emerald Green, Cream, White'),
('campus-chic', 'Breezy Everyday Kurti Fit', 'Short Cotton Kurti + Wide-Leg Jeans + Kolhapuri Flats + Oxidized Jhumkas', 'Sage, Indigo, Silver'),
('evening-date', 'Effortless Satin & Denim', 'Draped Satin Cami + High-Waisted Dark Jeans + Strappy Heels + Mini Bag', 'Espresso, Midnight Blue, Gold'),
('evening-date', 'Little Black Silhouette', 'Off-Shoulder Midi Dress + Pointed Mules + Sleek Clutch', 'Black, Champagne, Pearl');

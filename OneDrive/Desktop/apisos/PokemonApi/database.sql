CREATE DATABASE IF NOT EXISTS pokemon_api CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pokemon_api;

CREATE TABLE IF NOT EXISTS pokemon_records (
  id INT AUTO_INCREMENT PRIMARY KEY,
  codigo_registro VARCHAR(50) NOT NULL UNIQUE,
  pokemon_id INT NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  nombre_japones VARCHAR(100),
  tipo1 VARCHAR(50),
  tipo2 VARCHAR(50),
  altura DECIMAL(10,2),
  peso DECIMAL(10,2),
  habilidad1 VARCHAR(100),
  habilidad2 VARCHAR(100),
  habilidad_oculta VARCHAR(100),
  hp INT,
  ataque INT,
  defensa INT,
  ataque_especial INT,
  defensa_especial INT,
  velocidad INT,
  sprite_url VARCHAR(255),
  nombre_entrenador VARCHAR(100) NOT NULL,
  email_entrenador VARCHAR(150) NOT NULL,
  apodo VARCHAR(100),
  nivel INT,
  es_capturado TINYINT(1) DEFAULT 0,
  fecha_captura DATE,
  observaciones TEXT,
  fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_nombre (nombre),
  INDEX idx_apodo (apodo)
);

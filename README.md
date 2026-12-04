Puntos Realizados por Isaac 
- Configurar el repositorio con la rama
- Creación de Modelos
- Creación de codigo SQL 
- Creación de la pantalla de bienvenida y controlador InicioController
- Creación de pantalla de registro y su controlador  y metodo save()
- Ver las instancia de un usuario
- Hasehar
- Creacion de DAOInstacia metodoe getall 
- Creacion d emeotpodo crear intancia  y getall instancia e imprentarlo al controlador, 
- Asignar n1 deparemno y nregistor a getsiona 

Puntos Realizados por Ana Belén:
- Creación del boceto de las vistas.
- Creación de la conexión de a la base de datos.
- Añadir las dependencias al proyecto.
- Creación de la pantalla de inicio de sesión.
- Controlador de la pnatalla de inicio y metodo GetAll();
- Creación de la pantalla de registro e inicio de sesión para departamentos.
- Creación del controlador de la pantalla de registro e inicio de sesión para departamentos.
- Creación de la pantalla principal del usuario y su controlador.
- Reorganización de la estructura del proyecto.
- Creación del formulario de creación de instancias.
- Actualizar Usuario
- Creación del controlador de la pantalla principal del departamento.
- Creación del método getPorDepartamento() en el GestionaDAO para obtener las instancias asignadas a un departamento.

CREATE DATABASE IF NOT EXISTS ayuntamiento
CHARACTER SET utf8mb4;

USE ayuntamiento;

CREATE TABLE Usuario (
dni VARCHAR(100) PRIMARY KEY,
nombre VARCHAR(100) NOT NULL,
email VARCHAR(150) NOT NULL UNIQUE,
contrasena_hash VARCHAR(255) NOT NULL
);

CREATE TABLE Instancia (
numero_registro INT AUTO_INCREMENT PRIMARY KEY,
fecha_presentacion DATE NOT NULL,
asunto VARCHAR(255) NOT NULL UNIQUE,
contenido VARCHAR(255),
dni_usuario VARCHAR(15) NOT NULL,
FOREIGN KEY (dni_usuario) REFERENCES Usuario(dni)
);

CREATE TABLE Departamento (
id INT AUTO_INCREMENT PRIMARY KEY,
nombre VARCHAR(100) NOT NULL UNIQUE,
contrasena_hash VARCHAR(255) NOT NULL
);

CREATE TABLE Gestiona (
id_departamento INT NOT NULL,
numero_registro INT NOT NULL,
estado ENUM('APROBADO', 'REVISANDO', 'PENDIENTE', 'CANCELADA')
NOT NULL DEFAULT 'PENDIENTE',
observacion VARCHAR(255),
fecha_aprobacion DATE,
PRIMARY KEY (id_departamento, numero_registro),
FOREIGN KEY (id_departamento) REFERENCES Departamento(id),
FOREIGN KEY (numero_registro) REFERENCES Instancia(numero_registro)
);



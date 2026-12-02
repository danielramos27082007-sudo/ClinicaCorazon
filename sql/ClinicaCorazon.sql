
-- =============================================
-- 1. CREAR BASE DE DATOS CLINICA CORAZON
-- =============================================

IF DB_ID('ClinicaCorazon') IS NULL
BEGIN
    CREATE DATABASE ClinicaCorazon;
END;
GO

USE ClinicaCorazon;
GO

-- =============================================
-- 2. TABLA ESPECIALIDAD
-- =============================================

CREATE TABLE Especialidad (
    IdEspecialidad INT IDENTITY(1,1) PRIMARY KEY,
    Nombre VARCHAR(100) NOT NULL,
    Descripcion VARCHAR(200)
);
GO

-- =============================================
-- 3. TABLA PACIENTE
-- =============================================

CREATE TABLE Paciente (
    IdPaciente INT IDENTITY(1,1) PRIMARY KEY,
    DNI VARCHAR(8) NOT NULL UNIQUE,
    Nombres VARCHAR(100) NOT NULL,
    Apellidos VARCHAR(100) NOT NULL,
    FechaNacimiento DATE,
    Sexo CHAR(1),
    Telefono VARCHAR(15),
    Direccion VARCHAR(150),
    CHECK (Sexo IN ('M', 'F') OR Sexo IS NULL)
);
GO

-- =============================================
-- 4. TABLA MEDICO
-- =============================================

CREATE TABLE Medico (
    IdMedico INT IDENTITY(1,1) PRIMARY KEY,
    Nombres VARCHAR(100) NOT NULL,
    Apellidos VARCHAR(100) NOT NULL,
    CMP VARCHAR(20) NOT NULL UNIQUE,
    Telefono VARCHAR(15),
    Correo VARCHAR(100),
    IdEspecialidad INT NOT NULL,

    FOREIGN KEY (IdEspecialidad)
    REFERENCES Especialidad(IdEspecialidad)
);
GO

-- =============================================
-- 5. TABLA CITA
-- =============================================

CREATE TABLE Cita (
    IdCita INT IDENTITY(1,1) PRIMARY KEY,
    IdPaciente INT NOT NULL,
    IdMedico INT NOT NULL,
    Fecha DATE NOT NULL,
    Hora TIME NOT NULL,
    Motivo VARCHAR(200),
    Estado VARCHAR(20) DEFAULT 'Pendiente',

    FOREIGN KEY (IdPaciente)
    REFERENCES Paciente(IdPaciente),

    FOREIGN KEY (IdMedico)
    REFERENCES Medico(IdMedico),

    CHECK (Estado IN ('Pendiente', 'Atendida', 'Cancelada'))
);
GO

-- =============================================
-- 6. TABLA HISTORIA CLINICA
-- =============================================

CREATE TABLE HistoriaClinica (
    IdHistoria INT IDENTITY(1,1) PRIMARY KEY,
    IdPaciente INT NOT NULL UNIQUE,
    FechaApertura DATE NOT NULL DEFAULT GETDATE(),
    GrupoSanguineo VARCHAR(5),
    Alergias VARCHAR(250),
    Antecedentes VARCHAR(500),

    FOREIGN KEY (IdPaciente)
    REFERENCES Paciente(IdPaciente)
);
GO

-- =============================================
-- 7. TABLA CONSULTA
-- =============================================

CREATE TABLE Consulta (
    IdConsulta INT IDENTITY(1,1) PRIMARY KEY,
    IdCita INT NOT NULL UNIQUE,
    FechaConsulta DATE NOT NULL DEFAULT GETDATE(),
    Sintomas VARCHAR(500),
    Diagnostico VARCHAR(500),
    Tratamiento VARCHAR(500),
    Observaciones VARCHAR(500),

    FOREIGN KEY (IdCita)
    REFERENCES Cita(IdCita)
);
GO

-- =============================================
-- 8. TABLA RECETA
-- =============================================

CREATE TABLE Receta (
    IdReceta INT IDENTITY(1,1) PRIMARY KEY,
    IdConsulta INT NOT NULL,
    FechaEmision DATE NOT NULL DEFAULT GETDATE(),
    Indicaciones VARCHAR(500),

    FOREIGN KEY (IdConsulta)
    REFERENCES Consulta(IdConsulta)
);
GO

-- =============================================
-- 9. TABLA MEDICAMENTO
-- =============================================

CREATE TABLE Medicamento (
    IdMedicamento INT IDENTITY(1,1) PRIMARY KEY,
    Nombre VARCHAR(100) NOT NULL,
    Presentacion VARCHAR(100),
    Precio DECIMAL(10,2) NOT NULL,
    Stock INT NOT NULL DEFAULT 0,

    CHECK (Precio >= 0),
    CHECK (Stock >= 0)
);
GO

-- =============================================
-- 10. TABLA DETALLE RECETA
-- =============================================

CREATE TABLE DetalleReceta (
    IdDetalle INT IDENTITY(1,1) PRIMARY KEY,
    IdReceta INT NOT NULL,
    IdMedicamento INT NOT NULL,
    Dosis VARCHAR(100),
    Frecuencia VARCHAR(100),
    Duracion VARCHAR(100),

    FOREIGN KEY (IdReceta)
    REFERENCES Receta(IdReceta),

    FOREIGN KEY (IdMedicamento)
    REFERENCES Medicamento(IdMedicamento)
);
GO

-- =============================================
-- 11. TABLA PAGO
-- =============================================

CREATE TABLE Pago (
    IdPago INT IDENTITY(1,1) PRIMARY KEY,
    IdCita INT NOT NULL,
    FechaPago DATE NOT NULL DEFAULT GETDATE(),
    Monto DECIMAL(10,2) NOT NULL,
    MetodoPago VARCHAR(30),
    Estado VARCHAR(20) DEFAULT 'Pendiente',

    FOREIGN KEY (IdCita)
    REFERENCES Cita(IdCita),

    CHECK (Monto >= 0),
    CHECK (Estado IN ('Pendiente', 'Pagado', 'Anulado'))
);
GO

-- =============================================
-- 12. VERIFICAR LAS TABLAS
-- =============================================

SELECT
    TABLE_NAME AS NombreTabla
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;
GO

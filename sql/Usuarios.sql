USE ClinicaCorazon;
GO

IF OBJECT_ID('Usuario', 'U') IS NULL
BEGIN
    CREATE TABLE Usuario (
        IdUsuario INT IDENTITY(1,1) PRIMARY KEY,
        NombreUsuario VARCHAR(50) NOT NULL UNIQUE,
        ClaveHash CHAR(64) NOT NULL,
        NombreCompleto VARCHAR(150) NOT NULL,
        Rol VARCHAR(20) NOT NULL,
        Activo BIT NOT NULL DEFAULT 1,
        UltimoAcceso DATETIME NULL,

        CHECK (Rol IN ('Administrador', 'Recepcion', 'Medico'))
    );
END
GO

IF NOT EXISTS (SELECT 1 FROM Usuario WHERE NombreUsuario = 'admin')
    INSERT INTO Usuario (NombreUsuario, ClaveHash, NombreCompleto, Rol) VALUES ('admin', 'bf6b5bdb74c79ece9fc0ad0ac9fb0359f9555d4f35a83b2e6ec69ae99e09603d', 'Administrador del sistema', 'Administrador');
IF NOT EXISTS (SELECT 1 FROM Usuario WHERE NombreUsuario = 'recepcion')
    INSERT INTO Usuario (NombreUsuario, ClaveHash, NombreCompleto, Rol) VALUES ('recepcion', 'bd7508245ef626dca1594c3bd611c4bb5d5f8f5dff1e78406337d8ae7389b2ba', 'Rosa Quispe Mendoza', 'Recepcion');
IF NOT EXISTS (SELECT 1 FROM Usuario WHERE NombreUsuario = 'medico')
    INSERT INTO Usuario (NombreUsuario, ClaveHash, NombreCompleto, Rol) VALUES ('medico', '114902e10b9cd9c1ec81d09e0fa9126faa46f58bc3f282d13b5c670ba3ff3620', 'Roberto Gonzales Perez', 'Medico');
GO

SELECT IdUsuario, NombreUsuario, NombreCompleto, Rol, Activo FROM Usuario;
GO

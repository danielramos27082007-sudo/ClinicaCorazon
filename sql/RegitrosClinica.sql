
USE ClinicaCorazon;
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;

BEGIN TRY
    BEGIN TRANSACTION;

    -- =========================================
    -- 1. LIMPIAR LOS DATOS ANTERIORES
    -- =========================================

    DELETE FROM DetalleReceta;
    DELETE FROM Pago;
    DELETE FROM Receta;
    DELETE FROM Consulta;
    DELETE FROM HistoriaClinica;
    DELETE FROM Cita;
    DELETE FROM Medicamento;
    DELETE FROM Medico;
    DELETE FROM Paciente;
    DELETE FROM Especialidad;

    -- Reiniciar los identificadores
    DBCC CHECKIDENT ('DetalleReceta', RESEED, 0);
    DBCC CHECKIDENT ('Pago', RESEED, 0);
    DBCC CHECKIDENT ('Receta', RESEED, 0);
    DBCC CHECKIDENT ('Consulta', RESEED, 0);
    DBCC CHECKIDENT ('HistoriaClinica', RESEED, 0);
    DBCC CHECKIDENT ('Cita', RESEED, 0);
    DBCC CHECKIDENT ('Medicamento', RESEED, 0);
    DBCC CHECKIDENT ('Medico', RESEED, 0);
    DBCC CHECKIDENT ('Paciente', RESEED, 0);
    DBCC CHECKIDENT ('Especialidad', RESEED, 0);

    -- =========================================
    -- 2. ESPECIALIDADES (20 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT Especialidad ON;

    INSERT INTO Especialidad
    (IdEspecialidad, Nombre, Descripcion)
    VALUES
    (1, 'Medicina General', 'Atencion medica general'),
    (2, 'Cardiologia', 'Diagnostico y tratamiento del corazon'),
    (3, 'Pediatria', 'Atencion medica infantil'),
    (4, 'Dermatologia', 'Tratamiento de enfermedades de la piel'),
    (5, 'Odontologia', 'Salud y cuidado dental'),
    (6, 'Ginecologia', 'Salud del sistema reproductor femenino'),
    (7, 'Traumatologia', 'Tratamiento de lesiones oseas y musculares'),
    (8, 'Neurologia', 'Enfermedades del sistema nervioso'),
    (9, 'Oftalmologia', 'Cuidado de la salud visual'),
    (10, 'Urologia', 'Salud del sistema urinario'),
    (11, 'Psicologia', 'Atencion de la salud emocional'),
    (12, 'Psiquiatria', 'Tratamiento de trastornos mentales'),
    (13, 'Endocrinologia', 'Enfermedades hormonales'),
    (14, 'Gastroenterologia', 'Enfermedades digestivas'),
    (15, 'Neumologia', 'Enfermedades respiratorias'),
    (16, 'Nutricion', 'Evaluacion y orientacion nutricional'),
    (17, 'Otorrinolaringologia', 'Enfermedades de oido nariz y garganta'),
    (18, 'Reumatologia', 'Enfermedades de articulaciones'),
    (19, 'Nefrologia', 'Enfermedades de los rinones'),
    (20, 'Oncologia', 'Prevencion y tratamiento del cancer');

    SET IDENTITY_INSERT Especialidad OFF;

    -- =========================================
    -- 3. PACIENTES (25 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT Paciente ON;

    INSERT INTO Paciente
    (IdPaciente, DNI, Nombres, Apellidos, FechaNacimiento,
     Sexo, Telefono, Direccion)
    VALUES
    (1, '74125836', 'Carlos Alberto', 'Ramirez Torres', '1988-04-15', 'M', '987654321', 'Av. Los Jardines 245, San Juan de Lurigancho'),
    (2, '72845196', 'Maria Fernanda', 'Lopez Garcia', '1995-09-22', 'F', '986543210', 'Jr. Las Flores 125, Los Olivos'),
    (3, '71523648', 'Jose Antonio', 'Fernandez Ruiz', '1982-01-10', 'M', '985432109', 'Av. La Marina 850, San Miguel'),
    (4, '76321458', 'Ana Lucia', 'Castillo Perez', '1998-06-18', 'F', '984321098', 'Jr. Los Pinos 340, Ate'),
    (5, '70234561', 'Luis Enrique', 'Mendoza Flores', '1975-11-30', 'M', '983210987', 'Av. Tupac Amaru 560, Comas'),
    (6, '75412389', 'Lucia Isabel', 'Vargas Diaz', '2012-03-12', 'F', '982109876', 'Calle Las Rosas 210, Santa Anita'),
    (7, '73985214', 'Pedro Miguel', 'Sanchez Rojas', '1990-07-25', 'M', '981098765', 'Av. Huaylas 420, Chorrillos'),
    (8, '74632185', 'Sofia Alejandra', 'Torres Medina', '1993-12-05', 'F', '980987654', 'Jr. Los Alamos 150, La Molina'),
    (9, '71896325', 'Jorge Luis', 'Quispe Huaman', '1986-02-14', 'M', '979876543', 'Av. Canto Grande 1200, San Juan de Lurigancho'),
    (10, '76985231', 'Daniela Milagros', 'Flores Navarro', '2001-08-19', 'F', '978765432', 'Jr. Los Olivos 320, Independencia'),
    (11, '73521469', 'Miguel Angel', 'Herrera Castro', '1979-05-27', 'M', '977654321', 'Av. Brasil 450, Jesus Maria'),
    (12, '75236981', 'Valeria Nicole', 'Morales Vega', '1997-10-11', 'F', '976543210', 'Calle San Martin 230, Pueblo Libre'),
    (13, '70458963', 'Ricardo Javier', 'Paredes Leon', '1984-03-08', 'M', '975432109', 'Av. Universitaria 980, San Martin de Porres'),
    (14, '74859632', 'Camila Andrea', 'Gutierrez Soto', '2000-01-16', 'F', '974321098', 'Jr. Lima 560, Rimac'),
    (15, '72145698', 'Fernando David', 'Chavez Romero', '1972-09-04', 'M', '973210987', 'Av. Primavera 780, Surco'),
    (16, '75698412', 'Gabriela Paola', 'Reyes Mendoza', '1991-04-23', 'F', '972109876', 'Calle Los Cedros 110, Miraflores'),
    (17, '71369852', 'Andres Felipe', 'Vasquez Ramos', '1989-12-17', 'M', '971098765', 'Av. Proceres 670, San Juan de Lurigancho'),
    (18, '76741258', 'Valentina Rosa', 'Aguilar Campos', '2003-07-29', 'F', '970987654', 'Jr. Tacna 340, Magdalena'),
    (19, '73025814', 'Manuel Antonio', 'Espinoza Silva', '1968-06-21', 'M', '969876543', 'Av. Peru 890, San Martin de Porres'),
    (20, '74589631', 'Claudia Patricia', 'Rojas Medina', '1987-11-13', 'F', '968765432', 'Calle Los Girasoles 220, Ate'),
    (21, '71963254', 'Oscar Eduardo', 'Vera Salazar', '1994-02-28', 'M', '967654321', 'Av. Central 510, Villa El Salvador'),
    (22, '75841269', 'Fiorella Isabel', 'Navarro Cruz', '1999-05-09', 'F', '966543210', 'Jr. Ayacucho 140, Breña'),
    (23, '70698523', 'Alberto Martin', 'Cabrera Flores', '1977-08-02', 'M', '965432109', 'Av. Angamos 730, Surquillo'),
    (24, '74236985', 'Mariana Celeste', 'Silva Torres', '2002-12-20', 'F', '964321098', 'Calle Las Gardenias 330, San Borja'),
    (25, '76125849', 'Raul Fernando', 'Molina Herrera', '1981-10-06', 'M', '963210987', 'Av. Los Heroes 610, San Juan de Miraflores');

    SET IDENTITY_INSERT Paciente OFF;

    -- =========================================
    -- 4. MEDICOS (20 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT Medico ON;

    INSERT INTO Medico
    (IdMedico, Nombres, Apellidos, CMP, Telefono, Correo, IdEspecialidad)
    VALUES
    (1, 'Roberto Carlos', 'Gonzales Perez', 'CMP-10001', '991234501', 'roberto.gonzales@clinica.com', 1),
    (2, 'Patricia Elena', 'Ramirez Soto', 'CMP-10002', '991234502', 'patricia.ramirez@clinica.com', 2),
    (3, 'Fernando Miguel', 'Castro Leon', 'CMP-10003', '991234503', 'fernando.castro@clinica.com', 3),
    (4, 'Carmen Rosa', 'Diaz Flores', 'CMP-10004', '991234504', 'carmen.diaz@clinica.com', 4),
    (5, 'Miguel Angel', 'Rojas Vega', 'CMP-10005', '991234505', 'miguel.rojas@clinica.com', 5),
    (6, 'Andrea Milagros', 'Salazar Torres', 'CMP-10006', '991234506', 'andrea.salazar@clinica.com', 6),
    (7, 'Javier Eduardo', 'Mendoza Ruiz', 'CMP-10007', '991234507', 'javier.mendoza@clinica.com', 7),
    (8, 'Luis Alberto', 'Paredes Castro', 'CMP-10008', '991234508', 'luis.paredes@clinica.com', 8),
    (9, 'Rosa Maria', 'Vargas Leon', 'CMP-10009', '991234509', 'rosa.vargas@clinica.com', 9),
    (10, 'Daniel Enrique', 'Flores Rojas', 'CMP-10010', '991234510', 'daniel.flores@clinica.com', 10),
    (11, 'Monica Patricia', 'Herrera Silva', 'CMP-10011', '991234511', 'monica.herrera@clinica.com', 11),
    (12, 'Carlos Alberto', 'Navarro Diaz', 'CMP-10012', '991234512', 'carlos.navarro@clinica.com', 12),
    (13, 'Gabriela Fernanda', 'Chavez Soto', 'CMP-10013', '991234513', 'gabriela.chavez@clinica.com', 13),
    (14, 'Jose Manuel', 'Reyes Flores', 'CMP-10014', '991234514', 'jose.reyes@clinica.com', 14),
    (15, 'Claudia Isabel', 'Torres Medina', 'CMP-10015', '991234515', 'claudia.torres@clinica.com', 15),
    (16, 'Alvaro Martin', 'Quispe Ramos', 'CMP-10016', '991234516', 'alvaro.quispe@clinica.com', 16),
    (17, 'Silvia Elena', 'Gutierrez Vega', 'CMP-10017', '991234517', 'silvia.gutierrez@clinica.com', 17),
    (18, 'Hector Javier', 'Molina Castro', 'CMP-10018', '991234518', 'hector.molina@clinica.com', 18),
    (19, 'Veronica Lucia', 'Aguilar Romero', 'CMP-10019', '991234519', 'veronica.aguilar@clinica.com', 19),
    (20, 'Manuel Ricardo', 'Espinoza Leon', 'CMP-10020', '991234520', 'manuel.espinoza@clinica.com', 20);

    SET IDENTITY_INSERT Medico OFF;

    -- =========================================
    -- 5. CITAS (30 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT Cita ON;

    INSERT INTO Cita
    (IdCita, IdPaciente, IdMedico, Fecha, Hora, Motivo, Estado)
    VALUES
    (1, 1, 1, '2026-10-01', '08:00', 'Chequeo medico general', 'Atendida'),
    (2, 2, 2, '2026-10-02', '09:00', 'Dolor en el pecho', 'Atendida'),
    (3, 3, 1, '2026-10-03', '10:00', 'Malestar general', 'Atendida'),
    (4, 4, 4, '2026-10-04', '11:00', 'Irritacion en la piel', 'Atendida'),
    (5, 5, 2, '2026-10-05', '08:30', 'Control de presion arterial', 'Atendida'),
    (6, 6, 3, '2026-10-06', '09:30', 'Control pediatrico', 'Atendida'),
    (7, 7, 5, '2026-10-07', '10:30', 'Dolor dental', 'Atendida'),
    (8, 8, 6, '2026-10-08', '11:30', 'Control ginecologico', 'Atendida'),
    (9, 9, 7, '2026-10-09', '12:00', 'Dolor en la rodilla', 'Atendida'),
    (10, 10, 9, '2026-10-10', '08:00', 'Vision borrosa', 'Atendida'),
    (11, 11, 13, '2026-10-11', '09:00', 'Control hormonal', 'Atendida'),
    (12, 12, 14, '2026-10-12', '10:00', 'Dolor abdominal', 'Atendida'),
    (13, 13, 15, '2026-10-13', '11:00', 'Tos persistente', 'Atendida'),
    (14, 14, 1, '2026-10-14', '12:00', 'Consulta general', 'Atendida'),
    (15, 15, 2, '2026-10-15', '08:30', 'Control cardiologico', 'Atendida'),
    (16, 16, 11, '2026-10-16', '09:30', 'Consulta psicologica', 'Atendida'),
    (17, 17, 8, '2026-10-17', '10:30', 'Dolor de cabeza frecuente', 'Atendida'),
    (18, 18, 3, '2026-10-18', '11:30', 'Fiebre infantil', 'Atendida'),
    (19, 19, 19, '2026-10-19', '12:00', 'Control renal', 'Atendida'),
    (20, 20, 16, '2026-10-20', '08:00', 'Evaluacion nutricional', 'Atendida'),
    (21, 21, 1, '2026-10-21', '09:00', 'Dolor de garganta', 'Atendida'),
    (22, 22, 4, '2026-10-22', '10:00', 'Revision dermatologica', 'Atendida'),
    (23, 23, 10, '2026-10-23', '11:00', 'Control urologico', 'Atendida'),
    (24, 24, 5, '2026-10-24', '12:00', 'Limpieza dental', 'Atendida'),
    (25, 25, 18, '2026-10-25', '08:30', 'Dolor en las articulaciones', 'Atendida'),
    (26, 1, 2, '2026-11-11', '09:00', 'Segundo control cardiologico', 'Pendiente'),
    (27, 2, 1, '2026-11-12', '10:00', 'Control general', 'Pendiente'),
    (28, 5, 13, '2026-11-13', '11:00', 'Evaluacion endocrinologica', 'Pendiente'),
    (29, 10, 9, '2026-11-14', '12:00', 'Control de la vista', 'Pendiente'),
    (30, 15, 7, '2026-11-15', '08:30', 'Revision traumatologica', 'Pendiente');

    SET IDENTITY_INSERT Cita OFF;

    -- =========================================
    -- 6. HISTORIAS CLINICAS (25 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT HistoriaClinica ON;

    INSERT INTO HistoriaClinica
    (IdHistoria, IdPaciente, FechaApertura, GrupoSanguineo, Alergias, Antecedentes)
    VALUES
    (1, 1, '2026-10-01', 'O+', 'Ninguna conocida', 'Sin antecedentes relevantes'),
    (2, 2, '2026-10-02', 'A+', 'Polvo', 'Antecedentes familiares de hipertension'),
    (3, 3, '2026-10-03', 'B+', 'Ninguna conocida', 'Sin antecedentes relevantes'),
    (4, 4, '2026-10-04', 'O-', 'Penicilina', 'Antecedentes de alergia a medicamentos'),
    (5, 5, '2026-10-05', 'AB+', 'Ninguna conocida', 'Antecedentes familiares de diabetes'),
    (6, 6, '2026-10-06', 'A-', 'Ninguna conocida', 'Controles pediatricos regulares'),
    (7, 7, '2026-10-07', 'O+', 'Polen', 'Rinitis estacional'),
    (8, 8, '2026-10-08', 'B-', 'Ninguna conocida', 'Sin antecedentes relevantes'),
    (9, 9, '2026-10-09', 'A+', 'Ninguna conocida', 'Antecedentes de dolor muscular'),
    (10, 10, '2026-10-10', 'O+', 'Ninguna conocida', 'Usa lentes para lectura'),
    (11, 11, '2026-10-11', 'B+', 'Mariscos', 'Antecedentes familiares de diabetes'),
    (12, 12, '2026-10-12', 'AB+', 'Ninguna conocida', 'Sin antecedentes relevantes'),
    (13, 13, '2026-10-13', 'O-', 'Ninguna conocida', 'Antecedentes de tabaquismo'),
    (14, 14, '2026-10-14', 'A+', 'Polvo', 'Rinitis alergica'),
    (15, 15, '2026-10-15', 'O+', 'Ninguna conocida', 'Antecedentes familiares de cardiopatia'),
    (16, 16, '2026-10-16', 'B+', 'Ninguna conocida', 'Sin antecedentes relevantes'),
    (17, 17, '2026-10-17', 'A-', 'Ninguna conocida', 'Cefaleas recurrentes'),
    (18, 18, '2026-10-18', 'O+', 'Ninguna conocida', 'Controles pediatricos regulares'),
    (19, 19, '2026-10-19', 'AB-', 'Ninguna conocida', 'Antecedentes de calculos renales'),
    (20, 20, '2026-10-20', 'A+', 'Lactosa', 'Sin antecedentes relevantes'),
    (21, 21, '2026-10-21', 'B+', 'Ninguna conocida', 'Sin antecedentes relevantes'),
    (22, 22, '2026-10-22', 'O+', 'Ninguna conocida', 'Dermatitis ocasional'),
    (23, 23, '2026-10-23', 'A-', 'Ninguna conocida', 'Antecedentes de infeccion urinaria'),
    (24, 24, '2026-10-24', 'B-', 'Ninguna conocida', 'Sin antecedentes relevantes'),
    (25, 25, '2026-10-25', 'O+', 'Ninguna conocida', 'Dolor articular ocasional');

    SET IDENTITY_INSERT HistoriaClinica OFF;

    -- =========================================
    -- 7. CONSULTAS (25 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT Consulta ON;

    INSERT INTO Consulta
    (IdConsulta, IdCita, FechaConsulta, Sintomas, Diagnostico, Tratamiento, Observaciones)
    VALUES
    (1, 1, '2026-10-01', 'Dolor de cabeza y cansancio', 'Cefalea tensional por evaluar', 'Reposo y seguimiento medico', 'Se recomienda control'),
    (2, 2, '2026-10-02', 'Palpitaciones y molestias en el pecho', 'Evaluacion cardiologica inicial', 'Evaluacion complementaria', 'Se solicita seguimiento'),
    (3, 3, '2026-10-03', 'Malestar general y fatiga', 'Cuadro de malestar general', 'Hidratacion y descanso', 'Control si persisten sintomas'),
    (4, 4, '2026-10-04', 'Enrojecimiento y picazon', 'Dermatitis por evaluar', 'Cuidado dermatologico', 'Evitar productos irritantes'),
    (5, 5, '2026-10-05', 'Mareos ocasionales', 'Presion arterial elevada por evaluar', 'Monitoreo de presion', 'Control posterior'),
    (6, 6, '2026-10-06', 'Tos y congestion nasal', 'Infeccion respiratoria por evaluar', 'Cuidados generales', 'Seguimiento pediatrico'),
    (7, 7, '2026-10-07', 'Dolor en una pieza dental', 'Caries dental', 'Tratamiento odontologico', 'Programar control dental'),
    (8, 8, '2026-10-08', 'Molestias abdominales', 'Evaluacion ginecologica', 'Seguimiento especializado', 'Control programado'),
    (9, 9, '2026-10-09', 'Dolor al caminar', 'Lesion muscular por evaluar', 'Reposo y evaluacion', 'Evitar esfuerzo fisico'),
    (10, 10, '2026-10-10', 'Vision borrosa', 'Alteracion visual por evaluar', 'Evaluacion oftalmologica', 'Realizar control visual'),
    (11, 11, '2026-10-11', 'Sed frecuente y cansancio', 'Evaluacion metabolica', 'Examenes de laboratorio', 'Revisar resultados'),
    (12, 12, '2026-10-12', 'Dolor abdominal despues de comer', 'Trastorno digestivo por evaluar', 'Evaluacion gastroenterologica', 'Control de alimentacion'),
    (13, 13, '2026-10-13', 'Tos persistente', 'Sintomas respiratorios por evaluar', 'Evaluacion respiratoria', 'Seguimiento medico'),
    (14, 14, '2026-10-14', 'Dolor de garganta', 'Faringitis por evaluar', 'Cuidados generales', 'Control si empeora'),
    (15, 15, '2026-10-15', 'Palpitaciones ocasionales', 'Control cardiologico', 'Evaluacion complementaria', 'Seguimiento programado'),
    (16, 16, '2026-10-16', 'Dificultad para dormir', 'Evaluacion psicologica', 'Orientacion psicologica', 'Continuar sesiones'),
    (17, 17, '2026-10-17', 'Dolor de cabeza frecuente', 'Cefalea recurrente por evaluar', 'Seguimiento neurologico', 'Registrar frecuencia de sintomas'),
    (18, 18, '2026-10-18', 'Fiebre y congestion', 'Cuadro respiratorio por evaluar', 'Cuidados pediatricos', 'Vigilar evolucion'),
    (19, 19, '2026-10-19', 'Dolor lumbar', 'Evaluacion renal', 'Examenes complementarios', 'Revisar resultados'),
    (20, 20, '2026-10-20', 'Aumento de peso', 'Evaluacion nutricional', 'Orientacion alimentaria', 'Control nutricional'),
    (21, 21, '2026-10-21', 'Dolor de garganta y tos', 'Infeccion respiratoria por evaluar', 'Cuidados generales', 'Seguimiento'),
    (22, 22, '2026-10-22', 'Picazon y manchas en la piel', 'Dermatitis por evaluar', 'Evaluacion dermatologica', 'Evitar irritantes'),
    (23, 23, '2026-10-23', 'Molestias al orinar', 'Infeccion urinaria por evaluar', 'Evaluacion urologica', 'Examen de orina'),
    (24, 24, '2026-10-24', 'Sensibilidad dental', 'Evaluacion odontologica', 'Higiene y tratamiento dental', 'Control posterior'),
    (25, 25, '2026-10-25', 'Dolor en las articulaciones', 'Dolor articular por evaluar', 'Evaluacion reumatologica', 'Seguimiento especializado');

    SET IDENTITY_INSERT Consulta OFF;

    -- =========================================
    -- 8. MEDICAMENTOS (25 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT Medicamento ON;

    INSERT INTO Medicamento
    (IdMedicamento, Nombre, Presentacion, Precio, Stock)
    VALUES
    (1, 'Paracetamol', 'Tabletas 500 mg', 5.00, 150),
    (2, 'Ibuprofeno', 'Tabletas 400 mg', 8.50, 100),
    (3, 'Loratadina', 'Tabletas 10 mg', 6.00, 80),
    (4, 'Amoxicilina', 'Capsulas 500 mg', 15.00, 60),
    (5, 'Omeprazol', 'Capsulas 20 mg', 12.00, 90),
    (6, 'Vitamina C', 'Tabletas 500 mg', 10.00, 120),
    (7, 'Clotrimazol', 'Crema 1%', 14.00, 45),
    (8, 'Sales de rehidratacion oral', 'Sobres', 3.50, 130),
    (9, 'Diclofenaco', 'Gel topico', 18.00, 55),
    (10, 'Salbutamol', 'Inhalador', 25.00, 35),
    (11, 'Metformina', 'Tabletas 850 mg', 16.00, 75),
    (12, 'Losartan', 'Tabletas 50 mg', 13.00, 85),
    (13, 'Cetirizina', 'Tabletas 10 mg', 7.50, 90),
    (14, 'Carbonato de calcio', 'Tabletas 500 mg', 9.00, 65),
    (15, 'Sulfato ferroso', 'Tabletas 300 mg', 8.00, 100),
    (16, 'Hidrocortisona', 'Crema 1%', 16.00, 40),
    (17, 'Clorhexidina', 'Solucion bucal', 19.00, 50),
    (18, 'Fluconazol', 'Capsulas 150 mg', 11.00, 45),
    (19, 'Acido folico', 'Tabletas 5 mg', 6.50, 110),
    (20, 'Ambroxol', 'Jarabe 120 ml', 14.50, 70),
    (21, 'Naproxeno', 'Tabletas 550 mg', 12.00, 60),
    (22, 'Dextrometorfano', 'Jarabe 120 ml', 17.00, 45),
    (23, 'Miconazol', 'Crema 2%', 13.00, 55),
    (24, 'Multivitaminico', 'Tabletas', 22.00, 80),
    (25, 'Solucion salina', 'Frasco 500 ml', 8.00, 100);

    SET IDENTITY_INSERT Medicamento OFF;

    -- =========================================
    -- 9. RECETAS (20 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT Receta ON;

    INSERT INTO Receta
    (IdReceta, IdConsulta, FechaEmision, Indicaciones)
    VALUES
    (1, 1, '2026-10-01', 'Receta de ejemplo: seguir indicaciones del profesional'),
    (2, 2, '2026-10-02', 'Receta de ejemplo: realizar controles indicados'),
    (3, 3, '2026-10-03', 'Seguir indicaciones medicas y mantener hidratacion'),
    (4, 4, '2026-10-04', 'Aplicar tratamiento segun evaluacion profesional'),
    (5, 5, '2026-10-05', 'Seguir control de presion indicado por el medico'),
    (6, 6, '2026-10-06', 'Seguir indicaciones pediatricas'),
    (7, 7, '2026-10-07', 'Cumplir el tratamiento odontologico indicado'),
    (8, 8, '2026-10-08', 'Seguir indicaciones del especialista'),
    (9, 9, '2026-10-09', 'Cumplir recomendaciones de cuidado muscular'),
    (10, 10, '2026-10-10', 'Seguir indicaciones de evaluacion visual'),
    (11, 11, '2026-10-11', 'Seguir indicaciones del especialista'),
    (12, 12, '2026-10-12', 'Mantener recomendaciones de alimentacion'),
    (13, 13, '2026-10-13', 'Seguir indicaciones respiratorias'),
    (14, 14, '2026-10-14', 'Cumplir cuidados indicados'),
    (15, 15, '2026-10-15', 'Seguir indicaciones del cardiologo'),
    (16, 16, '2026-10-16', 'Continuar seguimiento profesional'),
    (17, 17, '2026-10-17', 'Seguir indicaciones del especialista'),
    (18, 18, '2026-10-18', 'Cumplir recomendaciones pediatricas'),
    (19, 19, '2026-10-19', 'Seguir indicaciones de evaluacion renal'),
    (20, 20, '2026-10-20', 'Seguir plan de orientacion nutricional');

    SET IDENTITY_INSERT Receta OFF;

    -- =========================================
    -- 10. DETALLE DE RECETAS (30 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT DetalleReceta ON;

    INSERT INTO DetalleReceta
    (IdDetalle, IdReceta, IdMedicamento, Dosis, Frecuencia, Duracion)
    VALUES
    (1, 1, 1, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (2, 1, 5, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (3, 2, 12, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (4, 2, 6, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (5, 3, 8, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (6, 3, 1, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (7, 4, 7, 'Uso externo segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (8, 4, 16, 'Uso externo segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (9, 5, 12, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (10, 5, 5, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (11, 6, 20, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (12, 6, 8, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (13, 7, 17, 'Uso bucal segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (14, 7, 1, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (15, 8, 19, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (16, 9, 9, 'Uso externo segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (17, 9, 21, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (18, 10, 6, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (19, 11, 11, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (20, 11, 15, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (21, 12, 5, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (22, 13, 10, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (23, 13, 20, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (24, 14, 3, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (25, 15, 12, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (26, 16, 24, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (27, 17, 1, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (28, 18, 8, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (29, 19, 25, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion'),
    (30, 20, 24, 'Segun prescripcion', 'Segun prescripcion', 'Segun prescripcion');

    SET IDENTITY_INSERT DetalleReceta OFF;

    -- =========================================
    -- 11. PAGOS (30 REGISTROS)
    -- =========================================

    SET IDENTITY_INSERT Pago ON;

    INSERT INTO Pago
    (IdPago, IdCita, FechaPago, Monto, MetodoPago, Estado)
    VALUES
    (1, 1, '2026-10-01', 60.00, 'Efectivo', 'Pagado'),
    (2, 2, '2026-10-02', 120.00, 'Tarjeta', 'Pagado'),
    (3, 3, '2026-10-03', 50.00, 'Yape', 'Pagado'),
    (4, 4, '2026-10-04', 75.00, 'Efectivo', 'Pagado'),
    (5, 5, '2026-10-05', 100.00, 'Transferencia', 'Pagado'),
    (6, 6, '2026-10-06', 65.00, 'Yape', 'Pagado'),
    (7, 7, '2026-10-07', 80.00, 'Tarjeta', 'Pagado'),
    (8, 8, '2026-10-08', 90.00, 'Efectivo', 'Pagado'),
    (9, 9, '2026-10-09', 110.00, 'Yape', 'Pagado'),
    (10, 10, '2026-10-10', 85.00, 'Tarjeta', 'Pagado'),
    (11, 11, '2026-10-11', 130.00, 'Transferencia', 'Pagado'),
    (12, 12, '2026-10-12', 95.00, 'Efectivo', 'Pagado'),
    (13, 13, '2026-10-13', 100.00, 'Yape', 'Pagado'),
    (14, 14, '2026-10-14', 50.00, 'Tarjeta', 'Pagado'),
    (15, 15, '2026-10-15', 120.00, 'Efectivo', 'Pagado'),
    (16, 16, '2026-10-16', 70.00, 'Yape', 'Pagado'),
    (17, 17, '2026-10-17', 110.00, 'Tarjeta', 'Pagado'),
    (18, 18, '2026-10-18', 65.00, 'Efectivo', 'Pagado'),
    (19, 19, '2026-10-19', 125.00, 'Transferencia', 'Pagado'),
    (20, 20, '2026-10-20', 80.00, 'Yape', 'Pagado'),
    (21, 21, '2026-10-21', 55.00, 'Efectivo', 'Pagado'),
    (22, 22, '2026-10-22', 75.00, 'Tarjeta', 'Pagado'),
    (23, 23, '2026-10-23', 100.00, 'Yape', 'Pagado'),
    (24, 24, '2026-10-24', 90.00, 'Efectivo', 'Pagado'),
    (25, 25, '2026-10-25', 115.00, 'Transferencia', 'Pagado'),
    (26, 26, '2026-11-11', 120.00, 'Tarjeta', 'Pendiente'),
    (27, 27, '2026-11-12', 50.00, 'Yape', 'Pendiente'),
    (28, 28, '2026-11-13', 130.00, 'Efectivo', 'Pendiente'),
    (29, 29, '2026-11-14', 85.00, 'Tarjeta', 'Pendiente'),
    (30, 30, '2026-11-15', 110.00, 'Yape', 'Pendiente');

    SET IDENTITY_INSERT Pago OFF;

    COMMIT TRANSACTION;

    PRINT 'Datos ficticios insertados correctamente en ClinicaCorazon.';

END TRY
BEGIN CATCH

    IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;

    PRINT 'ERROR AL INSERTAR LOS DATOS:';
    PRINT ERROR_MESSAGE();

END CATCH;
GO

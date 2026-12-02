# Pantallas del sistema

> Las capturas se generaron en un entorno de prueba con los datos de `RegitrosClinica.sql` y la fecha
> 14/11/2026. En Windows con FlatLaf, los combos y campos se ven más redondeados y la fuente es Segoe UI.

## 1. Panel general (`view/PanelGeneral.java`)
![Panel general](capturas/01_panel_general.png)

- **4 tarjetas**: ingresos cobrados (suma de pagos *Pagado*), citas pendientes (con cuántas están vencidas),
  pacientes registrados (con historias abiertas) y medicamentos en catálogo (con cuántos tienen stock bajo < 40).
- **Gráficos de barras** dibujados con `Graphics2D` (`GraficoBarras`): ingresos por método de pago y citas por especialidad (top 6).
- **Citas por estado**: Pendiente, Atendida y Cancelada.
- **Tablas**: próximas citas pendientes (las vencidas aparecen en rojo) y los 5 medicamentos con menor stock.
- **Búsqueda global**: escribe un nombre, DNI o CMP y presiona Enter. Al elegir un resultado te lleva a Pacientes o a Médicos (aquí está el ejemplo de *downcasting*).
- Todo se lee de la BD en segundo plano (`SwingWorker`) cada vez que se abre el panel.

## 2. Citas (`view/PanelCitas.java`)
![Citas](capturas/02_citas.png)

- Tabla con fecha, hora, paciente (con DNI), médico / especialidad, motivo y estado con etiqueta de color.
- **Filtros**: estado y rango de fechas (dd/mm/aaaa), más búsqueda en vivo por DNI o apellido.
- **Detalle** de la cita seleccionada: datos del paciente, historia (grupo, alergias, antecedentes), datos de la cita, última consulta y último pago.
- **Botones**: Nueva cita · Reprogramar · Cancelar · Iniciar consulta (registra síntomas, diagnóstico y tratamiento en `Consulta` y marca la cita como Atendida).
- **Validaciones**: médico sin otra cita a la misma fecha y hora, fecha no pasada, horario de 07:00 a 20:00 y ningún cambio en citas Atendidas o Canceladas.
- Abajo: **Últimas citas atendidas** (usa `reversed()` de Java 21).

![Nueva cita](capturas/05_dialogo_cita.png)

## 3. Pacientes (`view/PanelPacientes.java`)
![Pacientes](capturas/03_pacientes.png)

- Tabla con DNI, nombre, edad, sexo, teléfono y distrito; búsqueda en vivo por DNI o apellido.
- **Ficha**: datos personales, grupo sanguíneo, alergias (en rojo si tiene), antecedentes y sus citas con estado.
- **CRUD**: Nuevo / Editar con un diálogo que valida todo; Eliminar está bloqueado si el paciente tiene citas (muestra un mensaje claro).
- **Exportar CSV** de la lista visible (interfaz `Exportable`).

![Editar paciente](capturas/06_dialogo_paciente.png)

## 4. Médicos (`view/PanelMedicos.java`)
![Médicos](capturas/04_medicos.png)

- Tarjetas con nombre, especialidad, CMP, teléfono y cantidad de citas.
- Filtro por especialidad (JComboBox cargado desde la BD) y búsqueda por nombre o CMP.
- **CRUD**: CMP único, correo con formato válido, especialidad obligatoria; no se elimina si tiene citas.
- **Ficha** imprimible (interfaz `Imprimible`) y **Exportar CSV**.


## 0. Inicio de sesión (`view/LoginFrame.java`)
![Inicio de sesión](capturas/10_login.png)

- Usuario y contraseña (con opción **Mostrar contraseña**). Enter para ingresar.
- Mensaje de error debajo del formulario; tras 3 intentos fallidos se bloquea 30 segundos.
- Según el rol, el menú habilita solo sus módulos:

![Menú del rol Recepción](capturas/18_rol_recepcion.png)

## 5. Historias clínicas (`view/PanelHistorias.java`)
![Historias clínicas](capturas/11_historias.png)

- Lista de historias (N.° HC-0001, paciente, apertura, grupo, alergias) con búsqueda en vivo.
- A la derecha se editan grupo sanguíneo, alergias y antecedentes, y se ve la última consulta.
- **+ Abrir historia** para pacientes que no tienen; **Ver consultas** abre Consultas filtrado por el DNI.

## 6. Consultas (`view/PanelConsultas.java`)
![Consultas](capturas/12_consultas.png)

- Consultas con paciente, médico/especialidad, diagnóstico y si tienen receta.
- Se editan síntomas, diagnóstico, tratamiento y observaciones.
- **Generar receta** (o **Ver receta** si ya tiene) y **+ Nueva consulta** a partir de una cita pendiente.

## 7. Recetas (`view/PanelRecetas.java`)
![Recetas](capturas/13_recetas.png)

- Recetas con su paciente, médico y cantidad de medicamentos.
- Detalle con diagnóstico, indicaciones y medicamentos (dosis, frecuencia, duración).
- **+ Agregar** medicamento, **Quitar**, **Imprimir**, **Guardar indicaciones** y **Eliminar receta**.

![Agregar medicamento](capturas/20_dialogo_medicamento.png)

## 8. Medicamentos (`view/PanelMedicamentos.java`)
![Medicamentos](capturas/14_medicamentos.png)

- Inventario con precio y stock en color (rojo < 40, ámbar < 60, verde).
- Formulario a la derecha para registrar o editar; **Eliminar** bloqueado si está en alguna receta.

## 9. Pagos (`view/PanelPagos.java`)
![Pagos](capturas/15_pagos.png)

- Filtro por estado y búsqueda; gráfico de lo cobrado por método; conteo por estado.
- **Marcar como pagado** (elige el método) para pagos pendientes, **Anular** y **+ Registrar pago**.

![Registrar pago](capturas/19_dialogo_pago.png)

## 10. Especialidades (`view/PanelEspecialidades.java`)
![Especialidades](capturas/16_especialidades.png)

- Catálogo con cantidad de médicos y citas; estado **Sin médico** en rojo.
- Registrar, editar y eliminar (bloqueado si tiene médicos); lista los médicos de la especialidad elegida.

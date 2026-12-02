# Temas de POO: dónde se aplica cada uno

El código no lleva comentarios; usa esta tabla para ubicar cada tema.
Todas las rutas empiezan en `src/main/java/com/clinica/`.

| # | Tema | Clase(s) | Archivo(s) | Qué mostrar en la exposición |
|---|------|----------|------------|------------------------------|
| 1 | **Encapsulamiento** | `Persona`, `Paciente`, `Medico`, `Cita`, `Pago`, `Medicamento` | `model/Persona.java`, `model/Paciente.java`, `model/Medico.java`, `model/Cita.java` | Atributos `private`/`protected`; los setters validan (DNI de 8 dígitos, sexo M/F, correo, stock ≥ 0). `getCitas()` devuelve una lista de solo lectura. |
| 1 | **Constructores** (vacío, sin Id, completo) | `Paciente`, `Medico`, `Cita`, `Tarjeta`, `DialogCita` | `model/Paciente.java`, `model/Medico.java`, `model/Cita.java`, `view/components/Tarjeta.java` | `Paciente()`, `Paciente(dni, …)` y `Paciente(id, dni, …)`; el completo reutiliza al otro con `this(...)`. |
| 1 | **Sobrecarga de métodos** | `PacienteDAO`, `MedicoDAO`, `CitaDAO`, `TarjetaIndicador`, `DialogCita` | `dao/PacienteDAO.java`, `dao/CitaDAO.java`, `dao/MedicoDAO.java`, `view/DialogCita.java` | `buscar(String dni)` / `buscar(int id)`; `buscar(LocalDate, LocalDate)` / `buscar(LocalDate, LocalDate, EstadoCita)`; tres constructores de `DialogCita`. |
| 2 | **Asociación** | `Cita` → `Paciente`, `Cita` → `Medico`, `Medico` → `Especialidad` | `model/Cita.java`, `model/Medico.java`, `dao/CitaDAO.java` | La cita guarda una referencia a su paciente y a su médico; cada uno existe por su cuenta. |
| 2 | **Agregación** | `Paciente` (List&lt;Cita&gt;) | `model/Paciente.java`, `service/PacienteService.java` | `agregarCita(...)`: el paciente agrupa sus citas, pero las citas no dependen del objeto paciente. |
| 2 | **Composición** | `Paciente` ◆— `HistoriaClinica` | `model/HistoriaClinica.java`, `model/Paciente.java`, `dao/PacienteDAO.java`, `dao/HistoriaClinicaDAO.java` | El constructor de `HistoriaClinica` es de paquete: solo `paciente.abrirHistoria(...)` la crea. Al eliminar el paciente se elimina su historia en la misma transacción. |
| 2 | **Abstracción** | `Persona`, `DAO`, `DAOBase`, `Recargable` | ver tema 6 | Cada clase expone *qué* hace y oculta *cómo*: las vistas no ven SQL. |
| 3 | **Dependencia** (línea punteada en UML) | `CitaService` ⇢ `ValidadorCita`; paneles ⇢ servicios | `service/CitaService.java`, `service/ValidadorCita.java`, `view/Recargable.java` | `ValidadorCita` solo aparece como variable local (`registrar`) y como parámetro (`revisarReprogramacion`), nunca como atributo. Ver `docs/uml/diagrama_capas.png`. |
| 4 | **Jerarquía, generalización y especialización** | `Persona` → `Paciente`, `Medico` | `model/Persona.java`, `model/Paciente.java`, `model/Medico.java` | Lo común (nombres, teléfono) está en `Persona`; cada subclase agrega lo suyo. |
| 4 | **Miembros protected** | `Persona` (`dni`, `nombres`, `apellidos`, `telefono`) | `model/Persona.java` | `Paciente.getResumen()` y `Medico.imprimir()` usan esos campos directamente. |
| 4 | Más jerarquías | `DAOBase` → 8 DAO; `JPanel` → 10 paneles diseñados en NetBeans (Design); `JDialog` → 6 diálogos; `Tarjeta` → `TarjetaIndicador`, `TarjetaMedico` | `dao/`, `view/`, `view/components/` | Herencia usada en todas las capas. |
| 5 | **Herencia simple y de operaciones** | `Paciente`, `Medico`, DAOs | `model/Persona.java`, `dao/DAOBase.java` | `getNombreCompleto()` e `getIniciales()` se heredan; los DAO heredan `consultarLista()` y `buscarPorId()`. |
| 5 | **Upcasting** | `PanelService`, `MainFrame` | `service/PanelService.java`, `view/MainFrame.java` | `Persona persona = paciente;` en `List<Persona>`; los 10 paneles guardados como `Recargable` en un `Map<String, Recargable>`. |
| 5 | **Downcasting seguro** | `PanelService`, `PanelGeneral` | `service/PanelService.java`, `view/PanelGeneral.java` | `if (persona instanceof Paciente paciente)` y `Medico medico = (Medico) persona;` en la búsqueda global del Panel general. |
| 5 | **Herencia múltiple (con interfaces)** | `Paciente implements Buscable, Exportable`; `Medico implements Buscable, Exportable, Imprimible` | `model/Paciente.java`, `model/Medico.java` | Una clase hereda de una sola clase pero implementa varias interfaces. |
| 6 | **Clases y métodos abstractos** | `Persona` (`getTipo`, `getResumen`, `getDocumento`), `DAOBase` (`mapear`, `consultaBase`), `Recargable` (interfaz con `recargar()`; las clases abstractas son `Persona` y `DAOBase`) | `model/Persona.java`, `dao/DAOBase.java`, `view/Recargable.java` | No se pueden instanciar; obligan a las subclases a implementar los métodos. |
| 7 | **Interfaces** | `Entidad`, `Buscable`, `Exportable`, `Imprimible`, `DAO<T,ID>` | `model/*.java`, `dao/DAO.java` | Métodos `default` (`Entidad.esNueva`, `DAO.guardar`, `Imprimible.encabezadoFicha`) y `static` (`Exportable.exportar`). Uso real: botones **Exportar CSV** (Pacientes, Médicos) y **Ficha → Imprimir** (Médicos). |
| 8 | **Colecciones: List** | casi todas | `service/*.java`, `view/*.java` | Listas de pacientes, citas y barras del gráfico. |
| 8 | **Colecciones: Set** | `PacienteService.dnisRegistrados`, `MedicoService.resumen()`, `PacienteDAO.listarDnis()` | `service/PacienteService.java`, `service/MedicoService.java` | `add`, `contains` (DNI duplicado), `remove`, `clear`, `size`. |
| 8 | **Colecciones: Map** | `MedicoService` (`Map<Integer, Medico>`), `Repositorio`, `PanelDAO.citasPorEstado`, `MainFrame.paneles`, `Filtros.contarPor` | `service/MedicoService.java`, `service/Repositorio.java`, `dao/PanelDAO.java`, `view/MainFrame.java` | `put`, `get`, `remove`, `containsKey`, `size`, `isEmpty`, `clear`, `merge`. |
| 9 | **Iterator** (recorrer y eliminar) | `PacienteService.buscar()` | `service/PacienteService.java` | `it.hasNext()`, `it.next()`, `it.remove()` en la búsqueda en vivo. |
| 9 | **ListIterator** | `CitaService.ultimasAtendidasConIterador()` | `service/CitaService.java` | Recorre hacia atrás con `hasPrevious()` / `previous()`. |
| 9 | **Sequenced collections (Java 21)** | `Paciente.getUltimaCita()` / `getPrimeraCita()`, `CitaService.ultimasAtendidas()`, `PanelPacientes`, `SQL.uno()` | `model/Paciente.java`, `service/CitaService.java`, `view/PanelPacientes.java` | `getLast()`, `getFirst()` y `reversed()` ("Últimas citas atendidas" y la lista de citas de la ficha). |
| 10 | **Interfaz genérica con restricción** | `DAO<T extends Entidad, ID>` | `dao/DAO.java` | Solo acepta entidades. |
| 10 | **Clase genérica con restricción** | `Repositorio<T extends Entidad>`, `DAOBase<T extends Entidad>` | `service/Repositorio.java`, `dao/DAOBase.java` | Caché en memoria de cualquier entidad. |
| 10 | **Métodos genéricos estáticos** | `Filtros.filtrar`, `Filtros.buscar(<T extends Buscable>)`, `Filtros.contarPor`, `Exportable.exportar`, `TareaFondo.ejecutar`, `SQL.lista` | `service/Filtros.java`, `model/Exportable.java`, `util/TareaFondo.java`, `dao/SQL.java` | Comodines `? extends T` y `? super T`. |
| 11 | **Clases persistentes y BD (JDBC, patrón DAO)** | `Conexion`, `SQL`, `DAOBase` y los DAO | `util/Conexion.java`, `dao/*.java` | `PreparedStatement` en todas las consultas, `try-with-resources`, transacciones con `commit`/`rollback` (`PacienteDAO.insertar/eliminar`, `ConsultaDAO.registrarAtencion`), conexión configurada en un solo lugar (`config.properties`). |
| 11 | **Record classes** | `ResumenIngresos`, `CitaVista`, `IndicadoresPanel`, `ConteoEspecialidad`, `DatosPanel`, `DetalleCita`, y records internos (`ResumenPacientes`, `ResumenCitas`, `GraficoBarras.Barra`…) | `model/*.java`, `service/*.java` | Objetos de solo lectura; `CitaVista.desde(cita)` es un método de fábrica dentro de un record. |

## Lo que se agregó en la versión 2 (módulos nuevos e inicio de sesión)

| Tema | Clase(s) | Archivo(s) | Qué mostrar |
|------|----------|------------|-------------|
| **Composición** | `Receta` ◆— `DetalleReceta` | `model/Receta.java`, `model/DetalleReceta.java`, `dao/RecetaDAO.java` | Los detalles se agregan con `receta.agregarDetalle(...)`; al eliminar la receta se eliminan sus detalles en la misma transacción. |
| **Asociación** | `DetalleReceta` → `Medicamento` | `model/DetalleReceta.java` | Cada línea de la receta apunta a un medicamento del catálogo. |
| **Herencia múltiple con interfaces** | `Receta implements Entidad, Buscable, Imprimible` | `model/Receta.java` | Botón **Imprimir** del panel Recetas (`imprimir()`) y búsqueda (`coincideCon`). |
| **Enum con comportamiento** | `RolUsuario` | `model/RolUsuario.java` | Cada rol sabe qué módulos puede ver (`puedeVer`). |
| **Encapsulamiento y seguridad** | `Seguridad`, `Sesion`, `UsuarioService` | `util/Seguridad.java`, `util/Sesion.java`, `service/UsuarioService.java` | Clave cifrada con SHA-256, comparación segura, contador de intentos privado. |
| **Herencia (DAO)** | `MedicamentoDAO`, `RecetaDAO` extienden `DAOBase<T>` | `dao/MedicamentoDAO.java`, `dao/RecetaDAO.java` | Solo implementan `mapear`, `consultaBase` y su SQL. |
| **Clase genérica con restricción** | `Repositorio<Medicamento>` | `service/MedicamentoService.java` | Caché en memoria para la búsqueda en vivo. |
| **Métodos genéricos** | `Filtros.filtrar`, `Filtros.buscar`, `Filtros.contarPor`, `UI.elegir<T>` | `service/*.java`, `view/UI.java` | Grupo sanguíneo más común (`contarPor`), elegir una cita o consulta de una lista. |
| **Colecciones** | `Set<Integer>` de citas con pago, `Map<String, Double>` por método, `LinkedHashMap` por estado | `service/PagoService.java` | `add`, `contains`, `merge`. |
| **Sequenced collections** | `citas.reversed()` | `service/PagoService.java` | Las citas más recientes primero en **Registrar pago**. |
| **Records** | `ConsultaVista`, `PagoVista`, `EspecialidadResumen` y los `Resumen...` de cada servicio | `model/*.java`, `service/*.java` | Filas de solo lectura para tablas e indicadores. |
| **Dependencia** | Paneles → servicios → DAO | `view/Panel*.java` | Cada panel solo usa su servicio. |
| **Polimorfismo** | `Map<String, Recargable>` con los 10 paneles | `view/MainFrame.java` | `panel.recargar()` sin saber qué panel es. |


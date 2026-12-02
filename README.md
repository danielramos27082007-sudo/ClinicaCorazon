# Clínica Corazón: sistema de escritorio (Java Swing + SQL Server)

Aplicación de escritorio para la **Clínica Corazón**, hecha con Java 21, Swing, JDBC y SQL Server.
Tiene **inicio de sesión con roles** y **10 módulos** conectados a la base de datos **ClinicaCorazon**:
Panel general, Citas, Pacientes, Médicos, Historias clínicas, Consultas, Recetas, Medicamentos, Pagos y Especialidades.
Todas las pantallas están hechas con el diseñador de NetBeans (archivos `.form`, pestaña **Design**).

---

## 1. Requisitos

| Programa | Versión |
|---|---|
| JDK | **21** (usa `getFirst`, `getLast` y `reversed` de Java 21) |
| NetBeans | 20 o superior (trae Maven incluido) |
| SQL Server | 2019 / 2022 / Express, con SQL Server Management Studio (SSMS) |
| Internet | Solo la primera vez, para que Maven descargue `mssql-jdbc` y `flatlaf` |

> Si tu JDK es 17, cambia `21` por `17` en el `pom.xml` (dos lugares). En ese caso borra los métodos
> que usan `getFirst()`, `getLast()` y `reversed()`, o reemplázalos por la versión con `ListIterator`,
> que ya está en `CitaService.ultimasAtendidasConIterador(...)`.

## 2. Preparar la base de datos (SSMS)

1. Abre **SSMS** y conéctate a tu servidor.
2. Abre y ejecuta `sql/ClinicaCorazon.sql` (crea la base de datos y las tablas).
3. Abre y ejecuta `sql/RegitrosClinica.sql` (inserta los datos de ejemplo).
4. Abre y ejecuta `sql/Usuarios.sql` (crea la tabla `Usuario` para el inicio de sesión con 3 usuarios de prueba).
   Se puede ejecutar más de una vez: no duplica nada.

**La primera vez, activa también:**

- **Autenticación de SQL Server**: clic derecho en el servidor > Propiedades > Seguridad > *Modo de autenticación de SQL Server y de Windows*. Luego reinicia el servicio.
- **Usuario `sa`**: Seguridad > Inicios de sesión > `sa` > ponle una contraseña y en *Estado* elige *Habilitado*.
- **TCP/IP**: *SQL Server Configuration Manager* > Configuración de red de SQL Server > Protocolos > **TCP/IP = Habilitado**. En Direcciones IP > IPAll, pon *Puerto TCP = 1433*. Reinicia el servicio SQL Server.

## 3. Configurar la conexión (único lugar)

Edita `src/main/resources/config.properties` (en NetBeans aparece en *Other Sources*):

```properties
url=jdbc:sqlserver://localhost:1433;databaseName=ClinicaCorazon;encrypt=true;trustServerCertificate=true;loginTimeout=5
usuario=sa
clave=TU_CLAVE_AQUI
```

- Con **SQL Server Express** (instancia con nombre) usa:
  `url=jdbc:sqlserver://localhost\\SQLEXPRESS;databaseName=ClinicaCorazon;encrypt=true;trustServerCertificate=true`
  y activa el servicio **SQL Server Browser**.
- Si al iniciar sale un mensaje de error, este dice exactamente qué revisar: clave, TCP/IP o si la base no existe.

## 4. Abrir y ejecutar en NetBeans

1. Descomprime el ZIP.
2. NetBeans > **File > Open Project** > elige la carpeta `ClinicaCorazon` (tiene el ícono de Maven).
3. Clic derecho en el proyecto > **Build** (descarga las dependencias la primera vez).
4. Botón **Run Project** (F6). La clase principal es `com.clinica.Main`.

Al compilar también se genera `target/ClinicaCorazon-1.0-jar-with-dependencies.jar`, que se abre con doble clic.
Para usarlo en otra PC, pon un `config.properties` en la misma carpeta del `.jar`; ese archivo tiene prioridad.

## 4b. Diseñador visual de NetBeans (pestaña Design)

Los 10 paneles, la ventana de inicio de sesión, la ventana principal y los 6 diálogos están hechos con el **GUI Builder**: cada clase de
`view/` tiene su archivo `.form` (LoginFrame, MainFrame, PanelGeneral, PanelCitas, PanelPacientes, PanelMedicos,
PanelHistorias, PanelConsultas, PanelRecetas, PanelMedicamentos, PanelPagos, PanelEspecialidades,
DialogPaciente, DialogMedico, DialogCita, DialogConsulta, DialogDetalleReceta, DialogPago).

1. Antes de abrirlos: clic derecho en el proyecto > **Clean and Build**.
2. Abre cualquier clase de `view/` y pulsa la pestaña **Design**; ahí arrastras, mueves y cambias propiedades.
3. No edites el código gris `initComponents()`; la lógica está fuera de esas zonas.
4. `MainFrame` muestra en Design el menú lateral y un área central vacía: los 10 paneles se insertan al ejecutar (CardLayout).
5. Si algún `.form` no abre, envíame la captura del error.


## Inicio de sesión y roles

| Usuario | Contraseña | Rol | Módulos que puede abrir |
|---|---|---|---|
| `admin` | `admin123` | Administrador | Todos |
| `recepcion` | `recepcion123` | Recepción | Panel, Citas, Pacientes, Médicos, Pagos, Especialidades |
| `medico` | `medico123` | Médico | Panel, Citas, Pacientes, Médicos, Historias, Consultas, Recetas, Medicamentos |

- Las contraseñas se guardan cifradas con **SHA-256** (columna `ClaveHash`), nunca en texto plano.
- Después de **3 intentos fallidos** el inicio de sesión se bloquea 30 segundos.
- Los módulos que el rol no puede abrir aparecen en gris en el menú. Abajo del menú está **Cerrar sesión**.
- Para crear otro usuario, calcula su clave con `Seguridad.hash(usuario, clave)` e insértalo en la tabla `Usuario`.

## 5. Estructura

```
com.clinica
├── Main.java                 punto de entrada
├── model/                    entidades, interfaces, enum y records
├── dao/                      JDBC: DAO<T,ID>, DAOBase<T>, un DAO por tabla, SQL (ayudas)
├── service/                  reglas de negocio, validaciones, colecciones y genéricos
├── util/                     Conexion, Validaciones, Estilos (colores), Fechas, TareaFondo
└── view/                     LoginFrame, MainFrame, 10 paneles, 6 diálogos
    └── components/           tarjetas, tabla, botones, gráfico, menú lateral... (reutilizables)
```

## 6. Documentos

- `docs/TEMAS_POO.md`: tabla **Tema → clases y archivos** para la exposición.
- `docs/PANELES.md`: qué hace cada panel, con capturas.
- `docs/uml/`: diagrama de clases en **PlantUML** (`diagrama_clases.puml`) y en imagen
  (`diagrama_modelo.png`, `diagrama_capas.png`).

## 7. Reglas que valida la aplicación

- Historia clínica: una por paciente; se abre desde **+ Abrir historia** para los pacientes que aún no tienen.
- Consulta: el diagnóstico es obligatorio; una consulta nueva solo se registra desde una cita Pendiente de hoy o de días pasados.
- Receta: una por consulta; no se repite el mismo medicamento en una receta; la dosis es obligatoria.
- Medicamento: precio y stock ≥ 0, sin duplicar nombre + presentación, no se elimina si aparece en una receta.
- Pago: monto > 0, una cita no puede tener dos pagos activos; solo se cobra un pago Pendiente; un pago se puede anular.
- Especialidad: nombre único; no se elimina si tiene médicos.

- Paciente: DNI de 8 dígitos y no repetido, nombres y apellidos obligatorios, teléfono numérico,
  fecha válida y no futura, sexo M o F. **No se elimina si tiene citas.** Al eliminarlo se borra también su historia clínica.
- Médico: CMP único, correo con formato válido, especialidad obligatoria. **No se elimina si tiene citas.**
- Cita: el médico no puede tener otra cita a la misma fecha y hora, la fecha no puede estar en el pasado
  y el horario es de 07:00 a 20:00. **No se modifica una cita Atendida o Cancelada.**
- Iniciar consulta: solo para citas Pendientes de hoy o de días pasados. Guarda la consulta y marca la cita
  como **Atendida** en una sola transacción.
- Las citas Pendientes cuya fecha ya pasó se muestran como **Vencida**. Se pueden atender, reprogramar o cancelar.

package com.clinica.model;

public class Medico extends Persona implements Buscable, Exportable, Imprimible {
    private Integer id;
    private String cmp;
    private String correo;
    private Especialidad especialidad;
    private int cantidadCitas;

    public Medico() {
        super();
    }

    public Medico(String nombres, String apellidos, String cmp, String telefono, String correo,
            Especialidad especialidad) {
        super(nombres, apellidos, telefono);
        setCmp(cmp);
        setCorreo(correo);
        setEspecialidad(especialidad);
    }

    public Medico(Integer id, String nombres, String apellidos, String cmp, String telefono, String correo,
            Especialidad especialidad, int cantidadCitas) {
        this(nombres, apellidos, cmp, telefono, correo, especialidad);
        this.id = id;
        this.cantidadCitas = cantidadCitas;
    }

    @Override
    public String getTipo() {
        return "Medico";
    }

    @Override
    public String getResumen() {
        return "Medico · " + cmp + " · Dr(a). " + getNombreCompleto()
                + (especialidad != null ? " · " + especialidad.getNombre() : "");
    }

    @Override
    public String getDocumento() {
        return cmp;
    }

    public String getNombreConTitulo() {
        return "Dr(a). " + getNombreCorto();
    }

    @Override
    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        return Buscable.contieneIgnorandoMayusculas(getNombreCompleto(), texto)
                || Buscable.contieneIgnorandoMayusculas(cmp, texto);
    }

    @Override
    public String getCabeceraCSV() {
        return "IdMedico,Nombres,Apellidos,CMP,Telefono,Correo,Especialidad,Citas";
    }

    @Override
    public String aCSV() {
        return String.join(",",
                Exportable.csv(id), Exportable.csv(nombres), Exportable.csv(apellidos), Exportable.csv(cmp),
                Exportable.csv(telefono), Exportable.csv(correo),
                Exportable.csv(especialidad == null ? "" : especialidad.getNombre()),
                Exportable.csv(cantidadCitas));
    }

    @Override
    public String imprimir() {
        String n = System.lineSeparator();
        return encabezadoFicha()
                + "FICHA DEL MEDICO" + n + n
                + "Nombre       : Dr(a). " + getNombreCompleto() + n
                + "Especialidad : " + (especialidad == null ? "-" : especialidad.getNombre()) + n
                + "CMP          : " + cmp + n
                + "Telefono     : " + (telefono == null ? "-" : telefono) + n
                + "Correo       : " + (correo == null ? "-" : correo) + n
                + "Citas        : " + cantidadCitas + n;
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public String getCmp() {
        return cmp;
    }

    public final void setCmp(String cmp) {
        if (cmp == null || cmp.isBlank()) {
            throw new IllegalArgumentException("El CMP es obligatorio.");
        }
        this.cmp = cmp.trim().toUpperCase();
    }

    public String getCorreo() {
        return correo;
    }

    public final void setCorreo(String correo) {
        if (correo != null && !correo.isBlank()
                && !correo.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("El correo no tiene un formato valido.");
        }
        this.correo = (correo == null || correo.isBlank()) ? null : correo.trim().toLowerCase();
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public final void setEspecialidad(Especialidad especialidad) {
        if (especialidad == null) {
            throw new IllegalArgumentException("La especialidad es obligatoria.");
        }
        this.especialidad = especialidad;
    }

    public int getCantidadCitas() {
        return cantidadCitas;
    }

    public void setCantidadCitas(int cantidadCitas) {
        this.cantidadCitas = Math.max(0, cantidadCitas);
    }

    @Override
    public String toString() {
        return "Dr(a). " + getNombreCompleto();
    }
}

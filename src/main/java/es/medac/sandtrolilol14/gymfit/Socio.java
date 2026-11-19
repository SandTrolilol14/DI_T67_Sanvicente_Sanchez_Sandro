package es.medac.sandtrolilol14.gymfit;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Socio {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String nombre;
    private final String apellido1;
    private final String apellido2;
    private final LocalDate fechaNacimiento;
    private final String sexo;
    private final String provincia;
    private final String cuota;
    private final List<String> clases;
    private final String iban;

    public Socio(String nombre, String apellido1, String apellido2, LocalDate fechaNacimiento,
                 String sexo, String provincia, String cuota, List<String> clases, String iban) {
        this.nombre = nombre;
        this.apellido1 = apellido1;
        this.apellido2 = apellido2;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.provincia = provincia;
        this.cuota = cuota;
        this.clases = List.copyOf(clases);
        this.iban = iban;
    }

    public String getNombre() { return nombre; }
    public String getApellido1() { return apellido1; }
    public String getApellido2() { return apellido2; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getSexo() { return sexo; }
    public String getProvincia() { return provincia; }
    public String getCuota() { return cuota; }
    public List<String> getClases() { return clases; }
    public String getIban() { return iban; }

    public String getApellidos() {
        return (apellido1 + " " + apellido2).trim();
    }

    public String getFechaTexto() {
        return fechaNacimiento.format(FORMATO);
    }

    public String getClasesTexto() {
        return clases.isEmpty() ? "—" : String.join(", ", clases);
    }

    public String getNombreCompleto() {
        return nombre + " " + getApellidos();
    }
}

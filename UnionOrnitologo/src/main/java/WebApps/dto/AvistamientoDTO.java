package WebApps.dto;

public class AvistamientoDTO {

    private Integer id;
    private String voluntario;
    private String fecha;
    private String ave;
    private String comuna;
    private String lugar;
    private String descripcion;
    private String nota; // "-" si no tiene notas o promedio formateado (ej. "5.5")
    private Double promedio;
    private long totalNotas;

    public AvistamientoDTO() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getVoluntario() {
        return voluntario;
    }

    public void setVoluntario(String voluntario) {
        this.voluntario = voluntario;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getAve() {
        return ave;
    }

    public void setAve(String ave) {
        this.ave = ave;
    }

    public String getComuna() {
        return comuna;
    }

    public void setComuna(String comuna) {
        this.comuna = comuna;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getNota() {
        return nota;
    }

    public void setNota(String nota) {
        this.nota = nota;
    }

    public Double getPromedio() {
        return promedio;
    }

    public void setPromedio(Double promedio) {
        this.promedio = promedio;
    }

    public long getTotalNotas() {
        return totalNotas;
    }

    public void setTotalNotas(long totalNotas) {
        this.totalNotas = totalNotas;
    }
}

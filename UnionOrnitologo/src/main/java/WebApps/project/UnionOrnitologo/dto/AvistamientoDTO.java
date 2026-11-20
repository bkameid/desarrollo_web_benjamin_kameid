package WebApps.project.UnionOrnitologo.dto;

public class AvistamientoDTO {

    private Integer id;
    private String voluntario;
    private String fecha; // Día del avistamiento, e.g. "30-09-2026"
    private String ave;
    private String comuna;
    private String lugar;
    private String descripcion;
    private String rutaArchivo;
    private Double notaPromedio;
    private String promedioTexto; // "-" si no tiene notas, o ej. "5.5"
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

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public Double getNotaPromedio() {
        return notaPromedio;
    }

    public void setNotaPromedio(Double notaPromedio) {
        this.notaPromedio = notaPromedio;
    }

    public String getPromedioTexto() {
        return promedioTexto;
    }

    public void setPromedioTexto(String promedioTexto) {
        this.promedioTexto = promedioTexto;
    }

    public long getTotalNotas() {
        return totalNotas;
    }

    public void setTotalNotas(long totalNotas) {
        this.totalNotas = totalNotas;
    }
}

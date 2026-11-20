package WebApps.project.UnionOrnitologo.dto;

public class NotaResponseDTO {

    private boolean success;
    private String message;
    private Integer avistamientoId;
    private Integer notaAgregada;
    private Double notaPromedio;
    private String promedioTexto;
    private long totalNotas;

    public NotaResponseDTO() {}

    public NotaResponseDTO(boolean success, String message, Integer avistamientoId, Integer notaAgregada, Double notaPromedio, String promedioTexto, long totalNotas) {
        this.success = success;
        this.message = message;
        this.avistamientoId = avistamientoId;
        this.notaAgregada = notaAgregada;
        this.notaPromedio = notaPromedio;
        this.promedioTexto = promedioTexto;
        this.totalNotas = totalNotas;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getAvistamientoId() {
        return avistamientoId;
    }

    public void setAvistamientoId(Integer avistamientoId) {
        this.avistamientoId = avistamientoId;
    }

    public Integer getNotaAgregada() {
        return notaAgregada;
    }

    public void setNotaAgregada(Integer notaAgregada) {
        this.notaAgregada = notaAgregada;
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

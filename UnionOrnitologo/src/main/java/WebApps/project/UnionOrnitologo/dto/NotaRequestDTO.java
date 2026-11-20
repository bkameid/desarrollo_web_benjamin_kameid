package WebApps.project.UnionOrnitologo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class NotaRequestDTO {

    @NotNull(message = "La nota es requerida.")
    @Min(value = 1, message = "La nota mínima debe ser 1.")
    @Max(value = 7, message = "La nota máxima debe ser 7.")
    private Integer nota;

    public NotaRequestDTO() {}

    public NotaRequestDTO(Integer nota) {
        this.nota = nota;
    }

    public Integer getNota() {
        return nota;
    }

    public void setNota(Integer nota) {
        this.nota = nota;
    }
}

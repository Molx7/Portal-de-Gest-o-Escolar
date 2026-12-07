package com.escola.dto;

import jakarta.validation.constraints.NotBlank;

public class DecisaoDto {
    @NotBlank(message = "O status da decisao e obrigatorio (APROVADO ou REPROVADO)")
    private String status; // "APROVADO", "REPROVADO", "APROVADA", "REPROVADA"

    private String justificativa;

    public DecisaoDto() {}
    public DecisaoDto(String status, String justificativa) {
        this.status = status;
        this.justificativa = justificativa;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
}

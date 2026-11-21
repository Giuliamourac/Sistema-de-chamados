package com.sabesp.chamados.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "Saq")
public class Saq {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_saq")
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(name = "cd_tipo_saq", nullable = false, length = 30)
    private TipoSaq tipo;

    @Column(name = "nm_email", nullable = false, length = 150)
    private String email;

    @Column(name = "ds_saq", nullable = false, length = 2000)
    private String detalhe;

    @Column(name = "dt_abertura", nullable = false)
    private LocalDateTime dataAbertura;

    @Enumerated(EnumType.STRING)
    @Column(name = "cd_status", nullable = false, length = 20)
    private StatusSaq status = StatusSaq.ABERTO;

    @Column(name = "ds_resposta", length = 2000)
    private String resposta;

    @Column(name = "dt_resposta")
    private LocalDateTime dataResposta;

    @PrePersist
    void aoCriar() {
        if (dataAbertura == null) {
            dataAbertura = LocalDateTime.now();   // data de abertura coletada aqui
        }
    }

    public void responder(String texto) {
        this.resposta = texto;
        this.dataResposta = LocalDateTime.now();
        this.status = StatusSaq.RESPONDIDO;
    }

    // ----- auxiliar das telas -----
    public String getTipoDescricao() { return tipo.getRotulo(); }

    public long getDiasEmAberto() {
        LocalDateTime fim = dataResposta != null ? dataResposta : LocalDateTime.now();
        return ChronoUnit.DAYS.between(dataAbertura, fim);
    }

    public String getTempoAbertoRotulo() {
        long dias = getDiasEmAberto();
        if (status == StatusSaq.RESPONDIDO) {
            return dias == 0 ? "Respondido no mesmo dia" : "Respondido em " + dias + (dias == 1 ? " dia" : " dias");
        }
        if (dias == 0) return "Aberto hoje";
        return "Aberto há " + dias + (dias == 1 ? " dia" : " dias");
    }

    // ----- getters e setters -----
    public Integer getId() { return id; }
    public TipoSaq getTipo() { return tipo; }
    public void setTipo(TipoSaq tipo) { this.tipo = tipo; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDetalhe() { return detalhe; }
    public void setDetalhe(String detalhe) { this.detalhe = detalhe; }
    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public StatusSaq getStatus() { return status; }
    public String getResposta() { return resposta; }
    public LocalDateTime getDataResposta() { return dataResposta; }
    public void setDataAbertura(LocalDateTime dataAbertura) { this.dataAbertura = dataAbertura; }
}

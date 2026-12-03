package com.familia.listadetarefas.adapter.out.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "tarefas_parametros_historico")
public class TaskTemplateParameterHistoryEntity {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tarefa_modelo_id", nullable = false)
    private TaskTemplateEntity taskTemplate;

    @Column(nullable = false)
    private Integer versao;

    @Column(name = "titulo_anterior", length = 150)
    private String tituloAnterior;

    @Column(name = "titulo_novo", length = 150)
    private String tituloNovo;

    @Column(name = "descricao_anterior", columnDefinition = "text")
    private String descricaoAnterior;

    @Column(name = "descricao_nova", columnDefinition = "text")
    private String descricaoNova;

    @Column(name = "pontos_anteriores")
    private Integer pontosAnteriores;

    @Column(name = "pontos_novos")
    private Integer pontosNovos;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alterado_por")
    private UserEntity alteradoPor;

    @Column(name = "motivo_alteracao", columnDefinition = "text")
    private String motivoAlteracao;

    @Column(name = "data_alteracao", nullable = false)
    private OffsetDateTime dataAlteracao = OffsetDateTime.now();

    @PrePersist
    public void prePersist() {
        if (dataAlteracao == null) dataAlteracao = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public TaskTemplateEntity getTaskTemplate() { return taskTemplate; }
    public Integer getVersao() { return versao; }
    public String getTituloAnterior() { return tituloAnterior; }
    public String getTituloNovo() { return tituloNovo; }
    public String getDescricaoAnterior() { return descricaoAnterior; }
    public String getDescricaoNova() { return descricaoNova; }
    public Integer getPontosAnteriores() { return pontosAnteriores; }
    public Integer getPontosNovos() { return pontosNovos; }
    public UserEntity getAlteradoPor() { return alteradoPor; }
    public String getMotivoAlteracao() { return motivoAlteracao; }
    public OffsetDateTime getDataAlteracao() { return dataAlteracao; }
}

package com.familia.listadetarefas.adapter.out.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import com.familia.listadetarefas.domain.model.enums.RecurrenceFrequency;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "task_templates")
public class TaskTemplateEntity {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "family_id", nullable = false)
    private FamilyEntity family;

    @Column(name = "titulo_padrao", nullable = false, length = 150)
    private String tituloPadrao;

    @Column(name = "descricao_padrao", columnDefinition = "text")
    private String descricaoPadrao;

    @Column(length = 50)
    private String categoria;

    @Column(length = 50)
    private String codigo;

    @Column(name = "pontos_padrao", nullable = false)
    private Integer pontosPadrao;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @Column(name = "recurrence_enabled", nullable = false)
    private boolean recurrenceEnabled;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_frequency", length = 20)
    private RecurrenceFrequency recurrenceFrequency;

    @Column(name = "recurrence_days_of_week", length = 100)
    private String recurrenceDaysOfWeek;

    @Column(name = "recurrence_time")
    private LocalTime recurrenceTime;

    @Column(name = "recurrence_start_date")
    private LocalDate recurrenceStartDate;

    @Column(name = "recurrence_end_date")
    private LocalDate recurrenceEndDate;

    @Column(name = "recurrence_assigned_to_ids", columnDefinition = "text")
    private String recurrenceAssignedToIds;

    @PrePersist
    public void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public FamilyEntity getFamily() {
        return family;
    }

    public void setFamily(FamilyEntity family) {
        this.family = family;
    }

    public String getTituloPadrao() {
        return tituloPadrao;
    }

    public void setTituloPadrao(String tituloPadrao) {
        this.tituloPadrao = tituloPadrao;
    }

    public String getDescricaoPadrao() {
        return descricaoPadrao;
    }

    public void setDescricaoPadrao(String descricaoPadrao) {
        this.descricaoPadrao = descricaoPadrao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Integer getPontosPadrao() {
        return pontosPadrao;
    }

    public void setPontosPadrao(Integer pontosPadrao) {
        this.pontosPadrao = pontosPadrao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isRecurrenceEnabled() { return recurrenceEnabled; }
    public void setRecurrenceEnabled(boolean recurrenceEnabled) { this.recurrenceEnabled = recurrenceEnabled; }
    public RecurrenceFrequency getRecurrenceFrequency() { return recurrenceFrequency; }
    public void setRecurrenceFrequency(RecurrenceFrequency recurrenceFrequency) { this.recurrenceFrequency = recurrenceFrequency; }
    public String getRecurrenceDaysOfWeek() { return recurrenceDaysOfWeek; }
    public void setRecurrenceDaysOfWeek(String recurrenceDaysOfWeek) { this.recurrenceDaysOfWeek = recurrenceDaysOfWeek; }
    public LocalTime getRecurrenceTime() { return recurrenceTime; }
    public void setRecurrenceTime(LocalTime recurrenceTime) { this.recurrenceTime = recurrenceTime; }
    public LocalDate getRecurrenceStartDate() { return recurrenceStartDate; }
    public void setRecurrenceStartDate(LocalDate recurrenceStartDate) { this.recurrenceStartDate = recurrenceStartDate; }
    public LocalDate getRecurrenceEndDate() { return recurrenceEndDate; }
    public void setRecurrenceEndDate(LocalDate recurrenceEndDate) { this.recurrenceEndDate = recurrenceEndDate; }
    public String getRecurrenceAssignedToIds() { return recurrenceAssignedToIds; }
    public void setRecurrenceAssignedToIds(String recurrenceAssignedToIds) { this.recurrenceAssignedToIds = recurrenceAssignedToIds; }
}

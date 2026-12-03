package com.familia.listadetarefas.domain.model;

import com.familia.listadetarefas.domain.model.enums.RecurrenceFrequency;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TaskRecurrence {
    private boolean enabled;
    private RecurrenceFrequency frequency;
    private List<DayOfWeek> daysOfWeek = new ArrayList<>();
    private LocalTime time;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<UUID> assignedToIds = new ArrayList<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public RecurrenceFrequency getFrequency() {
        return frequency;
    }

    public void setFrequency(RecurrenceFrequency frequency) {
        this.frequency = frequency;
    }

    public List<DayOfWeek> getDaysOfWeek() {
        return daysOfWeek;
    }

    public void setDaysOfWeek(List<DayOfWeek> daysOfWeek) {
        this.daysOfWeek = daysOfWeek == null ? new ArrayList<>() : new ArrayList<>(daysOfWeek);
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public List<UUID> getAssignedToIds() {
        return assignedToIds;
    }

    public void setAssignedToIds(List<UUID> assignedToIds) {
        this.assignedToIds = assignedToIds == null ? new ArrayList<>() : new ArrayList<>(assignedToIds);
    }
}

package com.github.not.n0w.islab3.service;

import com.github.not.n0w.islab3.model.core.Discipline;
import com.github.not.n0w.islab3.model.core.LabWork;
import com.github.not.n0w.islab3.model.dto.DisciplineRequestDto;

import java.util.List;

public interface DisciplineService {
    Integer createDiscipline(DisciplineRequestDto discipline);
    void deleteDiscipline(Integer id);
    void updateDiscipline(DisciplineRequestDto discipline, Integer id);
    void loadDisciplines(List<DisciplineRequestDto> disciplines);

    List<LabWork> getRelatedLabWorks(Integer id);

    List<Discipline> getAllDisciplines();
    Discipline getDisciplineById(Integer id);
}

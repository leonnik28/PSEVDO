package com.db.bsuir.repository;

import com.db.bsuir.model.Conscript;
import com.db.bsuir.model.MedicalExamination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicalExaminationRepository extends JpaRepository<MedicalExamination, Long> {

    // Лаб 4.5: Призывники с медосмотром "Годен" (JOIN)
    @Query("SELECT c.firstName, c.lastName, m.examinationDate, m.result FROM MedicalExamination m JOIN m.conscript c WHERE m.result = 'Годен'")
    List<Object[]> findConscriptsWithFitResults();

    // Лаб 5.1: EXISTS (медосмотры в 2023)
    @Query("SELECT c FROM Conscript c WHERE EXISTS (SELECT 1 FROM MedicalExamination m WHERE m.conscript = c AND YEAR(m.examinationDate) = 2023)")
    List<Conscript> findConscriptsExaminedIn2023();
}
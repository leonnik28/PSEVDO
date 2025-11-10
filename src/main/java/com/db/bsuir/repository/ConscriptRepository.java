package com.db.bsuir.repository;

import com.db.bsuir.model.Conscript;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ConscriptRepository extends JpaRepository<Conscript, Long> {

    // Лаб 4.1: Негодные к службе (сортировка по фамилии)
    @Query("SELECT c FROM Conscript c WHERE c.healthStatus = 'Не годен' ORDER BY c.lastName")
    List<Conscript> findUnfitConscriptsSorted();

    // Лаб 4.2: Призывники с медосмотром "Годен" (LEFT JOIN)
    @Query("SELECT c.firstName, c.lastName, m.examinationDate FROM Conscript c LEFT JOIN MedicalExamination m ON c.id = m.conscript.id WHERE m.result = 'Годен'")
    List<Object[]> findConscriptsWithFitExamination();

    // Лаб 5.3: Получили повестку, но не прошли обучение (EXCEPT)
    @Query(nativeQuery = true, value = "SELECT c.* FROM military_schema.conscript c WHERE c.conscriptid IN (SELECT dn.conscriptid FROM military_schema.draftnotice dn EXCEPT SELECT t.conscriptid FROM military_schema.training t)")
    List<Conscript> findConscriptsWithNoticeButNoTraining();

    // Лаб 5.11: UNION (повестки + обучение)
    @Query(nativeQuery = true, value = "SELECT c.conscriptid, c.firstname, c.lastname FROM military_schema.conscript c WHERE c.conscriptid IN (SELECT dn.conscriptid FROM military_schema.draftnotice dn UNION SELECT t.conscriptid FROM military_schema.training t)")
    List<Object[]> findConscriptsInvolvedInProcesses();

    // Лаб 5.7: INTERSECT (повестки + обучение)
    @Query(nativeQuery = true, value = "SELECT c.* FROM military_schema.conscript c WHERE c.conscriptid IN (SELECT dn.conscriptid FROM military_schema.draftnotice dn INTERSECT SELECT t.conscriptid FROM military_schema.training t)")
    List<Conscript> findConscriptsWithNoticeAndTraining();
}
package com.db.bsuir.repository;

import com.db.bsuir.model.MilitaryService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MilitaryServiceRepository extends JpaRepository<MilitaryService, Long> {

    // Лаб 4.3: Военнослужащие в "Воинской части 4"
    @Query("SELECT c.firstName, c.lastName, ms.unitName FROM MilitaryService ms JOIN ms.conscript c WHERE ms.unitName = 'Воинская часть 4'")
    List<Object[]> findSoldiersInUnit4();

    // Лаб 4.4: Все воинские части (RIGHT JOIN)
    @Query("SELECT mu.unitName, ms.conscript.id FROM MilitaryUnit mu LEFT JOIN MilitaryService ms ON mu.unitName = ms.unitName")
    List<Object[]> findAllUnitsWithConscripts();

    // Лаб 5.4: Группировка + HAVING (>3 призывников)
    @Query("SELECT ms.unitName, COUNT(ms.conscript) FROM MilitaryService ms GROUP BY ms.unitName HAVING COUNT(ms.conscript) > 3")
    List<Object[]> findUnitsWithMoreThan3Conscripts();

    // Лаб 5.2: Подзапрос с AVG (части > среднего)
    @Query(nativeQuery = true, value = "SELECT unitname, COUNT(conscriptid) FROM military_schema.militaryservice GROUP BY unitname HAVING COUNT(conscriptid) > (SELECT AVG(cnt) FROM (SELECT COUNT(conscriptid) AS cnt FROM military_schema.militaryservice GROUP BY unitname) AS sub)")
    List<Object[]> findUnitsAboveAverage();

    // Лаб 5.10: SUM дней обучения
    @Query("SELECT ms.unitName, SUM(t.endDate - t.startDate) FROM MilitaryService ms JOIN Training t ON ms.conscript.id = t.conscript.id WHERE t.result = 'Завершено' GROUP BY ms.unitName")
    List<Object[]> calculateTotalTrainingDays();
}
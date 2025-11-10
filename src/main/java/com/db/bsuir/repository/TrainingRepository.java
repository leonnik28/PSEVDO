package com.db.bsuir.repository;

import com.db.bsuir.model.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingRepository extends JpaRepository<Training, Long> {

    // Лаб 4.10: Курсы 2023 года
    @Query("SELECT t.courseName, t.startDate, t.endDate FROM Training t WHERE t.result = 'Завершено' AND t.startDate >= {d'2023-01-01'} AND t.endDate <= {d'2023-12-31'}")
    List<Object[]> findCompletedCourses2023();

    // Лаб 4.11: Курсы с данными призывников и частей
    @Query("SELECT t.courseName, t.startDate, t.endDate, c.firstName, c.lastName, mu.unitName FROM Training t JOIN t.conscript c JOIN MilitaryService ms ON c.id = ms.conscript.id JOIN MilitaryUnit mu ON ms.unitName = mu.unitName WHERE t.result = 'Завершено' AND t.endDate BETWEEN {d '2023-01-01'} AND {d '2023-12-31'} ORDER BY t.endDate DESC")
    List<Object[]> findCoursesWithConscriptsAndUnits();

    @Query("SELECT ms.unitName, SUM(t.endDate - t.startDate) FROM MilitaryService ms JOIN Training t ON ms.conscript.id = t.conscript.id WHERE t.result = 'Завершено' GROUP BY ms.unitName HAVING SUM(t.endDate - t.startDate) > 0")
    List<Object[]> findUnitsWithPositiveTrainingDays();

    // Лаб 5.9: Двойной подзапрос
    @Query("SELECT mu.unitName, (SELECT COUNT(t) FROM Training t JOIN t.conscript c JOIN MilitaryService ms ON c.id = ms.conscript.id WHERE ms.unitName = mu.unitName AND t.result = 'Завершено') FROM MilitaryUnit mu")
    List<Object[]> countCompletedCoursesPerUnit();
}

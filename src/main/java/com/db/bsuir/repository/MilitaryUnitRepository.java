package com.db.bsuir.repository;

import com.db.bsuir.model.MilitaryUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MilitaryUnitRepository extends JpaRepository<MilitaryUnit, Long> {

    // Лаб 4.6: Воинские части (сортировка по типу)
    @Query("SELECT mu FROM MilitaryUnit mu ORDER BY mu.unitType")
    List<MilitaryUnit> findAllUnitsSortedByType();

    // Лаб 4.7: FULL JOIN (части + повестки)
    @Query(nativeQuery = true, value = "SELECT mu.unitname, dn.noticeid, dn.sendingdate FROM military_schema.militaryunit mu FULL JOIN military_schema.militaryservice ms ON mu.unitname = ms.unitname FULL JOIN military_schema.conscript c ON ms.conscriptid = c.conscriptid FULL JOIN military_schema.draftnotice dn ON c.conscriptid = dn.conscriptid")
    List<Object[]> findAllUnitsAndNotices();

    // Лаб 5.6: IN (части с годными призывниками)
    @Query("SELECT mu.unitName FROM MilitaryUnit mu WHERE mu.unitName IN (SELECT DISTINCT ms.unitName FROM MilitaryService ms JOIN ms.conscript c WHERE c.healthStatus = 'Годен')")
    List<String> findUnitsWithFitConscripts();
}
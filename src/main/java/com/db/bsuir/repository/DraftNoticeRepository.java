package com.db.bsuir.repository;

import com.db.bsuir.model.DraftNotice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DraftNoticeRepository extends JpaRepository<DraftNotice, Long> {

    // Лаб 4.8: Повестки 2023 года
    @Query("SELECT c.firstName, c.lastName, dn.sendingDate FROM DraftNotice dn JOIN dn.conscript c WHERE dn.sendingDate BETWEEN {d '2023-01-01'} AND {d '2023-12-31'}")
    List<Object[]> findNoticesIn2023();

    // Лаб 4.9: FULL JOIN (повестки + призывники)
    @Query(nativeQuery = true, value = "SELECT dn.noticeid, dn.sendingdate, c.firstname, c.lastname FROM military_schema.draftnotice dn FULL JOIN military_schema.conscript c ON dn.conscriptid = c.conscriptid")
    List<Object[]> findAllNoticesAndConscripts();

    // Лаб 5.5: MAX (последняя повестка)
    @Query("SELECT c.firstName, c.lastName, dn.sendingDate FROM DraftNotice dn JOIN dn.conscript c WHERE dn.sendingDate = (SELECT MAX(dn2.sendingDate) FROM DraftNotice dn2)")
    List<Object[]> findLastNoticeRecipient();
}
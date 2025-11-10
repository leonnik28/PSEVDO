package com.db.bsuir.repository;

import com.db.bsuir.model.MilitaryOfficer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MilitaryOfficerRepository extends JpaRepository<MilitaryOfficer, Long> {

}

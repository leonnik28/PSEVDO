package com.db.bsuir.controller;

import com.db.bsuir.model.*;
import com.db.bsuir.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/voenkomat")
@CrossOrigin("*")
public class VoenkomatController {

    @Autowired private ConscriptRepository conscriptRepo;
    @Autowired private MilitaryServiceRepository militaryServiceRepo;
    @Autowired private MedicalExaminationRepository medicalRepo;
    @Autowired private MilitaryUnitRepository militaryUnitRepo;
    @Autowired private DraftNoticeRepository draftNoticeRepo;
    @Autowired private TrainingRepository trainingRepo;

    // Лаб 4
    @GetMapping("/lab4/conscripts/unfit") public List<Conscript> getUnfitConscripts() { return conscriptRepo.findUnfitConscriptsSorted(); }
    @GetMapping("/lab4/conscripts/fit") public List<Object[]> getConscriptsWithFitExams() { return conscriptRepo.findConscriptsWithFitExamination(); }
    @GetMapping("/lab4/military/unit4") public List<Object[]> getSoldiersInUnit4() { return militaryServiceRepo.findSoldiersInUnit4(); }
    @GetMapping("/lab4/military/all-units") public List<Object[]> getAllUnitsWithConscripts() { return militaryServiceRepo.findAllUnitsWithConscripts(); }
    @GetMapping("/lab4/medical/fit") public List<Object[]> getFitConscripts() { return medicalRepo.findConscriptsWithFitResults(); }
    @GetMapping("/lab4/units/sorted") public List<MilitaryUnit> getUnitsSortedByType() { return militaryUnitRepo.findAllUnitsSortedByType(); }
    @GetMapping("/lab4/units/notices") public List<Object[]> getUnitsAndNotices() { return militaryUnitRepo.findAllUnitsAndNotices(); }
    @GetMapping("/lab4/notices/2023") public List<Object[]> getNotices2023() { return draftNoticeRepo.findNoticesIn2023(); }
    @GetMapping("/lab4/notices/all") public List<Object[]> getAllNoticesAndConscripts() { return draftNoticeRepo.findAllNoticesAndConscripts(); }
    @GetMapping("/lab4/training/completed") public List<Object[]> getCompletedCourses2023() { return trainingRepo.findCompletedCourses2023(); }
    @GetMapping("/lab4/training/full-info") public List<Object[]> getCoursesWithDetails() { return trainingRepo.findCoursesWithConscriptsAndUnits(); }

    // Лаб 5
    @GetMapping("/lab5/medical/examined-2023") public List<Conscript> getExaminedIn2023() { return medicalRepo.findConscriptsExaminedIn2023(); }
    @GetMapping("/lab5/military/units-above-avg") public List<Object[]> getUnitsAboveAvg() { return militaryServiceRepo.findUnitsAboveAverage(); }
    @GetMapping("/lab5/conscripts/notice-no-training") public List<Conscript> getNoticeNoTraining() { return conscriptRepo.findConscriptsWithNoticeButNoTraining(); }
    @GetMapping("/lab5/military/units-more-3") public List<Object[]> getUnitsMore3() { return militaryServiceRepo.findUnitsWithMoreThan3Conscripts(); }
    @GetMapping("/lab5/notices/last") public List<Object[]> getLastNotice() { return draftNoticeRepo.findLastNoticeRecipient(); }
    @GetMapping("/lab5/units/with-fit") public List<String> getUnitsWithFit() { return militaryUnitRepo.findUnitsWithFitConscripts(); }
    @GetMapping("/lab5/conscripts/notice-and-training") public List<Conscript> getNoticeAndTraining() { return conscriptRepo.findConscriptsWithNoticeAndTraining(); }
    @GetMapping("/lab5/training/positive-days") public List<Object[]> getPositiveTrainingDays() { return trainingRepo.findUnitsWithPositiveTrainingDays(); }
    @GetMapping("/lab5/training/courses-per-unit") public List<Object[]> getCoursesPerUnit() { return trainingRepo.countCompletedCoursesPerUnit(); }
    @GetMapping("/lab5/training/total-days") public List<Object[]> getTotalTrainingDays() { return militaryServiceRepo.calculateTotalTrainingDays(); }
    @GetMapping("/lab5/conscripts/involved") public List<Object[]> getInvolvedConscripts() { return conscriptRepo.findConscriptsInvolvedInProcesses(); }
}
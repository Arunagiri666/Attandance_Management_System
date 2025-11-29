package com.example.attendance.controller;

import com.example.attendance.entity.Attendance;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.service.ExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

@Controller
public class ExportController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private ExportService exportService;

    @GetMapping("/export/pdf")
    public ResponseEntity<InputStreamResource> exportPdf(@RequestParam Long classId) {
        List<Attendance> attendanceList = attendanceService.getAttendanceForClassAndDate(classId, LocalDate.now());
        ByteArrayInputStream bis = exportService.exportToPdf(attendanceList);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=attendance.pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }

    @GetMapping("/export/word")
    public ResponseEntity<InputStreamResource> exportWord(@RequestParam Long classId) {
        List<Attendance> attendanceList = attendanceService.getAttendanceForClassAndDate(classId, LocalDate.now());
        ByteArrayInputStream bis = exportService.exportToWord(attendanceList);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=attendance.docx");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(new InputStreamResource(bis));
    }
}

package org.example.school_management_backend.excel.impl;

import org.example.school_management_backend.excel.ExcelImportStrategy;
import org.springframework.stereotype.Component;
import java.util.List;

@Component("attendanceExcelStrategy")
public class AttendanceExcelStrategy implements ExcelImportStrategy{
    @Override
    public List<String> getExpectedHeaders() {
        return List.of("StudentId", "Name", "Course", "Date", "Status");
    }
    @Override
    public String getBusinessName() {
        return "Attendance";
    }
}

package org.example.school_management_backend.excel;

import java.util.List;

public interface ExcelImportStrategy {
    /**
     * 获取预期的一组表头列名
     */
    List<String> getExpectedHeaders();

    /**
     * 获取业务名称（用于拼接报错信息，如 "考勤"、"学生"）
     */
    String getBusinessName();
}

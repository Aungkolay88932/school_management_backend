package org.example.school_management_backend.excel.DTO;

import java.util.List;
import java.util.Map;

public class ExcelPreviewDTO {

    private List<String> headers;

    private List<List<String>> rows;

    public List<String> getHeaders() {
        return headers;
    }

    public void setHeaders(List<String> headers) {
        this.headers = headers;
    }

    public List<List<String>> getRows() {
        return rows;
    }

    public void setRows(List<List<String>> rows) {
        this.rows = rows;
    }
}

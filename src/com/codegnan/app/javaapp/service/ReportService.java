package com.codegnan.app.javaapp.service;

import com.codegnan.app.javaapp.dao.ReportDao;

public class ReportService {

    private final ReportDao reportDAO = new ReportDao();

    public void viewReports() {

        reportDAO.viewReports();

    }
}
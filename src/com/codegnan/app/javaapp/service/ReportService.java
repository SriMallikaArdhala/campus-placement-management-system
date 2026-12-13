
package com.codegnan.app.javaapp.service;

import com.codegnan.app.javaapp.dao.ApplicationDao;

public class ReportService {

    private ApplicationDao applicationDAO = new ApplicationDao();

    public void viewReports() {
        applicationDAO.viewReports();
    }
}

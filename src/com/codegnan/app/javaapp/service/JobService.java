package com.codegnan.app.javaapp.service;


import java.util.Scanner;
import com.codegnan.app.javaapp.dao.JobDao;

public class JobService {

    private JobDao jobDAO = new JobDao();

    public void addJob(Scanner sc) {
        jobDAO.addJob(sc);
    }

    public void viewAllJobs() {
        jobDAO.viewAllJobs();
    }
}

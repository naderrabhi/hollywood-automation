package com.example.hollywood.utils;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * Singleton ExtentReports manager
 */
public class ExtentManager {
    private static ExtentReports extent;

    public static ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("ExtentReport.html");
            spark.config().setDocumentTitle("Hollywood Automation Report");
            spark.config().setReportName("Regression Tests");
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
        return extent;
    }
}

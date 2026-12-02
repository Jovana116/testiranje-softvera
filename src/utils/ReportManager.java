package utils;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Logger;

public class ReportManager {
	private static final Logger logger = Logger.getLogger(ReportManager.class.getName());
	private static final String REPORT_FILE = "test-report.txt";

	static {
		try (PrintWriter out = new PrintWriter(REPORT_FILE)) {
			out.print("");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void logTestResult(String testName, String message, boolean status) {
		String result = status ? "PASSED" : "FAILED";
		log(testName + " | " + message + " | " + result);
	}

	public static void logInfo(String testName, String message) {
		log(testName + " | " + message);
	}

	private static void log(String message) {
		logger.info(message);

		System.out.println(message);

		try (FileWriter fw = new FileWriter(REPORT_FILE, true);
				BufferedWriter bw = new BufferedWriter(fw);
				PrintWriter out = new PrintWriter(bw)) {
			out.println(message);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}

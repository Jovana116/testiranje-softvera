package utils;

import org.junit.rules.TestWatcher;
import org.junit.runner.Description;

public class TestReporter extends TestWatcher {

	@Override
	protected void starting(Description description) {
		ReportManager.logTestResult(description.getMethodName(), "Test started", true);
	}

	@Override
	protected void succeeded(Description description) {
		ReportManager.logTestResult(description.getMethodName(), "Test executed successfully", true);
	}

	@Override
	protected void failed(Throwable e, Description description) {
		ReportManager.logTestResult(description.getMethodName(), "Test failed: " + e.getMessage(), false);
	}

	@Override
	protected void skipped(org.junit.AssumptionViolatedException e, Description description) {
		ReportManager.logTestResult(description.getMethodName(), "Test skipped", false);
	}
}

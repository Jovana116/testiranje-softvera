package tests;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses({ RegisterTest.class, LoginTest.class, MyProfileTest.class, CartTest.class, PerformanceTest.class, CompanyInfoTest.class })
public class TestRunner {
}
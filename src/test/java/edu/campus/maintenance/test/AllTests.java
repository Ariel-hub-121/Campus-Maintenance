package edu.campus.maintenance.test;

public final class AllTests {
    private AllTests() { }
    public static void main(String[] args) throws Exception {
        ContractTest.run(); System.out.println("PASS Model signatures / visibility / inheritance");
        SkeletonTest.run(); System.out.println("PASS Fixtures / sessions / drafts / explicit TODO boundaries");
        SubmissionIntegrationTest.run(); System.out.println("PASS Validation delegation / persistence / creation / cancellation");
        NotificationTest.run(); System.out.println("PASS Administrator notifications / deduplication / pending query");
        UiSmokeTest.run(); System.out.println("PASS Swing panels / role guards / CardLayout / button actions");
        System.out.println("ALL_TESTS_PASSED assertions=" + Checks.assertions);
    }
}

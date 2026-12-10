package edu.campus.maintenance.test;

public final class AllTests {
    private AllTests() { }
    public static void main(String[] args) throws Exception {
        ContractTest.run(); System.out.println("PASS Model signatures / visibility / inheritance");
        DetailsRulesTest.run();System.out.println("PASS Step 2 required fields and photo validation");
        DemoDataTest.run(); System.out.println("PASS D0 baseline / shared references / reset behavior");
        AuthEquipmentTest.run(); System.out.println("PASS Login / role routing / equipment selection");
        SkeletonTest.run(); System.out.println("PASS Fixtures / sessions / drafts / BR06 authorization boundaries");
        DuplicateQueriesTest.run(); System.out.println("PASS Boolean duplicate query / equipment ID / six repair statuses");
        SubmissionIntegrationTest.run(); System.out.println("PASS Validation delegation / persistence / creation / cancellation");
        NotificationTest.run(); System.out.println("PASS Administrator notifications / deduplication / pending query");
        ReceiptPendingViewTest.run(); System.out.println("PASS Receipt binding / G06 delivery details / pending list refresh");
        UiSmokeTest.run(); System.out.println("PASS Swing panels / role guards / CardLayout / button actions");
        System.out.println("ALL_TESTS_PASSED assertions=" + Checks.assertions);
    }
}

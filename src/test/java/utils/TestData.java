package utils;

/**
 * Minimal TestData holder used by StepLogger. Stores a last generated email.
 */
public final class TestData {
    private static volatile String lastEmail = "unknown@example.com";

    private TestData() {}

    public static void setLastEmail(String email) {
        lastEmail = email;
    }

    public static String getLastEmail() {
        return lastEmail;
    }
}

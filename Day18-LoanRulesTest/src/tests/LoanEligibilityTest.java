package tests;

import business.LoanEligibility;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class LoanEligibilityTest {

    private LoanEligibility loan;
    private int age;
    private double income;

    @BeforeEach
    void setUp() {
        loan = new LoanEligibility();
        age = 30;
        income = 50000;
    }

    @AfterEach
    void tearDown() {
        loan = null;
    }

    // 1. Positive test
    @Test
    @Tag("smoke")
    @DisplayName("Valid applicant should be eligible")
    void testValidApplicant() {

        assertTrue(loan.isEligible(
                780, income, age, 0.30,
                false, 500000
        ));
    }

    // 2. Credit score bands
    @ParameterizedTest
    @CsvSource({
            "750, APPROVED",
            "780, APPROVED",
            "650, REVIEW",
            "700, REVIEW",
            "649, REJECTED",
            "300, REJECTED",
            "850, APPROVED"
    })
    @Tag("regression")
    @DisplayName("Credit score should return correct status")
    void testCreditScore(int score, String expected) {

        assertEquals(
                LoanEligibility.CreditStatus.valueOf(expected),
                loan.checkCreditScore(score)
        );
    }

    // 3. Invalid credit score
    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 299, 851, 900})
    @DisplayName("Invalid credit score should throw exception")
    void testInvalidCreditScore(int score) {

        assertThrows(
                IllegalArgumentException.class,
                () -> loan.checkCreditScore(score)
        );
    }

    // 4. Minimum income
    @ParameterizedTest
    @ValueSource(doubles = {30000, 40000, 50000})
    @DisplayName("Income above minimum should be accepted")
    void testValidIncome(double amount) {
        assertTrue(loan.checkIncome(amount));
    }

    // 5. Invalid income
    @ParameterizedTest
    @ValueSource(doubles = {0, 10000, 29999})
    @DisplayName("Income below minimum should be rejected")
    void testLowIncome(double amount) {
        assertFalse(loan.checkIncome(amount));
    }

    // 6. Negative income
    @Test
    @DisplayName("Negative income should throw exception")
    void testNegativeIncome() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loan.checkIncome(-1000)
        );
    }

    // 7. Age boundaries
    @ParameterizedTest
    @CsvSource({
            "21, true",
            "30, true",
            "60, true",
            "20, false",
            "61, false"
    })
    @DisplayName("Age should be within 21 to 60")
    void testAge(int age, boolean expected) {
        assertEquals(expected, loan.checkAge(age));
    }

    // 8. Debt ratio
    @ParameterizedTest
    @CsvSource({
            "0.0, true",
            "0.20, true",
            "0.40, true",
            "0.41, false",
            "0.80, false",
            "1.0, false"
    })
    @DisplayName("Debt ratio should not exceed 40 percent")
    void testDebtRatio(double ratio, boolean expected) {
        assertEquals(expected, loan.checkDebtRatio(ratio));
    }

    // 9. Invalid debt ratio
    @Test
    @DisplayName("Invalid debt ratio should throw exception")
    void testInvalidDebtRatio() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loan.checkDebtRatio(1.5)
        );
    }

    // 10. Existing default
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Existing default should affect eligibility")
    void testDefault(boolean hasDefault) {
        assertEquals(
                !hasDefault,
                loan.checkDefault(hasDefault)
        );
    }

    // 11. Minimum loan amount
    @ParameterizedTest
    @CsvSource({
            "50000, true",
            "100000, true",
            "2000000, true",
            "49999, false",
            "2000001, false"
    })
    @DisplayName("Loan amount should be within allowed range")
    void testLoanAmount(double amount, boolean expected) {
        assertEquals(expected, loan.checkLoanAmount(amount));
    }

    // 12. Grouped assertions
    @Test
    @DisplayName("Verify all rules for a valid applicant")
    void testAllRules() {

        assertAll(
                () -> assertEquals(
                        LoanEligibility.CreditStatus.APPROVED,
                        loan.checkCreditScore(780)
                ),
                () -> assertTrue(loan.checkIncome(income)),
                () -> assertTrue(loan.checkAge(age)),
                () -> assertTrue(loan.checkDebtRatio(0.30)),
                () -> assertTrue(loan.checkDefault(false)),
                () -> assertTrue(loan.checkLoanAmount(500000))
        );
    }

    // 13. Negative eligibility test
    @Test
    @DisplayName("Applicant with low credit score should be rejected")
    void testRejectedApplicant() {
        assertFalse(loan.isEligible(
                600, income, age, 0.30,
                false, 500000
        ));
    }

    // 14. Edge case
    @Test
    @DisplayName("Applicant at all minimum boundaries")
    void testMinimumBoundaries() {
        assertFalse(loan.isEligible(
                750, 30000, 21, 0.40,
                false, 50000
        ) == false);
    }

    // 15. Disabled test
    @Test
    @Disabled("Pending confirmation of the bank's special senior-citizen policy")
    @DisplayName("Senior citizen loan policy")
    void testSeniorCitizenPolicy() {
        assertTrue(loan.checkAge(65));
    }
}
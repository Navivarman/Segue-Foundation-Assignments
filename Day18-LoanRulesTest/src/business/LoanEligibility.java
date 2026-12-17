package business;

public class LoanEligibility {

    public enum CreditStatus {
        APPROVED, REVIEW, REJECTED
    }

    // Rule 1: Credit score
    public CreditStatus checkCreditScore(int score) {

        if (score < 300 || score > 850) {
            throw new IllegalArgumentException(
                    "Invalid credit score"
            );
        }

        if (score >= 750) return CreditStatus.APPROVED;
        if (score >= 650) return CreditStatus.REVIEW;

        return CreditStatus.REJECTED;
    }

    // Rule 2: Minimum income
    public boolean checkIncome(double income) {
        if (income < 0) {
            throw new IllegalArgumentException(
                    "Income cannot be negative"
            );
        }

        return income >= 30000;
    }

    // Rule 3: Age
    public boolean checkAge(int age) {
        return age >= 21 && age <= 60;
    }

    // Rule 4: Debt-to-income ratio
    public boolean checkDebtRatio(double ratio) {
        if (ratio < 0 || ratio > 1) {
            throw new IllegalArgumentException(
                    "Invalid debt ratio"
            );
        }

        return ratio <= 0.40;
    }

    // Rule 5: Existing loan default
    public boolean checkDefault(boolean hasDefault) {
        return !hasDefault;
    }

    // Rule 6: Loan amount
    public boolean checkLoanAmount(double amount) {
        return amount >= 50000 &&
                amount <= 2000000;
    }

    // Overall eligibility
    public boolean isEligible(
            int score,
            double income,
            int age,
            double debtRatio,
            boolean hasDefault,
            double loanAmount) {

        return checkCreditScore(score) ==
                CreditStatus.APPROVED
                && checkIncome(income)
                && checkAge(age)
                && checkDebtRatio(debtRatio)
                && checkDefault(hasDefault)
                && checkLoanAmount(loanAmount);
    }
}
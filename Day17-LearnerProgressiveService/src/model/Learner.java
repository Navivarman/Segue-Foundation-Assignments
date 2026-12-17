package model;

public class Learner {

    private int learnerId;
    private String learnerName;
    private String email;
    private double progressPercent;

    public Learner() {}

    public Learner(int learnerId, String learnerName,
                   String email, double progressPercent) {

        this.learnerId = learnerId;
        this.learnerName = learnerName;
        this.email = email;
        this.progressPercent = progressPercent;
    }

    public int getLearnerId() {
        return learnerId;
    }

    public String getLearnerName() {
        return learnerName;
    }

    public String getEmail() {
        return email;
    }

    public double getProgressPercent() {
        return progressPercent;
    }

    public void setLearnerId(int learnerId) {
        this.learnerId = learnerId;
    }

    public void setLearnerName(String learnerName) {
        this.learnerName = learnerName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setProgressPercent(double progressPercent) {
        this.progressPercent = progressPercent;
    }
}
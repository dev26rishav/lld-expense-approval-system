package core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Claim {
    private final String claimId;
    private final String employeeId;
    private double amount;
    private Category claimCategory;
    private ClaimStatus status;
    private final List<ApprovalStep> approvalSteps;

    public Claim(String claimId, String employeeId, double amount, Category claimCategory) {
        this.claimId = claimId;
        this.employeeId = employeeId;
        this.amount = amount;
        this.claimCategory = claimCategory;
        this.status = ClaimStatus.CREATED;
        this.approvalSteps = new ArrayList<>();
    }

    public String getClaimId() {
        return claimId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Category getClaimCategory() {
        return claimCategory;
    }

    public void setClaimCategory(Category claimCategory) {
        this.claimCategory = claimCategory;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public List<ApprovalStep> getApprovalSteps() {
        return Collections.unmodifiableList(approvalSteps);
    }

    public void addApprovalStep(String approverId) {
        approvalSteps.add(new ApprovalStep(approverId));
    }

    public ApprovalStep getNextPendingStep() {
        for (ApprovalStep step : approvalSteps) {
            if (step.getStatus() == ApprovalStepStatus.PENDING) {
                return step;
            }
        }
        return null;
    }

}

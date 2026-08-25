package core;

public class ApprovalStep {
    private final String approverId;
    private ApprovalStepStatus status;

    public ApprovalStep(String approverId) {
        this.approverId = approverId;
        this.status = ApprovalStepStatus.PENDING;
    }

    public String getApproverId() {
        return approverId;
    }

    public ApprovalStepStatus getStatus() {
        return status;
    }

    public void setStatus(ApprovalStepStatus status) {
        this.status = status;
    }
}
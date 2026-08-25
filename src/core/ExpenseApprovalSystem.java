package core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpenseApprovalSystem {
    private final Map<String, Employee> employees;
    private final Map<String, Claim> claims;
    private final List<RoutingRule> routingRules;

    public ExpenseApprovalSystem() {
        employees = new HashMap<>();
        claims = new HashMap<>();
        routingRules = new ArrayList<>();
        routingRules.add(new AutoApprovalRule());
        routingRules.add(new ManagerApprovalRule());
        routingRules.add(new SeniorManagerApprovalRule());
    }

    public Employee createEmployee(String id, String name, String managerId, Role role) {
        if (employees.containsKey(id)) {
            throw new RuntimeException("Employee already exists with id " + id);
        }
        Employee employee = new Employee(id, name, managerId, role);
        employees.put(id, employee);
        return employee;
    }

    public Claim raiseClaim(String claimId, String employeeId, double amount, Category category) {
        if (claims.containsKey(claimId)) {
            throw new RuntimeException("Claim already exists with id " + claimId);
        }
        if (!employees.containsKey(employeeId)) {
            throw new RuntimeException("Employee does not exist with id " + employeeId);
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Claim amount cannot be negative");
        }
        Claim claim = new Claim(claimId, employeeId, amount, category);

        RoutingRule rule = findRule(amount);
        for (String approverId : rule.buildApprovalChain(employees.get(employeeId),
                employees)) {
            claim.addApprovalStep(approverId);
        }

        claims.put(claimId, claim);
        if (claim.getApprovalSteps().isEmpty()) {
            claim.setStatus(ClaimStatus.APPROVED);
        }

        return claim;
    }

    public boolean approveClaim(String claimId, String approverId) {
        return decide(claimId, approverId, true);
    }

    public boolean rejectClaim(String claimId, String approverId) {
        return decide(claimId, approverId, false);
    }

    public Claim getClaim(String claimId) {
        Claim claim = claims.get(claimId);
        if (claim == null) {
            throw new RuntimeException("Claim does not exist with id " + claimId);
        }
        return claim;
    }

    public void printStatus(String claimId) {
        Claim claim = getClaim(claimId);
        System.out.println("STATUS " + claim.getStatus());
        for (ApprovalStep step : claim.getApprovalSteps()) {
            System.out.println(step.getApproverId() + " " + step.getStatus());
        }
    }

    public Employee ADD_EMP(String id, String name, String managerId, Role role) {
        return createEmployee(id, name, managerId, role);
    }

    public Claim CLAIM(String claimId, String employeeId, double amount, Category category) {
        return raiseClaim(claimId, employeeId, amount, category);
    }

    public boolean APPROVE(String claimId, String approverId) {
        return approveClaim(claimId, approverId);
    }

    public boolean REJECT(String claimId, String approverId) {
        return rejectClaim(claimId, approverId);
    }

    public void STATUS(String claimId) {
        printStatus(claimId);
    }

    private RoutingRule findRule(double amount) {
        for (RoutingRule rule : routingRules) {
            if (rule.matches(amount)) {
                return rule;
            }
        }
        throw new IllegalStateException("No routing rule matched amount " + amount);
    }

    private boolean decide(String claimId, String approverId, boolean approved) {
        Claim claim = getClaim(claimId);
        if (claim.getStatus() != ClaimStatus.CREATED) {
            throw new RuntimeException("Claim is not awaiting approval");
        }

        // get the next pending step - if valid - approve or reject;
        ApprovalStep step = claim.getNextPendingStep();
        if (step == null) {
            throw new RuntimeException("Claim has no pending approval step");
        }

        if (!step.getApproverId().equals(approverId)) {
            throw new RuntimeException("approver is not valid");
        }

        if (approved) {
            step.setStatus(ApprovalStepStatus.APPROVED);
            if (claim.getNextPendingStep() == null) {
                claim.setStatus(ClaimStatus.APPROVED);
            }
        } else {
            step.setStatus(ApprovalStepStatus.REJECTED);
            for (ApprovalStep remainingStep : claim.getApprovalSteps()) {
                if (remainingStep.getStatus() == ApprovalStepStatus.PENDING) {
                    remainingStep.setStatus(ApprovalStepStatus.CANCELLED);
                }
            }
            claim.setStatus(ClaimStatus.REJECTED);
        }

        return true;
    }
}

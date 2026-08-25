import core.ApprovalStep;
import core.Category;
import core.Claim;
import core.ClaimStatus;
import core.ExpenseApprovalSystem;
import core.Role;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.StringJoiner;

public class App {
    public static void main(String[] args) throws Exception {
        ExpenseApprovalSystem system = new ExpenseApprovalSystem();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line;

        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }

            String[] tokens = line.trim().split("\\s+");
            String command = tokens[0];
            switch (command) {
                case "EMP":
                    system.ADD_EMP(tokens[1], tokens[2], tokens[3], Role.valueOf(tokens[4]));
                    break;
                case "CLAIM":
                    Claim claim = system.CLAIM(tokens[1], tokens[2], Double.parseDouble(tokens[3]),
                            Category.valueOf(tokens[4]));
                    printClaimCreated(claim);
                    break;
                case "APPROVE":
                    decide(system, tokens[1], tokens[2], true);
                    break;
                case "REJECT":
                    decide(system, tokens[1], tokens[2], false);
                    break;
                case "STATUS":
                    printStatus(system.getClaim(tokens[1]));
                    break;
                default:
                    throw new IllegalArgumentException("Unknown command: " + command);
            }
        }
    }

    private static void printClaimCreated(Claim claim) {
        if (claim.getStatus() == ClaimStatus.APPROVED && claim.getApprovalSteps().isEmpty()) {
            System.out.println(claim.getClaimId() + ": AUTO_APPROVED");
            return;
        }

        StringJoiner chain = new StringJoiner(" -> ");
        for (ApprovalStep step : claim.getApprovalSteps()) {
            chain.add(step.getApproverId());
        }
        System.out.println(claim.getClaimId() + ": chain " + chain);
    }

    private static void decide(ExpenseApprovalSystem system, String claimId, String approverId,
            boolean approved) {
        String command = approved ? "APPROVE" : "REJECT";
        try {
            Claim claim = system.getClaim(claimId);
            ApprovalStep nextStep = claim.getNextPendingStep();
            if (nextStep == null || !nextStep.getApproverId().equals(approverId)) {
                String waitingOn = nextStep == null ? "no pending approver" : nextStep.getApproverId();
                System.out.println(command + " " + claimId + " " + approverId
                        + ": INVALID (waiting on " + waitingOn + ")");
                return;
            }

            if (approved) {
                system.APPROVE(claimId, approverId);
                System.out.println(command + " " + claimId + " " + approverId + ": OK");
            } else {
                system.REJECT(claimId, approverId);
                System.out.println(command + " " + claimId + " " + approverId
                        + ": claim REJECTED");
            }
        } catch (RuntimeException exception) {
            System.out.println(command + " " + claimId + " " + approverId + ": INVALID");
        }
    }

    private static void printStatus(Claim claim) {
        StringJoiner steps = new StringJoiner(", ");
        for (ApprovalStep step : claim.getApprovalSteps()) {
            steps.add(step.getApproverId() + ":" + step.getStatus());
        }
        System.out.println("STATUS " + claim.getClaimId() + ": " + steps);
    }
}

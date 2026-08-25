package core;

import java.util.List;
import java.util.Map;

public interface RoutingRule {
    boolean matches(double amount);

    List<String> buildApprovalChain(Employee claimant, Map<String, Employee> employees);

    default boolean isAutomatic() {
        return false;
    }
}
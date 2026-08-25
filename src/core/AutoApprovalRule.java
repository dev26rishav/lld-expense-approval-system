package core;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class AutoApprovalRule implements RoutingRule {
    @Override
    public boolean matches(double amount) {
        return amount <= 1000;
    }

    @Override
    public List<String> buildApprovalChain(Employee claimant, Map<String, Employee> employees) {
        return Collections.emptyList();
    }

    @Override
    public boolean isAutomatic() {
        return true;
    }
}
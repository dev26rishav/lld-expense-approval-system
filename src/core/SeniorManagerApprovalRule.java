package core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SeniorManagerApprovalRule implements RoutingRule {
    @Override
    public boolean matches(double amount) {
        return amount > 10000;
    }

    @Override
    public List<String> buildApprovalChain(Employee claimant, Map<String, Employee> employees) {
        List<String> chain = new ArrayList<>();
        ManagerApprovalRule.addManager(claimant, employees, chain);
        if (!chain.isEmpty()) {
            ManagerApprovalRule.addManager(employees.get(chain.get(0)), employees, chain);
        }
        return chain;
    }
}
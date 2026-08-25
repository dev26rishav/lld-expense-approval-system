package core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ManagerApprovalRule implements RoutingRule {
    @Override
    public boolean matches(double amount) {
        return amount <= 10000;
    }

    @Override
    public List<String> buildApprovalChain(Employee claimant, Map<String, Employee> employees) {
        List<String> chain = new ArrayList<>();
        addManager(claimant, employees, chain);
        return chain;
    }

    protected static void addManager(Employee employee, Map<String, Employee> employees, List<String> chain) {
        if (employee == null || employee.getManagerId() == null || employee.getManagerId().equals("-")) {
            return;
        }

        Employee manager = employees.get(employee.getManagerId());
        if (manager != null) {
            chain.add(manager.getId());
        }
    }
}
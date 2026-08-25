## UML Class Diagram

![Expense Approval System UML class diagram](docs/expense-approval-uml.svg)

```mermaid
classDiagram
	class App {
		+main(String[] args)
		-printClaimCreated(Claim claim)
		-decide(ExpenseApprovalSystem system, String claimId, String approverId, boolean approved)
		-printStatus(Claim claim)
	}

	class ExpenseApprovalSystem {
		-Map~String, Employee~ employees
		-Map~String, Claim~ claims
		-List~RoutingRule~ routingRules
		+createEmployee(String id, String name, String managerId, Role role) Employee
		+raiseClaim(String claimId, String employeeId, double amount, Category category) Claim
		+approveClaim(String claimId, String approverId) boolean
		+rejectClaim(String claimId, String approverId) boolean
		+getClaim(String claimId) Claim
		+ADD_EMP(String id, String name, String managerId, Role role) Employee
		+CLAIM(String claimId, String employeeId, double amount, Category category) Claim
		+APPROVE(String claimId, String approverId) boolean
		+REJECT(String claimId, String approverId) boolean
		+STATUS(String claimId) void
		-findRule(double amount) RoutingRule
		-decide(String claimId, String approverId, boolean approved) boolean
	}

	class Employee {
		-String id
		-String name
		-String managerId
		-Role role
		+getId() String
		+getName() String
		+getManagerId() String
		+getRole() Role
	}

	class Claim {
		-String claimId
		-String employeeId
		-double amount
		-Category claimCategory
		-ClaimStatus status
		-List~ApprovalStep~ approvalSteps
		+getClaimId() String
		+getEmployeeId() String
		+getAmount() double
		+getClaimCategory() Category
		+getStatus() ClaimStatus
		+getApprovalSteps() List~ApprovalStep~
		+addApprovalStep(String approverId) void
		+getNextPendingStep() ApprovalStep
	}

	class ApprovalStep {
		-String approverId
		-ApprovalStepStatus status
		+getApproverId() String
		+getStatus() ApprovalStepStatus
		+setStatus(ApprovalStepStatus status) void
	}

	class RoutingRule {
		<<interface>>
		+matches(double amount) boolean
		+buildApprovalChain(Employee claimant, Map employees) List~String~
		+isAutomatic() boolean
	}

	class AutoApprovalRule {
		+matches(double amount) boolean
		+buildApprovalChain(Employee claimant, Map employees) List~String~
		+isAutomatic() boolean
	}

	class ManagerApprovalRule {
		+matches(double amount) boolean
		+buildApprovalChain(Employee claimant, Map employees) List~String~
	}

	class SeniorManagerApprovalRule {
		+matches(double amount) boolean
		+buildApprovalChain(Employee claimant, Map employees) List~String~
	}

	class Role {
		<<enumeration>>
		ENGINEER
		MANAGER
		CEO
	}

	class Category {
		<<enumeration>>
		TRAVEL
		MEALS
	}

	class ClaimStatus {
		<<enumeration>>
		CREATED
		APPROVED
		REJECTED
	}

	class ApprovalStepStatus {
		<<enumeration>>
		PENDING
		APPROVED
		REJECTED
		CANCELLED
	}

	App ..> ExpenseApprovalSystem : uses
	ExpenseApprovalSystem o-- Employee : stores
	ExpenseApprovalSystem o-- Claim : stores
	ExpenseApprovalSystem o-- RoutingRule : evaluates in order
	Claim *-- ApprovalStep : contains ordered steps
	Employee --> Employee : managerId
	Claim --> ClaimStatus
	Claim --> Category
	Employee --> Role
	ApprovalStep --> ApprovalStepStatus
	RoutingRule <|.. AutoApprovalRule
	RoutingRule <|.. ManagerApprovalRule
	RoutingRule <|.. SeniorManagerApprovalRule
```

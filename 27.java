27
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FinanceManager {

    public static void main(String[] args) {
        Budget budget = new Budget();
        ExpenseTracker expenseTracker = new ExpenseTracker();
        InvestmentAdvisor investmentAdvisor = new InvestmentAdvisor();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("1. Manage Budget");
            System.out.println("2. Track Expenses");
            System.out.println("3. Get Investment Advice");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    budget.manageBudget();
                    break;
                case 2:
                    expenseTracker.trackExpenses();
                    break;
                case 3:
                    investmentAdvisor.getInvestmentAdvice();
                    break;
                case 4:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}

class Budget {
    private double income;
    private List<String> expenses;

    public Budget() {
        this.income = 0;
        this.expenses = new ArrayList<>();
    }

    public void manageBudget() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter your monthly income: ");
        this.income = scanner.nextDouble();

        while (true) {
            System.out.print("Enter an expense (or 'done' to finish): ");
            String expense = scanner.next();
            if (expense.equalsIgnoreCase("done")) {
                break;
            }
            expenses.add(expense);
        }

        double totalExpenses = 0;
        for (String expense : expenses) {
            System.out.print("Enter amount for " + expense + ": ");
            totalExpenses += scanner.nextDouble();
        }

        double remainingBudget = income - totalExpenses;
        System.out.println("Remaining Budget: " + remainingBudget);
    }
}

class ExpenseTracker {
    private List<String> expenses;

    public ExpenseTracker() {
        this.expenses = new ArrayList<>();
    }

    public void trackExpenses() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Enter an expense (or 'done' to finish): ");
            String expense = scanner.next();
            if (expense.equalsIgnoreCase("done")) {
                break;
            }
            expenses.add(expense);
        }

        for (String expense : expenses) {
            System.out.print("Enter amount for " + expense + ": ");
            double amount = scanner.nextDouble();
            System.out.println("Expense added: " + expense + " - $" + amount);
        }
    }
}

class InvestmentAdvisor {
    public void getInvestmentAdvice() {
        // Integrate with external financial APIs for real-time data
        System.out.println("Getting investment advice...");
        // Simulate investment advice
        System.out.println("Based on current market trends, consider investing in technology stocks.");
    }
}

class FinancialAPI {
    public static double getRealTimeData(String stockSymbol) {
        // Simulate fetching real-time data from an external financial API
        System.out.println("Fetching real-time data for " + stockSymbol);
        return Math.random() * 100; // Placeholder for actual API call
    }
}
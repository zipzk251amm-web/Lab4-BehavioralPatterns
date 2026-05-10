import java.util.Scanner;

abstract class SupportHandler {
    protected SupportHandler nextHandler;
    
    public void setNext(SupportHandler next) {
        this.nextHandler = next;
    }
    
    public void handleRequest(int choice) {
        if (canHandle(choice)) {
            handle();
        } else if (nextHandler != null) {
            nextHandler.handleRequest(choice);
        }
    }
    
    protected abstract boolean canHandle(int choice);
    protected abstract void handle();
}

class GeneralSupport extends SupportHandler {
    @Override
    protected boolean canHandle(int choice) {
        return choice == 1;
    }
    
    @Override
    protected void handle() {
        System.out.println("\n✅ Ви підключені до ЗАГАЛЬНОЇ ПІДТРИМКИ");
    }
}

class TechnicalSupport extends SupportHandler {
    @Override
    protected boolean canHandle(int choice) {
        return choice == 2;
    }
    
    @Override
    protected void handle() {
        System.out.println("\n✅ Ви підключені до ТЕХНІЧНОЇ ПІДТРИМКИ");
    }
}

class FinancialSupport extends SupportHandler {
    @Override
    protected boolean canHandle(int choice) {
        return choice == 3;
    }
    
    @Override
    protected void handle() {
        System.out.println("\n✅ Ви підключені до ФІНАНСОВОЇ ПІДТРИМКИ");
    }
}

class SpecializedSupport extends SupportHandler {
    @Override
    protected boolean canHandle(int choice) {
        return choice == 4;
    }
    
    @Override
    protected void handle() {
        System.out.println("\n✅ Ви підключені до СПЕЦІАЛІЗОВАНОЇ ПІДТРИМКИ");
    }
}

class SupportSystem {
    private SupportHandler chain;
    private Scanner scanner;
    
    public SupportSystem() {
        scanner = new Scanner(System.in);
        
        GeneralSupport general = new GeneralSupport();
        TechnicalSupport technical = new TechnicalSupport();
        FinancialSupport financial = new FinancialSupport();
        SpecializedSupport specialized = new SpecializedSupport();
        
        general.setNext(technical);
        technical.setNext(financial);
        financial.setNext(specialized);
        
        this.chain = general;
    }
    
    public void start() {
        System.out.println("\n=== СЛУЖБА ПІДТРИМКИ ===");
        
        while (true) {
            System.out.println("\nОберіть причину звернення:");
            System.out.println("1 - Загальні питання");
            System.out.println("2 - Технічна підтримка");
            System.out.println("3 - Фінансові питання");
            System.out.println("4 - Спеціалізована підтримка");
            System.out.println("5 - Вийти");
            System.out.print("Ваш вибір: ");
            
            int choice = scanner.nextInt();
            
            if (choice == 5) {
                System.out.println("До побачення!");
                break;
            }
            
            chain.handleRequest(choice);
        }
        scanner.close();
    }
}

public class Task1_Chain {
    public static void main(String[] args) {
        SupportSystem support = new SupportSystem();
        support.start();
    }
}
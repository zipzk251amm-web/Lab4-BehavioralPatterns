import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class DocumentMemento {
    private final String content;
    
    public DocumentMemento(String content) {
        this.content = content;
    }
    
    public String getContent() {
        return content;
    }
}

class TextDocument {
    private StringBuilder content = new StringBuilder();
    
    public void write(String text) {
        content.append(text);
    }
    
    public void deleteLast(int chars) {
        if (chars <= content.length()) {
            content.delete(content.length() - chars, content.length());
        }
    }
    
    public String getContent() {
        return content.toString();
    }
    
    public DocumentMemento save() {
        return new DocumentMemento(content.toString());
    }
    
    public void restore(DocumentMemento memento) {
        this.content = new StringBuilder(memento.getContent());
    }
}

class HistoryManager {
    private List<DocumentMemento> history = new ArrayList<>();
    private int currentIndex = -1;
    
    public void push(DocumentMemento memento) {
        if (currentIndex + 1 < history.size()) {
            history = new ArrayList<>(history.subList(0, currentIndex + 1));
        }
        history.add(memento);
        currentIndex++;
        System.out.println("💾 Збережено стан #" + currentIndex);
    }
    
    public boolean canUndo() { return currentIndex > 0; }
    public boolean canRedo() { return currentIndex < history.size() - 1; }
    
    public DocumentMemento undo() {
        if (canUndo()) {
            currentIndex--;
            System.out.println("⏪ Відміна до стану #" + currentIndex);
            return history.get(currentIndex);
        }
        System.out.println("❌ Немає чого відміняти");
        return null;
    }
    
    public DocumentMemento redo() {
        if (canRedo()) {
            currentIndex++;
            System.out.println("⏩ Повернення до стану #" + currentIndex);
            return history.get(currentIndex);
        }
        System.out.println("❌ Немає чого повертати");
        return null;
    }
}

class TextEditor {
    private TextDocument document = new TextDocument();
    private HistoryManager history = new HistoryManager();
    
    public TextEditor() {
        saveState();
    }
    
    private void saveState() {
        history.push(document.save());
    }
    
    public void write(String text) {
        document.write(text);
        System.out.println("📝 Додано: " + text);
        saveState();
    }
    
    public void delete(int chars) {
        String deleted = document.getContent().substring(document.getContent().length() - chars);
        document.deleteLast(chars);
        System.out.println("🗑️ Видалено: " + deleted);
        saveState();
    }
    
    public void undo() {
        DocumentMemento memento = history.undo();
        if (memento != null) document.restore(memento);
    }
    
    public void redo() {
        DocumentMemento memento = history.redo();
        if (memento != null) document.restore(memento);
    }
    
    public void show() {
        System.out.println("\n📄 Документ: \"" + document.getContent() + "\"\n");
    }
}

public class Task5_Memento {
    public static void main(String[] args) {
        System.out.println("=== ЗАВДАННЯ 5: Мементо ===\n");
        
        TextEditor editor = new TextEditor();
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n1-Додати текст 2-Видалити 3-Undo 4-Redo 5-Показати 6-Вихід");
            System.out.print("Вибір: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            if (choice == 1) {
                System.out.print("Текст: ");
                editor.write(scanner.nextLine());
            } else if (choice == 2) {
                System.out.print("Символів: ");
                editor.delete(scanner.nextInt());
            } else if (choice == 3) editor.undo();
            else if (choice == 4) editor.redo();
            else if (choice == 5) editor.show();
            else if (choice == 6) break;
        }
        scanner.close();
    }
}
import java.util.*;

interface EventListener {
    void update(String eventType, String data);
}

abstract class LightNode {
    public abstract String render();
    public abstract String renderInner();
}

class LightTextNode extends LightNode {
    private String text;
    
    public LightTextNode(String text) {
        this.text = text;
    }
    
    @Override
    public String render() {
        return text;
    }
    
    @Override
    public String renderInner() {
        return text;
    }
}

class LightElementNode extends LightNode {
    private String tagName;
    private String displayType;
    private String closingType;
    private List<String> cssClasses;
    private List<LightNode> children;
    private Map<String, List<EventListener>> eventListeners;
    
    public LightElementNode(String tagName, String displayType, String closingType) {
        this.tagName = tagName;
        this.displayType = displayType;
        this.closingType = closingType;
        this.cssClasses = new ArrayList<>();
        this.children = new ArrayList<>();
        this.eventListeners = new HashMap<>();
    }
    
    public void addEventListener(String eventType, EventListener listener) {
        eventListeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
        System.out.println("🔔 Додано слухача для події '" + eventType + "' на <" + tagName + ">");
    }
    
    public void dispatchEvent(String eventType, String data) {
        if (eventListeners.containsKey(eventType)) {
            System.out.println("⚡ ПОДІЯ: '" + eventType + "' на <" + tagName + ">");
            for (EventListener listener : eventListeners.get(eventType)) {
                listener.update(eventType, data);
            }
        }
    }
    
    public void click() {
        System.out.println("🖱️ Клік на <" + tagName + ">");
        dispatchEvent("click", "Елемент " + tagName + " був натиснутий");
    }
    
    public void mouseOver() {
        System.out.println("🖱️ Наведення миші на <" + tagName + ">");
        dispatchEvent("mouseover", "Миша над елементом " + tagName);
    }
    
    public void addClass(String className) {
        cssClasses.add(className);
    }
    
    public void addChild(LightNode child) {
        children.add(child);
    }
    
    private String getClassString() {
        if (cssClasses.isEmpty()) return "";
        return " class=\"" + String.join(" ", cssClasses) + "\"";
    }
    
    @Override
    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("<").append(tagName).append(getClassString());
        
        if (closingType.equals("single")) {
            sb.append("/>");
        } else {
            sb.append(">");
            for (LightNode child : children) {
                sb.append(child.render());
            }
            sb.append("</").append(tagName).append(">");
        }
        return sb.toString();
    }
    
    @Override
    public String renderInner() {
        if (closingType.equals("single")) return "";
        StringBuilder sb = new StringBuilder();
        for (LightNode child : children) {
            sb.append(child.render());
        }
        return sb.toString();
    }
}

class ConsoleLogger implements EventListener {
    private String name;
    
    public ConsoleLogger(String name) {
        this.name = name;
    }
    
    @Override
    public void update(String eventType, String data) {
        System.out.println("   📝 Логер '" + name + "': [" + eventType + "] " + data);
    }
}

class AlertListener implements EventListener {
    @Override
    public void update(String eventType, String data) {
        System.out.println("   ⚠️ ALERT: " + eventType + "! " + data);
    }
}

public class Task3_Observer {
    public static void main(String[] args) {
        System.out.println("=== ЗАВДАННЯ 3: Спостерігач ===\n");
        
        LightElementNode button = new LightElementNode("button", "inline", "paired");
        button.addClass("btn");
        button.addChild(new LightTextNode("Натисни мене!"));
        
        button.addEventListener("click", new ConsoleLogger("Logger1"));
        button.addEventListener("click", new ConsoleLogger("Logger2"));
        button.addEventListener("click", new AlertListener());
        button.addEventListener("mouseover", new ConsoleLogger("MouseTracker"));
        
        System.out.println("\n--- Симуляція подій ---");
        button.click();
        button.mouseOver();
        
        System.out.println("\n✅ Observer працює!");
    }
}
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

interface ImageLoadingStrategy {
    byte[] loadImage(String href);
    String getSourceType();
}

class LocalFileStrategy implements ImageLoadingStrategy {
    @Override
    public byte[] loadImage(String href) {
        try {
            String path = href.replace("file://", "");
            byte[] data = Files.readAllBytes(Paths.get(path));
            System.out.println("📁 Локальний файл: " + path);
            return data;
        } catch (IOException e) {
            System.out.println("❌ Помилка: " + e.getMessage());
            return new byte[0];
        }
    }
    
    @Override
    public String getSourceType() {
        return "локальний файл";
    }
}

class NetworkFileStrategy implements ImageLoadingStrategy {
    @Override
    public byte[] loadImage(String href) {
        try {
            URL url = new URL(href);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try (InputStream input = conn.getInputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = input.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                }
            }
            System.out.println("🌐 Мережевий файл: " + href);
            return output.toByteArray();
        } catch (IOException e) {
            System.out.println("❌ Помилка: " + e.getMessage());
            return new byte[0];
        }
    }
    
    @Override
    public String getSourceType() {
        return "мережевий ресурс";
    }
}

class AutoDetectStrategy implements ImageLoadingStrategy {
    private ImageLoadingStrategy currentStrategy;
    
    @Override
    public byte[] loadImage(String href) {
        if (href.startsWith("http://") || href.startsWith("https://")) {
            currentStrategy = new NetworkFileStrategy();
            System.out.println("🔍 Автовизначення: мережа");
        } else {
            currentStrategy = new LocalFileStrategy();
            System.out.println("🔍 Автовизначення: локальний");
        }
        return currentStrategy.loadImage(href);
    }
    
    @Override
    public String getSourceType() {
        return currentStrategy != null ? currentStrategy.getSourceType() : "невідомо";
    }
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
    private List<LightNode> children;
    
    public LightElementNode(String tagName, String displayType, String closingType) {
        this.tagName = tagName;
        this.children = new ArrayList<>();
    }
    
    public void addChild(LightNode child) {
        children.add(child);
    }
    
    @Override
    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("<").append(tagName).append(">");
        for (LightNode child : children) {
            sb.append(child.render());
        }
        sb.append("</").append(tagName).append(">");
        return sb.toString();
    }
    
    @Override
    public String renderInner() {
        StringBuilder sb = new StringBuilder();
        for (LightNode child : children) {
            sb.append(child.render());
        }
        return sb.toString();
    }
}

class ImageElement extends LightNode {
    private String href;
    private String alt;
    private ImageLoadingStrategy strategy;
    
    public ImageElement(String href, String alt) {
        this.href = href;
        this.alt = alt;
        this.strategy = new AutoDetectStrategy();
    }
    
    public void setStrategy(ImageLoadingStrategy strategy) {
        this.strategy = strategy;
    }
    
    @Override
    public String render() {
        byte[] data = strategy.loadImage(href);
        return "<img src=\"" + href + "\" alt=\"" + alt + "\" data-size=\"" + data.length + "\" />";
    }
    
    @Override
    public String renderInner() {
        return "";
    }
}

public class Task4_Strategy {
    public static void main(String[] args) {
        System.out.println("=== ЗАВДАННЯ 4: Стратегія ===\n");
        
        LightElementNode container = new LightElementNode("div", "block", "paired");
        container.addChild(new LightTextNode("Галерея зображень"));
        
        System.out.println("--- Локальне зображення ---");
        ImageElement localImg = new ImageElement("file://C:/temp/photo.jpg", "Фото");
        container.addChild(localImg);
        
        System.out.println("\n--- Мережеве зображення ---");
        ImageElement webImg = new ImageElement("https://example.com/image.png", "Картинка");
        container.addChild(webImg);
        
        System.out.println("\n📄 HTML:");
        System.out.println(container.render());
        
        System.out.println("\n✅ Strategy працює!");
    }
}
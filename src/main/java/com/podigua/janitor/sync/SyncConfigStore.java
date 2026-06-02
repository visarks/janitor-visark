package com.podigua.janitor.sync;

import com.podigua.path.Paths;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class SyncConfigStore {
    private static final String FILE_NAME = "sync-configs.xml";

    private static Path configPath() {
        Path dir = Path.of(Paths.appData(), "janitor");
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return dir.resolve(FILE_NAME);
    }

    public static ObservableList<SyncConfig> load() {
        ObservableList<SyncConfig> configs = FXCollections.observableArrayList();
        File file = configPath().toFile();
        if (!file.exists()) {
            return configs;
        }
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            NodeList nodes = doc.getElementsByTagName("config");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                SyncConfig config = new SyncConfig();
                config.setId(el.getAttribute("id"));
                config.setName(getText(el, "name"));
                config.setSourcePath(getText(el, "sourcePath"));
                config.setTargetPath(getText(el, "targetPath"));
                config.setSyncType(getText(el, "syncType"));
                NodeList rules = el.getElementsByTagName("rule");
                for (int j = 0; j < rules.getLength(); j++) {
                    config.getExcludeRules().add(rules.item(j).getTextContent());
                }
                configs.add(config);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return configs;
    }

    public static void save(ObservableList<SyncConfig> configs) {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element root = doc.createElement("configs");
            doc.appendChild(root);
            for (SyncConfig config : configs) {
                Element el = doc.createElement("config");
                el.setAttribute("id", config.getId());
                el.appendChild(textElement(doc, "name", config.getName()));
                el.appendChild(textElement(doc, "sourcePath", config.getSourcePath()));
                el.appendChild(textElement(doc, "targetPath", config.getTargetPath()));
                el.appendChild(textElement(doc, "syncType", config.getSyncType()));
                Element rulesEl = doc.createElement("excludeRules");
                for (String rule : config.getExcludeRules()) {
                    rulesEl.appendChild(textElement(doc, "rule", rule));
                }
                el.appendChild(rulesEl);
                root.appendChild(el);
            }
            var transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            transformer.transform(new DOMSource(doc), new StreamResult(configPath().toFile()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String getText(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        return list.getLength() > 0 ? list.item(0).getTextContent() : "";
    }

    private static Element textElement(Document doc, String tag, String text) {
        Element el = doc.createElement(tag);
        el.setTextContent(text != null ? text : "");
        return el;
    }
}

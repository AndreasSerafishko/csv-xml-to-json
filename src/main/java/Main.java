import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        // === CSV → JSON ===
        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};
        List<Employee> employeesFromCsv = parseCSV(columnMapping, "data.csv");
        writeString(listToJson(employeesFromCsv), "data.json");

        // === XML → JSON ===
        List<Employee> employeesFromXml = parseXML("data.xml");
        writeString(listToJson(employeesFromXml), "data2.json");
    }

    // --- CSV Parser ---
    public static List<Employee> parseCSV(String[] columnMapping, String fileName) {
        try (Reader reader = new FileReader(fileName)) {
            ColumnPositionMappingStrategy<Employee> strategy = new ColumnPositionMappingStrategy<>();
            strategy.setType(Employee.class);
            strategy.setColumnMapping(columnMapping);

            return new CsvToBeanBuilder<Employee>(reader)
                    .withMappingStrategy(strategy)
                    .withSkipLines(0)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse();
        } catch (IOException e) {
            System.err.println("Ошибка при чтении CSV: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // --- XML Parser ---
    public static List<Employee> parseXML(String fileName) {
        List<Employee> employees = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(fileName));
            doc.getDocumentElement().normalize();

            NodeList staff = doc.getDocumentElement().getChildNodes();
            for (int i = 0; i < staff.getLength(); i++) {
                Node node = staff.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element empElem = (Element) node;
                    long id = Long.parseLong(getTagValue("идентификатор", empElem));
                    String firstName = getTagValue("имя", empElem);
                    String lastName = getTagValue("фамилия", empElem);
                    String country = getTagValue("страна", empElem);
                    int age = Integer.parseInt(getTagValue("возраст", empElem));
                    employees.add(new Employee(id, firstName, lastName, country, age));
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка при чтении XML: " + e.getMessage());
            e.printStackTrace();
        }
        return employees;
    }

    private static String getTagValue(String tag, Element element) {
        NodeList nodeList = element.getElementsByTagName(tag).item(0).getChildNodes();
        Node node = nodeList.item(0);
        return (node != null) ? node.getNodeValue() : "";
    }

    // --- JSON Utils ---
    public static String listToJson(List<Employee> list) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Type listType = new TypeToken<List<Employee>>(){}.getType();
        return gson.toJson(list, listType);
    }

    public static void writeString(String json, String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(json);
            writer.flush();
        } catch (IOException e) {
            System.err.println("Ошибка записи файла: " + e.getMessage());
        }
    }
}

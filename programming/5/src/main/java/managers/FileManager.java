package managers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import utility.Route;

import java.io.*;
import java.util.TreeSet;

public class FileManager {
    private final String fileName;
    private final XmlMapper xmlMapper;

    public FileManager(String fileName) {
        this.fileName = fileName;
        this.xmlMapper = new XmlMapper();
        //connection module for work with LocalDateTime
        this.xmlMapper.registerModule(new JavaTimeModule());
        //Jackson ignores unknown properties
        this.xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    }

    public TreeSet<Route> read(String fileName) throws IOException {
        try (FileInputStream fileInputStream = new FileInputStream(fileName);
        InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream)
        ) {
            return xmlMapper.readValue(inputStreamReader, new TypeReference<TreeSet<Route>>() {});
        } catch (FileNotFoundException e) {
            System.out.println("Файл не найден. Создана пустая коллекция.");
            return new TreeSet<>();
        } catch (com.fasterxml.jackson.core.JsonParseException | com.fasterxml.jackson.databind.JsonMappingException e) {
            System.out.println("Ошибка: Файл " + fileName + " поврежден.");
            System.out.println("Подробности: " + e.getMessage());
            System.out.println("Коллекция не была загружена.");
            return new TreeSet<>();
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла." + e.getMessage());
            return new TreeSet<>();
        }
    }

    public void write(TreeSet<Route> treeSet) {
        try (PrintWriter printWriter = new PrintWriter(new File(fileName))
        ) {
            //Collection on pretty string
            String xml = xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(treeSet);
            printWriter.write(xml);
        } catch (IOException e) {
            System.out.println("Ошибка записи в файл." + e.getMessage());
        }
    }
}
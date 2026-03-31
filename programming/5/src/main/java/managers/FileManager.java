package managers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import utility.Route;

import java.io.*;
import java.util.Collection;
import java.util.TreeSet;

public class FileManager {
    private final String fileName;
    private final XmlMapper xmlMapper;
    private PrintManager printer;

    public FileManager(String fileName, PrintManager printer) {
        this.fileName = fileName;
        this.printer = printer;
        this.xmlMapper = new XmlMapper();
        //connection module for work with LocalDateTime
        this.xmlMapper.registerModule(new JavaTimeModule());
        this.xmlMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        //Jackson ignores unknown properties
        this.xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    }

    public TreeSet<Route> read(String fileName) throws IOException {
        try (FileInputStream fileInputStream = new FileInputStream(fileName);
        InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream)
        ) {
            return xmlMapper.readValue(inputStreamReader, new TypeReference<TreeSet<Route>>() {});
        } catch (FileNotFoundException e) {
            printer.println
("Файл не найден. Создана пустая коллекция.");
            return new TreeSet<>();
        } catch (com.fasterxml.jackson.core.JsonParseException | com.fasterxml.jackson.databind.JsonMappingException e) {
            printer.println
("Ошибка: Файл " + fileName + " поврежден.");
            printer.println
("Подробности: " + e.getMessage());
            printer.println
("Коллекция не была загружена.");
            return new TreeSet<>();
        } catch (IOException e) {
            printer.println
("Ошибка чтения файла." + e.getMessage());
            return new TreeSet<>();
        }
    }

    public void write(Collection<Route> collection) {
        try (PrintWriter printWriter = new PrintWriter(new File(fileName))
        ) {
            //Collection on pretty string
            String xml = xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(collection);
            printWriter.write(xml);
            printWriter.flush();
        } catch (IOException e) {
            printer.println
("Ошибка записи в файл." + e.getMessage());
        }
    }
}
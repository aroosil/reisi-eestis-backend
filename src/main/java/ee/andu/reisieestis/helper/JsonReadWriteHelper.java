package ee.andu.reisieestis.helper;

import org.springframework.stereotype.Controller;
import org.springframework.util.ResourceUtils;

import java.io.*;

@Controller
public class JsonReadWriteHelper {

    private final String path = "src/main/price_logs/";

    public void writeJsonToFile(String jsonString, String fileName) {
        String fileWithPath = path + fileName + ".json";
        try {
            File file = ResourceUtils.getFile(fileWithPath);
            if (!file.exists()) {
                file = new File(fileWithPath);
            }
            FileWriter fileWriter = new FileWriter(file);
            fileWriter.write(jsonString);
            fileWriter.close();
            System.out.println("File written to: " + file.getAbsolutePath());

        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String readJsonFromFile(String fileName) throws FileNotFoundException {
        String fileWithPath = path + fileName + ".json";
        String jsonString = "";
        File file = ResourceUtils.getFile(fileWithPath);
        try {
            FileReader fileReader = new FileReader(file);
            jsonString = fileReader.toString();
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to open file");
        }
        return jsonString;
    }

    public void deleteJsonFromFile(String fileName) {
        try {
            File file = ResourceUtils.getFile(fileName);
            if (file.exists()) {
                file.delete();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}

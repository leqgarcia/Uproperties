// Test file to verify .rc support
// This can be deleted after testing

import com.cims.uprops.PropertiesEditorPanel;

public class TestRC {
    public static void main(String[] args) {
        try {
            // Test with .rc file
            PropertiesEditorPanel panel1 = new PropertiesEditorPanel("test.rc", "schema01.json");
            System.out.println("RC file support: " + panel1.wasLoadedFromInfo());
            
            // Test with .info file
            PropertiesEditorPanel panel2 = new PropertiesEditorPanel("test.info", "schema01.json");
            System.out.println("Info file support: " + panel2.wasLoadedFromInfo());
            
            // Test with .json file
            PropertiesEditorPanel panel3 = new PropertiesEditorPanel("test.json", "schema01.json");
            System.out.println("JSON file support: " + panel3.wasLoadedFromInfo());
            
        } catch (Exception e) {
            System.out.println("Expected error for non-existent files: " + e.getMessage());
        }
    }
}
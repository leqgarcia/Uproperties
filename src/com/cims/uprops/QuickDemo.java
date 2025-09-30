package com.cims.uprops;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

import com.cims.uprops.PropertiesEditorConfig.PropertiesEditorConfigBuilder;
import com.cims.uprops.types.PropertyTypes;

import java.awt.Dimension;

// Import PropertiesEditor and PropertiesTreeTableModel if they exist in your project
 

public class QuickDemo {



  public static void main(String[] args) {
    JFrame frame = new JFrame();
    frame.setTitle("Properties Editor Demo");
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.setMinimumSize(new Dimension(600, 400));
    frame.setLocationRelativeTo(null);

    
        PropertiesEditorConfigBuilder configBuilder = PropertiesEditorConfig.builder();

        // Add basic types
        configBuilder.addType(new PropertyTypes.MapType("Object"));
        configBuilder.addDefaultType(new PropertyTypes.StringType("String", ""));
        configBuilder.addType(new PropertyTypes.BooleanType("Boolean", true));
        configBuilder.addType(new PropertyTypes.DoubleType("Double", 0.0));
        configBuilder.addType(new PropertyTypes.IntegerType("Integer", 0));
        configBuilder.addType(new PropertyTypes.LongType("Long", 0L));

        // Load dropdown configurations from Schema.json
        try {
            configBuilder.loadDropdownsFromSchema("Schema01.json");
        } catch (Exception e) {
            System.err.println("Failed to load schema (continuing without): " + e.getMessage());
        }

        // Build configuration
        PropertiesEditorConfig config = configBuilder.build();

        try {
            PropertiesEditorPanel propsEditPanel = new PropertiesEditorPanel(config, "sample-config.info");
            PropertiesTreeTableModel treeTableModel = propsEditPanel.getTreeTableModel();
            treeTableModel.addTreeModelListener(new javax.swing.event.TreeModelListener() {
                @Override
                public void treeNodesChanged(javax.swing.event.TreeModelEvent e) {}
                @Override
                public void treeNodesInserted(javax.swing.event.TreeModelEvent e) {}
                @Override
                public void treeNodesRemoved(javax.swing.event.TreeModelEvent e) {}
                @Override
                public void treeStructureChanged(javax.swing.event.TreeModelEvent e) {}
            });
            frame.add(propsEditPanel);
        } catch (Exception e) {
            System.err.println("Failed to create JSON panel: " + e.getMessage());
            e.printStackTrace();
        }





    frame.setVisible(true);
  }

}
package com.cims.uprops;

import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

// Import PropertiesEditor and PropertiesTreeTableModel if they exist in your project
 

public class QuickDemo {



  public static void main(String[] args) {
    JFrame frame = new JFrame();
    frame.setTitle("Properties Editor Demo");
    frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    frame.setSize(500 , 900);
    frame.setLocationRelativeTo(null);
    frame.setAlwaysOnTop(true);
    frame.toFront();
            
            PropertiesEditorPanel propsEditPanel;
            try {
              propsEditPanel = new PropertiesEditorPanel("C:\\data\\ucam\\Jobs\\ABC\\2\\info.rc", "C:\\Users\\luis2\\Documents\\code\\Uproperties\\schema01.json");
              frame.add(propsEditPanel); 
            } catch (IOException e) {
              // TODO Auto-generated catch block
              e.printStackTrace();
            }



    frame.setVisible(true);
  }

}
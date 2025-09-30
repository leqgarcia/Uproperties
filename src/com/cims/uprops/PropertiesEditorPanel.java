/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.cims.uprops;
 
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import javax.swing.JButton; 
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableColumnModel;
import javax.swing.tree.TreePath;
 

/**
 *
 * @author luis2
 */
public class PropertiesEditorPanel extends javax.swing.JPanel {

  
	private final PropertiesTreeTable treeTable;

	private final PropertiesTreeTableModel treeTableModel;

	public JButton reloadButton;

	public JButton saveButton;

	private final String infoFilename;
	private final String jsonFilename;
	private final ObjectMapper objectMapper;
	private final boolean wasLoadedFromInfo;

	public PropertiesEditorPanel(String infoFilename, String schemaFilename) throws IOException {

		// Build configuration with schema
		PropertiesEditorConfig.PropertiesEditorConfigBuilder configBuilder = PropertiesEditorConfig.builder();

		// Add basic types
		configBuilder.addType(new com.cims.uprops.types.PropertyTypes.MapType("Object"));
		configBuilder.addDefaultType(new com.cims.uprops.types.PropertyTypes.StringType("String", ""));
		configBuilder.addType(new com.cims.uprops.types.PropertyTypes.BooleanType("Boolean", true));
		configBuilder.addType(new com.cims.uprops.types.PropertyTypes.DoubleType("Double", 0.0));
		configBuilder.addType(new com.cims.uprops.types.PropertyTypes.IntegerType("Integer", 0));
		configBuilder.addType(new com.cims.uprops.types.PropertyTypes.LongType("Long", 0L));

		// Load dropdown configurations from Schema.json
		if (schemaFilename != null && !schemaFilename.isEmpty()) {
			try {
				configBuilder.loadDropdownsFromSchema(schemaFilename);
			} catch (Exception e) {
				System.err.println("Failed to load schema (continuing without): " + e.getMessage());
			}
		}

		// Build configuration
		PropertiesEditorConfig config = configBuilder.build();
		
		this.infoFilename = infoFilename;
		
		// Determine if we loaded from a .info or .rc file
		this.wasLoadedFromInfo = infoFilename.toLowerCase().endsWith(".info") || infoFilename.toLowerCase().endsWith(".rc");
		
		// Calculate JSON filename from info filename
		if (infoFilename.toLowerCase().endsWith(".info")) {
			// Replace .info extension with .json
			this.jsonFilename = infoFilename.substring(0, infoFilename.length() - 5) + ".json";
		} else if (infoFilename.toLowerCase().endsWith(".rc")) {
			// Replace .rc extension with .json
			this.jsonFilename = infoFilename.substring(0, infoFilename.length() - 3) + ".json";
		} else {
			// If it doesn't end with .info or .rc, just add .json
			this.jsonFilename = infoFilename + ".json";
		}
		
		this.objectMapper = new ObjectMapper();
		objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

		setLayout(new GridBagLayout());

		// Load data from info file
		Object infoData = loadInfoData();
		this.treeTableModel = new PropertiesTreeTableModel(config, infoData);
		treeTable = new PropertiesTreeTable(treeTableModel.getConfig(), treeTableModel);

		treeTable.addTreeSelectionListener(e -> updateButtons());

		// clear the selection, when clicking on an empty area of the table;
		// see here: http://stackoverflow.com/a/43443397
		treeTable.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				TreePath path = treeTable.getPathForLocation(e.getX(), e.getY());
				if (path == null) {

					treeTable.clearSelection();

					ListSelectionModel selectionModel = treeTable.getSelectionModel();
					selectionModel.setAnchorSelectionIndex(-1);
					selectionModel.setLeadSelectionIndex(-1);

					TableColumnModel columnModel = treeTable.getColumnModel();
					columnModel.getSelectionModel().setAnchorSelectionIndex(-1);
					columnModel.getSelectionModel().setLeadSelectionIndex(-1);

				}
			}
		});

		treeTable.expandAll();

		// GridBagConstraints c = new GridBagConstraints();
		// c.fill = GridBagConstraints.BOTH;
		// c.gridx = 0;
		// c.gridy = 0;
		// c.weightx = 1;
		// c.weighty = 1;
		// add(new JScrollPane(treeTable), c);

		// c.fill = GridBagConstraints.NONE;
		// c.anchor = GridBagConstraints.NORTHWEST;
		// c.gridx++;
		// c.weightx = 0;
		// add(createButtons(), c);

		// updateButtons();
    initComponents();
		configButtons();
		remove(jScrollPane1);
		lblFileName.setText(new File(infoFilename).getAbsolutePath());
		add(new JScrollPane(treeTable), java.awt.BorderLayout.CENTER);

	}  


  
  // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
  private void initComponents() {

    lblFileName = new javax.swing.JLabel();
    jScrollPane1 = new javax.swing.JScrollPane();
    jTable1 = new javax.swing.JTable();
    jPanel1 = new javax.swing.JPanel();
    cmdReload = new javax.swing.JButton();
    cmdSave = new javax.swing.JButton();

    setLayout(new java.awt.BorderLayout());

    lblFileName.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
    lblFileName.setText("jLabel1");
    lblFileName.setBorder(javax.swing.BorderFactory.createTitledBorder("Scripting Variables"));
    add(lblFileName, java.awt.BorderLayout.NORTH);

    jScrollPane1.setViewportView(jTable1);

    add(jScrollPane1, java.awt.BorderLayout.CENTER);

    jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5));
    jPanel1.setLayout(new java.awt.BorderLayout());

    cmdReload.setText("Reload");
    cmdReload.setPreferredSize(new java.awt.Dimension(80, 45));
    cmdReload.addActionListener(new java.awt.event.ActionListener() {
      public void actionPerformed(java.awt.event.ActionEvent evt) {
        cmdReloadActionPerformed(evt);
      }
    });
    jPanel1.add(cmdReload, java.awt.BorderLayout.WEST);

    cmdSave.setText("Save");
    cmdSave.setPreferredSize(new java.awt.Dimension(80, 45));
    jPanel1.add(cmdSave, java.awt.BorderLayout.EAST);

    add(jPanel1, java.awt.BorderLayout.PAGE_END);
  }// </editor-fold>//GEN-END:initComponents

  private void cmdReloadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmdReloadActionPerformed
    // TODO add your handling code here:
  }//GEN-LAST:event_cmdReloadActionPerformed


	private void updateButtons() {
		// Always enable save button for JSON operations
		cmdSave.setEnabled(true);
		// Always enable reload button
		cmdReload.setEnabled(true);
	}

	private void configButtons() {

		cmdReload.addActionListener(e -> {
			try {
				// Check if JSON file exists first, if so reload from it
				File jsonFile = new File(jsonFilename);
				if (jsonFile.exists()) {
					System.out.println("Reloading data from JSON file: " + jsonFilename);
					reloadFromJsonFile();
				} else {
					System.out.println("Reloading from info file: " + infoFilename);
					reloadFromFile();
				}
				System.out.println("Data reloaded successfully!");
			} catch (IOException ex) {
				System.err.println("Failed to reload file: " + ex.getMessage());
				ex.printStackTrace();
			}
		});
		cmdSave.addActionListener(e -> {
			try {
				if (wasLoadedFromInfo) {
					System.out.println("Saving data to .info/.rc format: " + infoFilename);
					saveInfoData(treeTableModel.getData());
					System.out.println("Data saved successfully to .info/.rc file!");
				} else {
					System.out.println("Saving data to JSON format: " + jsonFilename);
					saveJsonData(treeTableModel.getData());
					System.out.println("Data saved successfully to JSON file!");
				}
				// Clear the edited nodes tracking after successful save
				treeTable.clearEditedNodes();
			} catch (IOException ex) {
				System.err.println("Failed to save file: " + ex.getMessage());
				ex.printStackTrace();
			}
		});
		

	}
	
	/**
	 * @return The model.
	 */
	public PropertiesTreeTableModel getTreeTableModel() {
		return treeTableModel;
	}
	
	/**
	 * @return The tree table.
	 */
	public PropertiesTreeTable getTreeTable() {
		return treeTable;
	}

	/**
	 * Loads data from the .info or .rc file.
	 * @return The loaded data as a Map or other object
	 * @throws IOException if the file cannot be read or parsed
	 */
	private Object loadInfoData() throws IOException {
		File file = new File(infoFilename);
		if (!file.exists()) {
			throw new IOException("Info file not found: " + infoFilename);
		}
		
		try (FileReader reader = new FileReader(file)) {
			// Check if it's a JSON file by extension or try to parse as JSON
			if (infoFilename.toLowerCase().endsWith(".json")) {
				// Read as JSON
				@SuppressWarnings("unchecked")
				Map<String, Object> data = objectMapper.readValue(reader, Map.class);
				return data;
			} else {
				// Try to parse as JSON first, if that fails, treat as properties or other format
				try {
					@SuppressWarnings("unchecked")
					Map<String, Object> data = objectMapper.readValue(file, Map.class);
					return data;
				} catch (Exception jsonEx) {
					// If JSON parsing fails, try to load as properties file
					return loadAsProperties(file);
				}
			}
		}
	}

	/**
	 * Loads a file as properties and converts to Map structure while preserving order.
	 * @param file The file to load
	 * @return Map representation of the properties in file order
	 * @throws IOException if the file cannot be read
	 */
	private Object loadAsProperties(File file) throws IOException {
		// Use LinkedHashMap to preserve insertion order
		Map<String, Object> result = new LinkedHashMap<>();
				
		try (java.io.BufferedReader reader = new java.io.BufferedReader(new FileReader(file))) {
			String line;
			int lineNumber = 0;
			while ((line = reader.readLine()) != null) {
				lineNumber++;
				// Skip empty lines and comments
				line = line.trim();
				if (line.isEmpty() || line.startsWith("#") || line.startsWith("!")) {
					continue;
				}
				
				// Find the first '=' or ':' character that's not escaped
				int separatorIndex = -1;
				for (int i = 0; i < line.length(); i++) {
					char c = line.charAt(i);
					if (c == '=' || c == ':') {
						// Check if it's escaped (preceded by odd number of backslashes)
						int backslashCount = 0;
						for (int j = i - 1; j >= 0 && line.charAt(j) == '\\'; j--) {
							backslashCount++;
						}
						if (backslashCount % 2 == 0) { // Not escaped
							separatorIndex = i;
							break;
						}
					}
				}
				
				if (separatorIndex > 0) {
					String key = line.substring(0, separatorIndex).trim();
					String value = line.substring(separatorIndex + 1).trim();
					
					// Unescape the key and value
					key = unescapePropertyString(key);
					value = unescapePropertyString(value);
					
					// Try to convert to appropriate type
					result.put(key, convertValue(value));

				}
			}
		}
		
		
		return result;
	}
	
	/**
	 * Unescapes a property string according to Java properties format.
	 * @param str The string to unescape
	 * @return The unescaped string
	 */
	private String unescapePropertyString(String str) {
		if (str == null || str.isEmpty()) {
			return str;
		}
		
		StringBuilder result = new StringBuilder();
		for (int i = 0; i < str.length(); i++) {
			char c = str.charAt(i);
			if (c == '\\' && i + 1 < str.length()) {
				char next = str.charAt(i + 1);
				switch (next) {
					case 'n':
						result.append('\n');
						i++; // Skip the next character
						break;
					case 'r':
						result.append('\r');
						i++; // Skip the next character
						break;
					case 't':
						result.append('\t');
						i++; // Skip the next character
						break;
					case 'f':
						result.append('\f');
						i++; // Skip the next character
						break;
					case '\\':
						result.append('\\');
						i++; // Skip the next character
						break;
					case '=':
					case ':':
					case ' ':
					case '#':
					case '!':
						result.append(next);
						i++; // Skip the next character
						break;
					default:
						// For other escaped characters, keep the backslash
						result.append(c);
						break;
				}
			} else {
				result.append(c);
			}
		}
		return result.toString();
	}

	/**
	 * Converts string values to appropriate types (boolean, number, or string).
	 * @param value The string value to convert
	 * @return The converted value
	 */
	private Object convertValue(String value) {
		if (value == null) return "";
		
		// Try boolean
		if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
			return Boolean.parseBoolean(value);
		}
		
		// Try integer
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException e) {
			// Not an integer, try double
			try {
				return Double.parseDouble(value);
			} catch (NumberFormatException e2) {
				// Not a number, return as string
				return value;
			}
		}
	}

	/**
	 * Saves the current data to the JSON file.
	 * @param data The data to save
	 * @throws IOException if the file cannot be written
	 */
	private void saveJsonData(Object data) throws IOException {
		File file = new File(jsonFilename);
		
		// Create parent directories if they don't exist
		File parentDir = file.getParentFile();
		if (parentDir != null && !parentDir.exists()) {
			parentDir.mkdirs();
		}
		
		try (FileWriter writer = new FileWriter(file)) {
			objectMapper.writeValue(writer, data);
		}
	}

	/**
	 * Saves the current data to the .info or .rc file in properties format.
	 * @param data The data to save
	 * @throws IOException if the file cannot be written
	 */
	private void saveInfoData(Object data) throws IOException {
		File file = new File(infoFilename);
		
		// Create parent directories if they don't exist
		File parentDir = file.getParentFile();
		if (parentDir != null && !parentDir.exists()) {
			parentDir.mkdirs();
		}
		
		// Get data in table row order instead of using the original data structure
		java.util.Map<String, Object> orderedData = getDataInTableOrder();
		
		// Write properties manually to preserve order
		try (FileWriter writer = new FileWriter(file)) {
			writer.write("#Properties saved from Uproperties editor\n");
			writer.write("#" + new java.util.Date().toString() + "\n");
			
			for (java.util.Map.Entry<String, Object> entry : orderedData.entrySet()) {
				String key = escapePropertyKey(entry.getKey());
				String value = formatValueWithPrecision(entry.getValue());
				value = escapePropertyValue(value);
				writer.write(key + "=" + value + "\n");
			}
		}
	}
	
	/**
	 * Gets the data from the tree table in the order that rows appear in the UI.
	 * @return LinkedHashMap with properties in table row order
	 */
	private java.util.Map<String, Object> getDataInTableOrder() {
		java.util.Map<String, Object> orderedData = new LinkedHashMap<>();
		
		// Get the current model from the tree table (important after reload)
		PropertiesTreeTableModel currentModel = (PropertiesTreeTableModel) treeTable.getTreeTableModel();
		
		// Get the root node from the current model
		com.cims.uprops.types.PropertyNode rootNode = (com.cims.uprops.types.PropertyNode) currentModel.getRoot();
		
		// Iterate through child nodes in the order they appear in the table
		for (int i = 0; i < rootNode.getChildCount(); i++) {
			com.cims.uprops.types.PropertyNode childNode = (com.cims.uprops.types.PropertyNode) rootNode.getChildAt(i);
			String key = childNode.getKey();
			Object value = childNode.toObject();
			orderedData.put(key, value);
		}
		
		return orderedData;
	}
	
	/**
	 * Formats a value with proper precision, especially for double numbers.
	 * @param value The value to format
	 * @return The formatted string representation
	 */
	private String formatValueWithPrecision(Object value) {
		if (value == null) {
			return "";
		}
		
		if (value instanceof Double) {
			// Use DecimalFormat to preserve all significant digits without scientific notation
			java.text.DecimalFormat df = new java.text.DecimalFormat("#.###################");
			df.setGroupingUsed(false);
			return df.format((Double) value);
		} else if (value instanceof Float) {
			// Similar treatment for Float
			java.text.DecimalFormat df = new java.text.DecimalFormat("#.##########");
			df.setGroupingUsed(false);
			return df.format((Float) value);
		} else if (value instanceof java.math.BigDecimal) {
			// For BigDecimal, use toPlainString to avoid scientific notation
			return ((java.math.BigDecimal) value).toPlainString();
		} else {
			// For all other types, use toString
			return value.toString();
		}
	}
	
	/**
	 * Escapes a property key for the properties file format.
	 * @param key The key to escape
	 * @return The escaped key
	 */
	private String escapePropertyKey(String key) {
		if (key == null) return "";
		return key.replace("\\", "\\\\")
				  .replace("=", "\\=")
				  .replace(":", "\\:")
				  .replace(" ", "\\ ")
				  .replace("\t", "\\t")
				  .replace("\n", "\\n")
				  .replace("\r", "\\r");
	}
	
	/**
	 * Escapes a property value for the properties file format.
	 * @param value The value to escape
	 * @return The escaped value
	 */
	private String escapePropertyValue(String value) {
		if (value == null) return "";
		return value.replace("\\", "\\\\")
				    .replace("\n", "\\n")
				    .replace("\r", "\\r")
				    .replace("\t", "\\t");
	}

	/**
	 * Recursively flattens nested data structures into properties format.
	 * @param props The Properties object to populate
	 * @param prefix The current key prefix
	 * @param data The data to flatten
	 */
	private void flattenToProperties(java.util.Properties props, String prefix, Object data) {
		if (data instanceof java.util.Map) {
			@SuppressWarnings("unchecked")
			java.util.Map<String, Object> map = (java.util.Map<String, Object>) data;
			for (java.util.Map.Entry<String, Object> entry : map.entrySet()) {
				String key = entry.getKey();
				String fullKey = prefix.isEmpty() ? key : prefix + "." + key;
				Object value = entry.getValue();
				
				if (value instanceof java.util.Map || value instanceof java.util.List) {
					// Recursively flatten nested structures
					flattenToProperties(props, fullKey, value);
				} else {
					// Store primitive values
					props.setProperty(fullKey, value != null ? value.toString() : "");
				}
			}
		} else if (data instanceof java.util.List) {
			@SuppressWarnings("unchecked")
			java.util.List<Object> list = (java.util.List<Object>) data;
			for (int i = 0; i < list.size(); i++) {
				String fullKey = prefix + "[" + i + "]";
				Object value = list.get(i);
				
				if (value instanceof java.util.Map || value instanceof java.util.List) {
					// Recursively flatten nested structures
					flattenToProperties(props, fullKey, value);
				} else {
					// Store primitive values
					props.setProperty(fullKey, value != null ? value.toString() : "");
				}
			}
		} else {
			// Single value at root level
			props.setProperty(prefix, data != null ? data.toString() : "");
		}
	}

	/**
	 * Gets the info filename being used by this panel for loading.
	 * @return The info filename
	 */
	public String getInfoFilename() {
		return infoFilename;
	}

	/**
	 * Gets the JSON filename being used by this panel for saving.
	 * @return The JSON filename
	 */
	public String getJsonFilename() {
		return jsonFilename;
	}

	/**
	 * Returns true if the original file was a .info or .rc file.
	 * @return true if loaded from .info or .rc file, false otherwise
	 */
	public boolean wasLoadedFromInfo() {
		return wasLoadedFromInfo;
	}

	/**
	 * Reloads data from the .info file and updates the tree table.
	 * @throws IOException if the file cannot be read or parsed
	 */
	public void reloadFromFile() throws IOException {
		// Save current column widths
		int[] columnWidths = new int[treeTable.getColumnCount()];
		for (int i = 0; i < treeTable.getColumnCount(); i++) {
			columnWidths[i] = treeTable.getColumnModel().getColumn(i).getWidth();
		}
		
		// Clear any existing edit tracking
		treeTable.clearEditedNodes();
		
		// Load fresh data from file
		Object reloadedData = loadInfoData();
		
		// Create a completely new model with the same config but fresh data
		PropertiesTreeTableModel newModel = new PropertiesTreeTableModel(treeTableModel.getConfig(), reloadedData);
		
		// Replace the model in the tree table
		treeTable.setTreeTableModel(newModel);
		
		// Restore column widths
		for (int i = 0; i < Math.min(columnWidths.length, treeTable.getColumnCount()); i++) {
			if (i == 0) {
				// Keep Type column fixed at 29px
				treeTable.getColumnModel().getColumn(i).setPreferredWidth(29);
				treeTable.getColumnModel().getColumn(i).setMinWidth(29);
				treeTable.getColumnModel().getColumn(i).setMaxWidth(29);
			} else {
				treeTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
			}
		}
		
		treeTable.expandAll();
		
		// Force a complete repaint to ensure UI is updated
		treeTable.revalidate();
		treeTable.repaint();
	}

	/**
	 * Reloads data from the .json file and updates the tree table.
	 * @throws IOException if the file cannot be read or parsed
	 */
	public void reloadFromJsonFile() throws IOException {
		// Save current column widths
		int[] columnWidths = new int[treeTable.getColumnCount()];
		for (int i = 0; i < treeTable.getColumnCount(); i++) {
			columnWidths[i] = treeTable.getColumnModel().getColumn(i).getWidth();
		}
		
		// Clear any existing edit tracking
		treeTable.clearEditedNodes();
		
		// Load fresh data from JSON file
		Object reloadedData = loadJsonData();
		
		// Create a completely new model with the same config but fresh data
		PropertiesTreeTableModel newModel = new PropertiesTreeTableModel(treeTableModel.getConfig(), reloadedData);
		
		// Replace the model in the tree table
		treeTable.setTreeTableModel(newModel);
		
		// Restore column widths
		for (int i = 0; i < Math.min(columnWidths.length, treeTable.getColumnCount()); i++) {
			if (i == 0) {
				// Keep Type column fixed at 29px
				treeTable.getColumnModel().getColumn(i).setPreferredWidth(29);
				treeTable.getColumnModel().getColumn(i).setMinWidth(29);
				treeTable.getColumnModel().getColumn(i).setMaxWidth(29);
			} else {
				treeTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
			}
		}
		
		treeTable.expandAll();
		
		// Force a complete repaint to ensure UI is updated
		treeTable.revalidate();
		treeTable.repaint();
	}

	/**
	 * Loads JSON data from the JSON file.
	 * @return The loaded JSON data as a Map or other object
	 * @throws IOException if the file cannot be read or parsed
	 */
	private Object loadJsonData() throws IOException {
		File file = new File(jsonFilename);
		if (!file.exists()) {
			throw new IOException("JSON file not found: " + jsonFilename);
		}
		
		try (FileReader reader = new FileReader(file)) {
			// Read as generic Map to handle any JSON structure
			@SuppressWarnings("unchecked")
			Map<String, Object> data = objectMapper.readValue(reader, Map.class);
			return data;
		}
	}
  
  
  // Variables declaration - do not modify//GEN-BEGIN:variables
  private javax.swing.JButton cmdReload;
  private javax.swing.JButton cmdSave;
  private javax.swing.JPanel jPanel1;
  private javax.swing.JScrollPane jScrollPane1;
  private javax.swing.JTable jTable1;
  private javax.swing.JLabel lblFileName;
  // End of variables declaration//GEN-END:variables
}

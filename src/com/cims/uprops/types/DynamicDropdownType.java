package com.cims.uprops.types;

import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;

import org.jdesktop.swingx.autocomplete.ComboBoxCellEditor;
import org.jdesktop.swingx.renderer.DefaultTableRenderer;

import com.cims.uprops.types.PropertyTypes.PrimitiveType;

/**
 * A dynamic dropdown type that can be configured with a name and string options.
 * This replaces the need for enum types by providing a flexible dropdown with configurable options.
 * 
 * @author Generated
 */
public class DynamicDropdownType extends PrimitiveType<String> {
    
    private final String[] options;
    private final boolean editable;
    
    /**
     * Create a new DynamicDropdownType.
     * 
     * @param name The name to display in the UI
     * @param options Array of string options to show in the dropdown
     */
    public DynamicDropdownType(String name, String[] options) {
        this(name, options, false); // Default to non-editable
    }
    
    /**
     * Create a new DynamicDropdownType with editable option.
     * 
     * @param name The name to display in the UI
     * @param options Array of string options to show in the dropdown
     * @param editable Whether the dropdown should allow custom text input
     */
    public DynamicDropdownType(String name, String[] options, boolean editable) {
        super(String.class, name, options.length > 0 ? options[0] : "");
        this.options = options.clone(); // defensive copy
        this.editable = editable;
    }
    
    /**
     * Create a new DynamicDropdownType with a default name.
     * 
     * @param options Array of string options to show in the dropdown
     */
    public DynamicDropdownType(String[] options) {
        this("Dropdown", options, false);
    }
    
    /**
     * Create a new DynamicDropdownType with a default name and editable option.
     * 
     * @param options Array of string options to show in the dropdown
     * @param editable Whether the dropdown should allow custom text input
     */
    public DynamicDropdownType(String[] options, boolean editable) {
        this("Dropdown", options, editable);
    }
    
    /**
     * Get the available options for this dropdown.
     * 
     * @return Array of string options
     */
    public String[] getOptions() {
        return options.clone(); // defensive copy
    }
    
    @Override
    public TableCellRenderer getRenderer() {
        return new DefaultTableRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus,
                        row, column);
                
                // You can add custom rendering logic here if needed
                // For example, different colors for different values
                
                return component;
            }
        };
    }
    
    @Override
    public TableCellEditor getEditor() {
        JComboBox<String> comboBox = new JComboBox<>(options);
        comboBox.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 15));
        comboBox.setEditable(editable); // Use the editable setting
        return new ComboBoxCellEditor(comboBox);
    }
    
    /**
     * Check if this dropdown allows custom text input.
     * 
     * @return true if editable, false if restricted to predefined options
     */
    public boolean isEditable() {
        return editable;
    }
    
    /**
     * Validates if a given value is one of the valid options.
     * 
     * @param value The value to validate
     * @return true if the value is valid, false otherwise
     */
    public boolean isValidOption(String value) {
        if (value == null) {
            return false;
        }
        
        for (String option : options) {
            if (option.equals(value)) {
                return true;
            }
        }
        return false;
    }
}

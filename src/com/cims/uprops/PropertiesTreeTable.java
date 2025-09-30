package com.cims.uprops;

import java.awt.Color;
import java.awt.Component;
import java.awt.Rectangle;

import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreePath;

import org.jdesktop.swingx.JXTreeTable;
import org.jdesktop.swingx.autocomplete.ComboBoxCellEditor;
import org.jdesktop.swingx.decorator.HighlighterFactory;
import org.jdesktop.swingx.treetable.TreeTableCellEditor;

import com.cims.uprops.types.PropertyNode;
import com.cims.uprops.types.PropertyNode.ChildCount;
import com.cims.uprops.types.PropertyType;

/**
 * Properties tree table with read-only first two columns.
 * Only the third column (Value) is editable.
 */
@SuppressWarnings("serial")
public final class PropertiesTreeTable extends JXTreeTable {

	// Font size configuration - matches string editor font size
	private static final int EDITOR_FONT_SIZE = 18;
	private static final java.awt.Font EDITOR_FONT = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, EDITOR_FONT_SIZE);
	private static final java.awt.Font COMBO_FONT = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, EDITOR_FONT_SIZE);

	// Track which PropertyNodes have been edited
	private final java.util.Set<com.cims.uprops.types.PropertyNode> editedNodes = new java.util.HashSet<>();

	/**
	 * Makes keys which are not editable (for entries within lists) appear in a
	 * grey color.
	 */
	private final class KeyRenderer extends DefaultTreeCellRenderer {
		public KeyRenderer() {
			setOpenIcon(null);
			setClosedIcon(null);
			setLeafIcon(null);
			// Set font to match the string editor font size
			setFont(EDITOR_FONT);
		}

		@Override
		public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded,
				boolean leaf, int row, boolean hasFocus) {
			Component component = super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
			TreePath path = getPathForRow(row);
			if (path != null) {
				// Make all keys appear as read-only (grey)
				component.setForeground(Color.GRAY);
			}
			// Ensure font consistency
			component.setFont(EDITOR_FONT);
			return component;
		}
	}

	/**
	 * Read-only cell editor that prevents editing but maintains the editor interface.
	 * Used for columns 0 and 1 to make them non-editable.
	 */
	private final class ReadOnlyTreeTableCellEditor extends TreeTableCellEditor {
		private ReadOnlyTreeTableCellEditor(JTree tree) {
			super(tree);
		}

		@Override
		public boolean isCellEditable(java.util.EventObject anEvent) {
			return false; // Always non-editable
		}

		@Override
		public boolean stopCellEditing() {
			return true; // No editing to stop
		}
	}

	/**
	 * Renders the number of children in a collection row.
	 */
	private static final class ChildCountRenderer extends DefaultTableCellRenderer {
		@Override
		protected void setValue(Object value) {
			if (value instanceof ChildCount) {
				int count = ((ChildCount) value).count;
				setText("(" + count + " items)");
			} else {
				throw new IllegalArgumentException(
						"Expected value to be of type " + ChildCount.class + ", but was " + value.getClass());
			}
		}

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
				int row, int column) {
			Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			component.setForeground(Color.GRAY);
			return component;
		}
	}

	private final PropertiesEditorConfig config;

	private Class<?> editingClass;

	public PropertiesTreeTable(PropertiesEditorConfig config, PropertiesTreeTableModel model) {
		this.config = config;
		setEditable(true);
		setDragEnabled(false);
		setColumnSelectionAllowed(false);
		setHighlighters(HighlighterFactory.createAlternateStriping());
		setRowHeight(32);
    
		// Set table font to match editor font size
		setFont(EDITOR_FONT);

		// Set larger font for text field editors (String, Number editors)
		javax.swing.JTextField textField = new javax.swing.JTextField();
		textField.setFont(EDITOR_FONT);
		setDefaultEditor(String.class, new javax.swing.DefaultCellEditor(textField));
		
		// Create separate text field instances for each numeric type to ensure proper font handling
		javax.swing.JTextField doubleField = new javax.swing.JTextField();
		doubleField.setFont(EDITOR_FONT);
		setDefaultEditor(Double.class, new javax.swing.DefaultCellEditor(doubleField));
		
		javax.swing.JTextField floatField = new javax.swing.JTextField();
		floatField.setFont(EDITOR_FONT);
		setDefaultEditor(Float.class, new javax.swing.DefaultCellEditor(floatField));
		
		javax.swing.JTextField integerField = new javax.swing.JTextField();
		integerField.setFont(EDITOR_FONT);
		setDefaultEditor(Integer.class, new javax.swing.DefaultCellEditor(integerField));
		
		javax.swing.JTextField longField = new javax.swing.JTextField();
		longField.setFont(EDITOR_FONT);
		setDefaultEditor(Long.class, new javax.swing.DefaultCellEditor(longField));

		setTreeTableModel(model);
    
		// Configure column widths - Type column (index 0) should be 29 pixels wide
		if (getColumnModel().getColumnCount() > 0) {
			// Type column (first column) - 29 pixels wide
			getColumnModel().getColumn(0).setPreferredWidth(29);
			getColumnModel().getColumn(0).setMinWidth(29);
			getColumnModel().getColumn(0).setMaxWidth(29);
		}
    
		// Setup PropertyType combobox editor (though it won't be used since column 1 is read-only)
		JComboBox<PropertyType<?>> comboBox = new JComboBox<>(config.getTypes());
		comboBox.setFont(COMBO_FONT);
		ComboBoxCellEditor comboBoxCellEditor = new ComboBoxCellEditor(comboBox);
		setDefaultEditor(PropertyType.class, comboBoxCellEditor);

		setDefaultRenderer(ChildCount.class, new ChildCountRenderer());
		setTreeCellRenderer(new KeyRenderer());
	}

	@Override
	public boolean isCellEditable(int row, int column) {
		int modelColumn = convertColumnIndexToModel(column);
		// Only allow editing of the third column (Value column - index 2)
		return modelColumn == 2;
	}

	@Override
	public void setValueAt(Object value, int row, int column) {
		// Call the parent implementation first
		super.setValueAt(value, row, column);
		
		// If column 2 (Value column) was edited, mark this row as edited
		int modelColumn = convertColumnIndexToModel(column);
		if (modelColumn == 2) {
			// Get the PropertyNode for this row
			TreePath path = getPathForRow(row);
			if (path != null) {
				com.cims.uprops.types.PropertyNode node = (com.cims.uprops.types.PropertyNode) path.getLastPathComponent();
				editedNodes.add(node);
				
				// Force immediate repaint of the entire row
				SwingUtilities.invokeLater(() -> {
					// Repaint the specific row area
					Rectangle rowRect = getCellRect(row, 0, true);
					rowRect.width = getWidth();
					repaint(rowRect);
					
					// Also fire a table data changed event to ensure renderers are updated
					if (getModel() instanceof AbstractTableModel) {
						((AbstractTableModel) getModel()).fireTableRowsUpdated(row, row);
					}
				});
			}
		}
	}

	/**
	 * Clear the edited nodes tracking. Call this after saving or reloading.
	 */
	public void clearEditedNodes() {
		editedNodes.clear();
		repaint();
	}

	@Override
	public TableCellRenderer getCellRenderer(int row, int column) {
		editingClass = null;
		int modelColumn = convertColumnIndexToModel(column);
		if (modelColumn == 2) {
			editingClass = getModel().getValueAt(row, modelColumn).getClass();
			
			// Get the PropertyNode to access its key for name-based matching
			PropertyNode propertyNode = (PropertyNode) getPathForRow(row).getLastPathComponent();
			String propertyKey = propertyNode.getKey();
			
			// Use name-based matching for dropdowns, fall back to type matching
			PropertyType<?> type;
			if (propertyKey != null && editingClass == String.class) {
				type = config.getTypeByName(propertyKey, editingClass);
			} else {
				type = config.getTypeOrNull(editingClass);
			}
			
			if (type != null && type.getRenderer() != null) {
				return type.getRenderer();
			} else {
				return getDefaultRenderer(editingClass);
			}
		} else if (modelColumn == 0) {
			// For column 0 (Type column), show first two letters of type name since it's not editable
			return new DefaultTableCellRenderer() {
				@Override
				public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
						int row, int column) {
					String displayText = "";
					if (value instanceof PropertyType) {
						PropertyType<?> type = (PropertyType<?>) value;
						
						// Check if it's a combo/dropdown type
						if (type instanceof com.cims.uprops.types.DynamicDropdownType) {
							displayText = "op";
						} else {
							String typeName = type.toString(); // toString() returns the name
							if (typeName != null && typeName.length() >= 2) {
								displayText = typeName.substring(0, 2).toLowerCase();
							} else if (typeName != null && typeName.length() == 1) {
								displayText = typeName.toLowerCase();
							} else {
								displayText = "??";
							}
						}
					} else if (value != null) {
						String valueStr = value.toString();
						if (valueStr.length() >= 2) {
							displayText = valueStr.substring(0, 2).toLowerCase();
						} else if (valueStr.length() == 1) {
							displayText = valueStr.toLowerCase();
						} else {
							displayText = "??";
						}
					}
					
					Component component = super.getTableCellRendererComponent(table, displayText, isSelected, hasFocus, row, column);
					if (!isSelected) {
						component.setForeground(Color.GRAY);
					}
					// Left align the text for Type column
					if (component instanceof javax.swing.JLabel) {
						((javax.swing.JLabel) component).setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
					}
					return component;
				}
			};
		} else {
			// For column 1 (Variable), use custom renderer with red font color for edited rows
			return new DefaultTableCellRenderer() {
				@Override
				public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
						int row, int column) {
					Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
					
					// Check if this row has been edited
					TreePath path = getPathForRow(row);
					boolean isEdited = false;
					if (path != null) {
						com.cims.uprops.types.PropertyNode node = (com.cims.uprops.types.PropertyNode) path.getLastPathComponent();
						isEdited = editedNodes.contains(node);
					}
					
					if (isEdited) {
						// Always show red text for edited rows, even when selected
						component.setForeground(new Color(255, 0, 0)); // Bright red text
						
						// If selected, also set a contrasting background to ensure visibility
						if (isSelected) {
							// Use a light red background for selected edited rows
              component.setForeground(Color.YELLOW);
						}
					} else {
						// Reset to default colors for non-edited rows
						if (!isSelected) {
							component.setForeground(Color.BLACK);
							component.setBackground(Color.WHITE);
						}
						// For selected non-edited rows, let the default selection colors apply
					}
					return component;
				}
			};
		}
	}

	@Override
	public TableCellEditor getCellEditor(int row, int column) {
		editingClass = null;
		int modelColumn = convertColumnIndexToModel(column);
		
		// Only allow editing of the third column (Value column)
		if (modelColumn == 2) {
			editingClass = getModel().getValueAt(row, modelColumn).getClass();
			
			// Get the PropertyNode to access its key for name-based matching
			PropertyNode propertyNode = (PropertyNode) getPathForRow(row).getLastPathComponent();
			String propertyKey = propertyNode.getKey();
			
			// Use name-based matching for dropdowns, fall back to type matching
			PropertyType<?> type;
			if (propertyKey != null && editingClass == String.class) {
				type = config.getTypeByName(propertyKey, editingClass);
			} else {
				type = config.getTypeOrNull(editingClass);
			}
			
			TableCellEditor editor = null;
			if (type != null && type.getEditor() != null) {
				editor = type.getEditor();
			} else {
				editor = getDefaultEditor(editingClass);
			}
			
			// Ensure font consistency for all editors
			if (editor instanceof javax.swing.DefaultCellEditor) {
				javax.swing.DefaultCellEditor defaultEditor = (javax.swing.DefaultCellEditor) editor;
				Component editorComponent = defaultEditor.getComponent();
				if (editorComponent instanceof javax.swing.JTextField) {
					((javax.swing.JTextField) editorComponent).setFont(EDITOR_FONT);
				} else if (editorComponent instanceof javax.swing.JComboBox) {
					((javax.swing.JComboBox<?>) editorComponent).setFont(COMBO_FONT);
				}
			} else if (editor instanceof org.jdesktop.swingx.autocomplete.ComboBoxCellEditor) {
				// Handle ComboBoxCellEditor from SwingX
				org.jdesktop.swingx.autocomplete.ComboBoxCellEditor comboEditor = (org.jdesktop.swingx.autocomplete.ComboBoxCellEditor) editor;
				Component editorComponent = comboEditor.getComponent();
				if (editorComponent instanceof javax.swing.JComboBox) {
					((javax.swing.JComboBox<?>) editorComponent).setFont(COMBO_FONT);
				}
			}
			
			return editor;
		} else {
			// For columns 0 and 1, return a read-only editor
			JTree tree = (JTree) getCellRenderer(1, getHierarchicalColumn());
			return new ReadOnlyTreeTableCellEditor(tree);
		}
	}

	@Override
	public Class<?> getColumnClass(int column) {
		return editingClass != null ? editingClass : super.getColumnClass(column);
	}
}
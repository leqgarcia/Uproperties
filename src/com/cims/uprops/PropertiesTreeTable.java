package com.cims.uprops;

import java.awt.Color;
import java.awt.Component;

import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTree;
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
	private static final java.awt.Font COMBO_FONT = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, EDITOR_FONT_SIZE - 1);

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
		} else {
			// For columns 0 and 1, use default renderer but make them appear read-only
			TableCellRenderer renderer = super.getCellRenderer(row, column);
			return new DefaultTableCellRenderer() {
				@Override
				public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
						int row, int column) {
					Component component = renderer.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
					if (!isSelected) {
						component.setForeground(Color.GRAY);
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
				}
			}
			
			return editor;
		} else {
			// For columns 0 and 1, return a read-only editor
			JTree tree = (JTree) getCellRenderer(0, getHierarchicalColumn());
			return new ReadOnlyTreeTableCellEditor(tree);
		}
	}

	@Override
	public Class<?> getColumnClass(int column) {
		return editingClass != null ? editingClass : super.getColumnClass(column);
	}
}
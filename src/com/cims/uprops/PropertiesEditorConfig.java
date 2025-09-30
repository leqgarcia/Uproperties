package com.cims.uprops;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import com.cims.uprops.types.PropertyNode;
import com.cims.uprops.types.PropertyType;
import com.cims.uprops.types.PropertyTypes;

/**
 * Allows to customize the PropertiesEditor. Use the {@link #builder()} to
 * create an instance.
 * 
 * @author Philipp Katz
 */
public class PropertiesEditorConfig {

	public static final class PropertiesEditorConfigBuilder {

		private final List<PropertyType<?>> types = new ArrayList<>();

		private PropertyType<?> defaultType;

		private PropertiesEditorConfigBuilder() {
		}

		/**
		 * Create the configuration.
		 * 
		 * @return The configuration.
		 */
		public PropertiesEditorConfig build() {
			return new PropertiesEditorConfig(this);
		}

		/**
		 * Adds a type to be used in the PropertiesEditor. The entries are shown
		 * in the UI in the order in which they were added through this method.
		 * 
		 * @param type
		 *            The type to add.
		 * @return The builder instance for method chaining.
		 */
		public PropertiesEditorConfigBuilder addType(PropertyType<?> type) {
			Objects.requireNonNull(type, "type was null");
			types.add(type);
			if (defaultType == null) {
				defaultType = type;
			}
			return this;
		}

		/**
		 * Adds a custom dropdown type created with CustomDropdownBuilder.
		 * This method ensures proper registration and naming for dropdown types.
		 * 
		 * @param dropdownType
		 *            The dropdown type created by CustomDropdownBuilder.build()
		 * @return The builder instance for method chaining.
		 */
		public PropertiesEditorConfigBuilder addCustomDropdown(com.cims.uprops.types.DynamicDropdownType dropdownType) {
			Objects.requireNonNull(dropdownType, "dropdownType was null");
			types.add(dropdownType);
			if (defaultType == null) {
				defaultType = dropdownType;
			}
			return this;
		}

		/**
		 * Adds a custom dropdown type with type validation for entries.
		 * This method validates that all dropdown entries can be parsed to the specified type.
		 * 
		 * @param dropdownType The dropdown type created by CustomDropdownBuilder.build()
		 * @param targetType The target type to validate against (String.class, Integer.class, Float.class, Double.class)
		 * @return The builder instance for method chaining.
		 * @throws IllegalArgumentException if any entry cannot be parsed to the target type
		 */
		public PropertiesEditorConfigBuilder addCustomDropdown(com.cims.uprops.types.DynamicDropdownType dropdownType, Class<?> targetType) {
			Objects.requireNonNull(dropdownType, "dropdownType was null");
			Objects.requireNonNull(targetType, "targetType was null");
			
			// Validate entries against target type
			validateDropdownEntries(dropdownType, targetType);
			
			types.add(dropdownType);
			if (defaultType == null) {
				defaultType = dropdownType;
			}
			return this;
		}

		/**
		 * Validates that all entries in a dropdown can be parsed to the specified type.
		 */
		private void validateDropdownEntries(com.cims.uprops.types.DynamicDropdownType dropdownType, Class<?> targetType) {
			try {
				// Use reflection to access the private options field
				java.lang.reflect.Field optionsField = dropdownType.getClass().getDeclaredField("options");
				optionsField.setAccessible(true);
				String[] options = (String[]) optionsField.get(dropdownType);
				
				if (options == null || options.length == 0) {
					return; // No entries to validate
				}
				
				for (int i = 0; i < options.length; i++) {
					String entry = options[i];
					if (entry == null || entry.trim().isEmpty()) {
						continue; // Skip null/empty entries
					}
					
					try {
						validateSingleEntry(entry, targetType);
					} catch (Exception e) {
						throw new IllegalArgumentException(
							String.format("Entry '%s' at index %d cannot be parsed as %s: %s", 
								entry, i, targetType.getSimpleName(), e.getMessage()), e);
					}
				}
			} catch (IllegalArgumentException e) {
				throw e; // Re-throw validation errors
			} catch (Exception e) {
				throw new IllegalArgumentException("Failed to validate dropdown entries: " + e.getMessage(), e);
			}
		}

		/**
		 * Validates a single entry against the target type.
		 */
		private void validateSingleEntry(String entry, Class<?> targetType) {
			if (targetType == String.class) {
				// String is always valid
				return;
			} else if (targetType == Integer.class || targetType == int.class) {
				Integer.parseInt(entry.trim());
			} else if (targetType == Long.class || targetType == long.class) {
				Long.parseLong(entry.trim());
			} else if (targetType == Float.class || targetType == float.class) {
				Float.parseFloat(entry.trim());
			} else if (targetType == Double.class || targetType == double.class) {
				Double.parseDouble(entry.trim());
			} else if (targetType == Boolean.class || targetType == boolean.class) {
				String trimmed = entry.trim().toLowerCase();
				if (!("true".equals(trimmed) || "false".equals(trimmed))) {
					throw new IllegalArgumentException("Boolean values must be 'true' or 'false'");
				}
			} else {
				throw new IllegalArgumentException("Unsupported target type: " + targetType.getName() + 
					". Supported types are: String, Integer, Long, Float, Double, Boolean");
			}
		}

		/**
		 * Adds a type to be used as a default (i.e. when clicking the "Add"
		 * button).
		 * 
		 * @param defaultType
		 *            The type to add.
		 * @return The builder instnace for method chaining.
		 */
		public PropertiesEditorConfigBuilder addDefaultType(PropertyType<?> defaultType) {
			Objects.requireNonNull(defaultType, "defaultType was null");
			if (!types.contains(defaultType)) {
				types.add(defaultType);
			}
			this.defaultType = defaultType;
			return this;
		}

		/**
		 * Loads custom dropdown types from a JSON schema file.
		 * The JSON file should contain dropdown configurations with structure:
		 * {
		 *   "DropdownName": {
		 *     "entries": ["option1", "option2", "option3"],
		 *     "default": "option1",
		 *     "editable": false,
		 *     "type": "dropdown"
		 *   }
		 * }
		 * 
		 * @param schemaFilePath The path to the JSON schema file
		 * @return The builder instance for method chaining
		 * @throws IOException if the file cannot be read
		 * @throws IllegalArgumentException if the JSON format is invalid
		 */
		public PropertiesEditorConfigBuilder loadDropdownsFromSchema(String schemaFilePath) throws IOException {
			Objects.requireNonNull(schemaFilePath, "schemaFilePath was null");
			
			try {
				ObjectMapper mapper = new ObjectMapper();
				JsonNode rootNode = mapper.readTree(new java.io.File(schemaFilePath));
				
				// Iterate through each dropdown definition in the JSON
				rootNode.fields().forEachRemaining(entry -> {
					String dropdownName = entry.getKey();
					JsonNode dropdownConfig = entry.getValue();
					
					// Verify this is a dropdown type
					if (dropdownConfig.has("type") && "dropdown".equals(dropdownConfig.get("type").asText())) {
						try {
							// Extract the configuration
							JsonNode entriesNode = dropdownConfig.get("entries");
							String defaultValue = dropdownConfig.has("default") ? dropdownConfig.get("default").asText() : null;
							
							if (entriesNode != null && entriesNode.isArray()) {
								// Convert JsonNode array to String array
								List<String> entriesList = new ArrayList<>();
								entriesNode.forEach(entryNode -> entriesList.add(entryNode.asText()));
								String[] entries = entriesList.toArray(new String[0]);
								
								// Create the dropdown using CustomDropdownBuilder
								com.cims.uprops.types.CustomDropdownBuilder builder = 
									com.cims.uprops.types.CustomDropdownBuilder.create(dropdownName);
								
								builder.addOptions(entries);
								
								if (defaultValue != null && !defaultValue.isEmpty()) {
									builder.setDefault(defaultValue);
								}
								
								// Add the dropdown to the configuration
								addCustomDropdown(builder.build());
								
								// System.out.println("Loaded dropdown '" + dropdownName + "' with " + entries.length + " entries");
							} else {
								System.err.println("Warning: Dropdown '" + dropdownName + "' has no valid entries array");
							}
						} catch (Exception e) {
							System.err.println("Error loading dropdown '" + dropdownName + "': " + e.getMessage());
						}
					}
				});
				
			} catch (IOException e) {
				throw new IOException("Failed to read schema file: " + schemaFilePath, e);
			} catch (Exception e) {
				throw new IllegalArgumentException("Invalid JSON format in schema file: " + schemaFilePath, e);
			}
			
			return this;
		}

	}

	public static PropertiesEditorConfigBuilder builder() {
		return new PropertiesEditorConfigBuilder();
	}

	public static PropertiesEditorConfig defaultConfig() {
		PropertiesEditorConfigBuilder builder = builder();

		builder.addType(new PropertyTypes.ListType("List"));
		builder.addType(new PropertyTypes.MapType("Map"));

		builder.addDefaultType(new PropertyTypes.StringType("String", ""));
		builder.addType(new PropertyTypes.BooleanType("Boolean", true));
		builder.addType(new PropertyTypes.LongType("Long", 0l));
		builder.addType(new PropertyTypes.IntegerType("Integer", 0));
		builder.addType(new PropertyTypes.DoubleType("Double", 0.));
		builder.addType(new PropertyTypes.FloatType("Float", 0f));

		return builder.build();
	}

	/**
	 * Creates a PropertiesEditorConfig with default types plus custom dropdowns loaded from a JSON schema file.
	 * This is a convenience method that combines default configuration with schema-based dropdowns.
	 * 
	 * @param schemaFilePath The path to the JSON schema file containing dropdown configurations
	 * @return A complete PropertiesEditorConfig with default types and loaded dropdowns
	 * @throws IOException if the schema file cannot be read
	 * @throws IllegalArgumentException if the JSON format is invalid
	 */
	public static PropertiesEditorConfig fromSchema(String schemaFilePath) throws IOException {
		PropertiesEditorConfigBuilder builder = builder();

		// Add default types
		builder.addType(new PropertyTypes.ListType("List"));
		builder.addType(new PropertyTypes.MapType("Map"));
		builder.addDefaultType(new PropertyTypes.StringType("String", ""));
		builder.addType(new PropertyTypes.BooleanType("Boolean", true));
		builder.addType(new PropertyTypes.LongType("Long", 0l));
		builder.addType(new PropertyTypes.IntegerType("Integer", 0));
		builder.addType(new PropertyTypes.DoubleType("Double", 0.));
		builder.addType(new PropertyTypes.FloatType("Float", 0f));

		// Load dropdowns from schema
		builder.loadDropdownsFromSchema(schemaFilePath);

		return builder.build();
	}

	private final List<PropertyType<?>> types;

	private final PropertyType<?> defaultType;

	private PropertiesEditorConfig(PropertiesEditorConfigBuilder builder) {
		types = new ArrayList<>(builder.types);
		defaultType = builder.defaultType;
	}

	public PropertyType<?>[] getTypes() {
		return types.toArray(new PropertyType[0]);
	}
	
	public PropertyType<?> getType(Class<?> javaType) {
		return Optional.ofNullable(getTypeOrNull(javaType))
				.orElseThrow(() -> new IllegalArgumentException("Unsupported type: " + javaType.getName()));
	}

	PropertyType<?> getTypeOrNull(Class<?> javaType) {
		Objects.requireNonNull(javaType, "javaType was null");
		for (PropertyType<?> type : getTypes()) {
			if (type.getType().isAssignableFrom(javaType)) {
				return type;
			}
		}
		return null;
	}

	/**
	 * Get a property type by name, used for specific dropdown type matching.
	 * This method allows matching dropdown types by their name rather than just Java type.
	 * 
	 * @param propertyName The name of the property to match
	 * @param javaType The Java type of the property value
	 * @return The matching PropertyType, or null if not found
	 */
	PropertyType<?> getTypeByName(String propertyName, Class<?> javaType) {
		Objects.requireNonNull(propertyName, "propertyName was null");
		Objects.requireNonNull(javaType, "javaType was null");
		
		// First try to find a dropdown type that matches the property name exactly
		for (PropertyType<?> type : getTypes()) {
			if (type instanceof com.cims.uprops.types.DynamicDropdownType) {
				// Use toString() to get the name since there's no getName() method
				if (propertyName.equals(type.toString()) && type.getType().isAssignableFrom(javaType)) {
					return type;
				}
			}
		}
		
		// If no exact name match, fall back to the first type that matches the Java type
		return getTypeOrNull(javaType);
	}

	public PropertyNode fromObject(String key, Object object) {
		Objects.requireNonNull(object, "object was null");
		
		// Use name-based matching if key is provided and object is a String
		PropertyType<?> propertyType;
		if (key != null && object instanceof String) {
			propertyType = getTypeByName(key, object.getClass());
		} else {
			propertyType = getType(object.getClass());
		}
		
		return propertyType.fromObject(key, object, this);
	}

	public PropertyNode fromObject(Object object) {
		return fromObject(null, object);
	}

	public PropertyType<?> getDefaultType() {
		return defaultType;
	}

	/**
	 * Returns a HashMap containing only configured dropdown types with their details.
	 * Each dropdown type returns a HashMap with entries, default, and other settings.
	 * 
	 * @return HashMap where key is the dropdown name and value is HashMap containing dropdown details
	 */
	public Map<String, Object> getConfiguredDropdowns() {
		Map<String, Object> configuredDropdowns = new HashMap<>();
		
		for (PropertyType<?> type : types) {
			// Only include DynamicDropdownType instances
			if (type instanceof com.cims.uprops.types.DynamicDropdownType) {
				String typeName = type.toString();
				Map<String, Object> dropdownDetails = new HashMap<>();
				
				try {
					// Use reflection to access the private fields
					java.lang.reflect.Field optionsField = type.getClass().getDeclaredField("options");
					optionsField.setAccessible(true);
					String[] options = (String[]) optionsField.get(type);
					
					java.lang.reflect.Field editableField = type.getClass().getDeclaredField("editable");
					editableField.setAccessible(true);
					boolean editable = (Boolean) editableField.get(type);
					
					// Build the detailed dropdown information
					dropdownDetails.put("type", "dropdown");
					dropdownDetails.put("entries", options != null ? options : new String[0]);
					dropdownDetails.put("entryCount", options != null ? options.length : 0);
					dropdownDetails.put("editable", editable);
					dropdownDetails.put("javaType", type.getType().getSimpleName());
					
					// Try to determine default value (first option or type's default value)
					if (options != null && options.length > 0) {
						dropdownDetails.put("default", options[0]);
					} else {
						Object defaultValue = type.getDefaultValue();
						dropdownDetails.put("default", defaultValue != null ? defaultValue.toString() : "");
					}
					
					// Add editor/renderer information
					dropdownDetails.put("hasCustomEditor", type.getEditor() != null);
					dropdownDetails.put("hasCustomRenderer", type.getRenderer() != null);
					dropdownDetails.put("isDefaultType", type.equals(defaultType));
					
					configuredDropdowns.put(typeName, dropdownDetails);
					
				} catch (Exception e) {
					// If reflection fails, return basic information
					Map<String, Object> fallbackInfo = new HashMap<>();
					fallbackInfo.put("type", "dropdown");
					fallbackInfo.put("entries", new String[0]);
					fallbackInfo.put("error", "Unable to access dropdown details: " + e.getMessage());
					configuredDropdowns.put(typeName, fallbackInfo);
				}
			}
		}
		
		return configuredDropdowns;
	}

}

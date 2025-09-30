package com.cims.uprops.types;

import java.util.ArrayList;
import java.util.List;

/**
 * Builder pattern utility for creating custom dropdown configurations.
 * This provides a fluent API for defining dropdown options with validation and presets.
 * 
 * @author Generated
 */
public class CustomDropdownBuilder {
    
    private String name;
    private List<String> options;
    private String defaultValue;
    private boolean allowEmpty;
    private boolean sorted;
    private boolean editable;
    
    /**
     * Create a new builder instance.
     * 
     * @param name The name for the dropdown type
     */
    public CustomDropdownBuilder(String name) {
        this.name = name;
        this.options = new ArrayList<>();
        this.allowEmpty = false;
        this.sorted = false;
        this.editable = false; // Default to non-editable dropdown
    }
    
    /**
     * Static factory method to create a new builder.
     * 
     * @param name The name for the dropdown type
     * @return A new CustomDropdownBuilder instance
     */
    public static CustomDropdownBuilder create(String name) {
        return new CustomDropdownBuilder(name);
    }
    
    /**
     * Add a single option to the dropdown.
     * 
     * @param option The option to add
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addOption(String option) {
        if (option != null && !options.contains(option)) {
            options.add(option);
        }
        return this;
    }
    
    /**
     * Add multiple options to the dropdown.
     * 
     * @param options The options to add
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addOptions(String... options) {
        for (String option : options) {
            addOption(option);
        }
        return this;
    }
    
    /**
     * Add options from a list.
     * 
     * @param optionList The list of options to add
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addOptions(List<String> optionList) {
        for (String option : optionList) {
            addOption(option);
        }
        return this;
    }
    
    /**
     * Set the default value (must be one of the options).
     * 
     * @param defaultValue The default value
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder setDefault(String defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }
    
    /**
     * Allow empty/null values in the dropdown.
     * 
     * @param allowEmpty Whether to allow empty values
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder allowEmpty(boolean allowEmpty) {
        this.allowEmpty = allowEmpty;
        return this;
    }
    
    /**
     * Sort the options alphabetically.
     * 
     * @param sorted Whether to sort options
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder sorted(boolean sorted) {
        this.sorted = sorted;
        return this;
    }
    
    /**
     * Set whether the dropdown should allow custom text input.
     * 
     * @param editable Whether to allow custom text input beyond predefined options
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder editable(boolean editable) {
        this.editable = editable;
        return this;
    }
    
    /**
     * Add common yes/no options.
     * 
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addYesNoOptions() {
        return addOptions("Yes", "No");
    }
    
    /**
     * Add common true/false options.
     * 
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addTrueFalseOptions() {
        return addOptions("True", "False");
    }
    
    /**
     * Add common enabled/disabled options.
     * 
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addEnabledDisabledOptions() {
        return addOptions("Enabled", "Disabled");
    }
    
    /**
     * Add common on/off options.
     * 
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addOnOffOptions() {
        return addOptions("On", "Off");
    }
    
    /**
     * Add common status options.
     * 
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addStatusOptions() {
        return addOptions("Active", "Inactive", "Pending", "Complete", "Failed", "Cancelled");
    }
    
    /**
     * Add common priority options.
     * 
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addPriorityOptions() {
        return addOptions("Low", "Medium", "High", "Critical");
    }
    
    /**
     * Add common size options.
     * 
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addSizeOptions() {
        return addOptions("XS", "S", "M", "L", "XL", "XXL");
    }
    
    /**
     * Add numerical range options (e.g., 1, 2, 3, ..., max).
     * 
     * @param max The maximum number (inclusive)
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addNumberRange(int max) {
        return addNumberRange(1, max);
    }
    
    /**
     * Add numerical range options (e.g., min, min+1, ..., max).
     * 
     * @param min The minimum number (inclusive)
     * @param max The maximum number (inclusive)
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addNumberRange(int min, int max) {
        for (int i = min; i <= max; i++) {
            addOption(String.valueOf(i));
        }
        return this;
    }
    
    /**
     * Add percentage options in increments of 10 (0%, 10%, 20%, ..., 100%).
     * 
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addPercentageOptions() {
        return addPercentageOptions(10);
    }
    
    /**
     * Add percentage options in specified increments.
     * 
     * @param increment The increment (e.g., 5 for 0%, 5%, 10%, ...)
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder addPercentageOptions(int increment) {
        for (int i = 0; i <= 100; i += increment) {
            addOption(i + "%");
        }
        return this;
    }
    
    /**
     * Clear all options.
     * 
     * @return This builder for method chaining
     */
    public CustomDropdownBuilder clearOptions() {
        options.clear();
        return this;
    }
    
    /**
     * Get the number of options currently added.
     * 
     * @return The number of options
     */
    public int getOptionCount() {
        return options.size();
    }
    
    /**
     * Check if an option exists.
     * 
     * @param option The option to check
     * @return true if the option exists, false otherwise
     */
    public boolean hasOption(String option) {
        return options.contains(option);
    }
    
    /**
     * Build the DynamicDropdownType with the configured options.
     * 
     * @return A new DynamicDropdownType instance
     * @throws IllegalStateException if no options have been added
     */
    public DynamicDropdownType build() {
        if (options.isEmpty()) {
            throw new IllegalStateException("Cannot build dropdown with no options. Add at least one option.");
        }
        
        // Handle sorting if requested
        if (sorted) {
            options.sort(String::compareTo);
        }
        
        // Add empty option if allowed
        if (allowEmpty && !options.contains("")) {
            options.add(0, "");
        }
        
        // Convert to array
        String[] optionsArray = options.toArray(new String[0]);
        
        // Create the dropdown type with editable setting
        DynamicDropdownType dropdownType = new DynamicDropdownType(name, optionsArray, editable);
        
        // Set default if specified and valid
        if (defaultValue != null && !options.contains(defaultValue)) {
            System.err.println("Warning: Default value '" + defaultValue + 
                             "' is not in the options list for dropdown '" + name + "'");
        }
        
        return dropdownType;
    }
    
    /**
     * Build and cache the DynamicDropdownType.
     * 
     * @return A cached DynamicDropdownType instance
     */
    public DynamicDropdownType buildCached() {
        String[] optionsArray = options.toArray(new String[0]);
        return DynamicDropdownFactory.createCached(name, optionsArray);
    }
}

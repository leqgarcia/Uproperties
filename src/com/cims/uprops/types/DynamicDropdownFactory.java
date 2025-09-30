package com.cims.uprops.types;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for creating and managing dynamic dropdown types.
 * This provides convenient methods to create dropdown configurations for various use cases.
 * 
 * @author Generated
 */
public class DynamicDropdownFactory {
    
    // Cache to store created dropdown types by name
    private static final Map<String, DynamicDropdownType> cache = new HashMap<>();
    
    /**
     * Create a new dynamic dropdown type.
     * 
     * @param name The name to display in the UI
     * @param options Array of string options to show in the dropdown
     * @return A new DynamicDropdownType instance
     */
    public static DynamicDropdownType create(String name, String... options) {
        return new DynamicDropdownType(name, options);
    }
    
    /**
     * Create a new dynamic dropdown type with editable option.
     * 
     * @param name The name to display in the UI
     * @param editable Whether to allow custom text input
     * @param options Array of string options to show in the dropdown
     * @return A new DynamicDropdownType instance
     */
    public static DynamicDropdownType create(String name, boolean editable, String... options) {
        return new DynamicDropdownType(name, options, editable);
    }
    
    /**
     * Create a new dynamic dropdown type and cache it for reuse.
     * Subsequent calls with the same name will return the cached instance.
     * 
     * @param name The name to display in the UI (also used as cache key)
     * @param options Array of string options to show in the dropdown
     * @return A DynamicDropdownType instance (cached)
     */
    public static DynamicDropdownType createCached(String name, String... options) {
        return cache.computeIfAbsent(name, k -> new DynamicDropdownType(name, options));
    }
    
    /**
     * Create a new dynamic dropdown type with editable option and cache it for reuse.
     * 
     * @param name The name to display in the UI (also used as cache key)
     * @param editable Whether to allow custom text input
     * @param options Array of string options to show in the dropdown
     * @return A DynamicDropdownType instance (cached)
     */
    public static DynamicDropdownType createCached(String name, boolean editable, String... options) {
        return cache.computeIfAbsent(name, k -> new DynamicDropdownType(name, options, editable));
    }
    
    // ======================
    // ELECTRONICS & HARDWARE
    // ======================
    
    /**
     * Create a predefined layer type dropdown for PCB design.
     */
    public static DynamicDropdownType createLayerTypeDropdown() {
        return create("LayerType", "signal", "mixed", "power_ground");
    }
    
    /**
     * Create a component type dropdown for electronic components.
     */
    public static DynamicDropdownType createComponentTypeDropdown() {
        return create("ComponentType", "Resistor", "Capacitor", "Inductor", "IC", "Connector", "Switch", "LED", "Diode", "Transistor");
    }
    
    /**
     * Create a package type dropdown for IC packages.
     */
    public static DynamicDropdownType createPackageTypeDropdown() {
        return create("PackageType", "DIP", "SOIC", "QFP", "BGA", "LGA", "TO-220", "SOT-23", "0603", "0805", "1206");
    }
    
    /**
     * Create a voltage level dropdown.
     */
    public static DynamicDropdownType createVoltageLevelDropdown() {
        return create("VoltageLevel", "1.8V", "3.3V", "5V", "12V", "24V", "48V");
    }
    
    // ======================
    // GENERAL PURPOSE
    // ======================
    
    /**
     * Create a predefined boolean-like dropdown with Yes/No options.
     */
    public static DynamicDropdownType createYesNoDropdown() {
        return create("YesNo", "Yes", "No");
    }
    
    /**
     * Create an enabled/disabled dropdown.
     */
    public static DynamicDropdownType createEnabledDisabledDropdown() {
        return create("EnabledDisabled", "Enabled", "Disabled");
    }
    
    /**
     * Create a predefined status dropdown.
     */
    public static DynamicDropdownType createStatusDropdown() {
        return create("Status", "Active", "Inactive", "Pending", "Complete", "Failed", "Cancelled");
    }
    
    /**
     * Create a predefined priority dropdown.
     */
    public static DynamicDropdownType createPriorityDropdown() {
        return create("Priority", "Low", "Medium", "High", "Critical");
    }
    
    /**
     * Create a severity level dropdown.
     */
    public static DynamicDropdownType createSeverityDropdown() {
        return create("Severity", "Minor", "Major", "Critical", "Blocker");
    }
    
    // ======================
    // GEOGRAPHIC & REGIONAL
    // ======================
    
    /**
     * Create a region dropdown.
     */
    public static DynamicDropdownType createRegionDropdown() {
        return create("Region", "North America", "Europe", "Asia Pacific", "South America", "Africa", "Middle East");
    }
    
    /**
     * Create a country dropdown (major countries).
     */
    public static DynamicDropdownType createCountryDropdown() {
        return create("Country", "USA", "Canada", "UK", "Germany", "France", "Japan", "China", "Australia", "Brazil", "India");
    }
    
    /**
     * Create a timezone dropdown (major timezones).
     */
    public static DynamicDropdownType createTimezoneDropdown() {
        return create("Timezone", "UTC", "EST", "PST", "GMT", "CET", "JST", "CST", "IST", "AEST");
    }
    
    // ======================
    // BUSINESS & CATEGORIES
    // ======================
    
    /**
     * Create a department dropdown.
     */
    public static DynamicDropdownType createDepartmentDropdown() {
        return create("Department", "Engineering", "Sales", "Marketing", "HR", "Finance", "Operations", "Support", "R&D");
    }
    
    /**
     * Create a category dropdown for general classification.
     */
    public static DynamicDropdownType createCategoryDropdown() {
        return create("Category", "Electronics", "Mechanical", "Software", "Hardware", "Documentation", "Testing", "Other");
    }
    
    /**
     * Create a size dropdown.
     */
    public static DynamicDropdownType createSizeDropdown() {
        return create("Size", "XS", "S", "M", "L", "XL", "XXL");
    }
    
    // ======================
    // TECHNICAL & DEVELOPMENT
    // ======================
    
    /**
     * Create a programming language dropdown.
     */
    public static DynamicDropdownType createProgrammingLanguageDropdown() {
        return create("Language", "Java", "Python", "JavaScript", "C++", "C#", "Go", "Rust", "TypeScript", "Kotlin", "Swift");
    }
    
    /**
     * Create a database type dropdown.
     */
    public static DynamicDropdownType createDatabaseTypeDropdown() {
        return create("DatabaseType", "MySQL", "PostgreSQL", "Oracle", "SQLServer", "MongoDB", "Redis", "Cassandra", "SQLite");
    }
    
    /**
     * Create an environment dropdown.
     */
    public static DynamicDropdownType createEnvironmentDropdown() {
        return create("Environment", "Development", "Testing", "Staging", "Production", "Demo");
    }
    
    /**
     * Create a log level dropdown.
     */
    public static DynamicDropdownType createLogLevelDropdown() {
        return create("LogLevel", "TRACE", "DEBUG", "INFO", "WARN", "ERROR", "FATAL");
    }
    
    // ======================
    // TIME & FREQUENCY
    // ======================
    
    /**
     * Create a frequency dropdown.
     */
    public static DynamicDropdownType createFrequencyDropdown() {
        return create("Frequency", "Daily", "Weekly", "Monthly", "Quarterly", "Yearly", "On Demand");
    }
    
    /**
     * Create a time unit dropdown.
     */
    public static DynamicDropdownType createTimeUnitDropdown() {
        return create("TimeUnit", "Seconds", "Minutes", "Hours", "Days", "Weeks", "Months", "Years");
    }
    
    /**
     * Create a day of week dropdown.
     */
    public static DynamicDropdownType createDayOfWeekDropdown() {
        return create("DayOfWeek", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
    }
    
    /**
     * Create a month dropdown.
     */
    public static DynamicDropdownType createMonthDropdown() {
        return create("Month", "January", "February", "March", "April", "May", "June", 
                     "July", "August", "September", "October", "November", "December");
    }
    
    // ======================
    // UTILITY METHODS
    // ======================
    
    /**
     * Clear the cache of dropdown types.
     */
    public static void clearCache() {
        cache.clear();
    }
    
    /**
     * Get the number of cached dropdown types.
     * 
     * @return The number of cached dropdown types
     */
    public static int getCacheSize() {
        return cache.size();
    }
    
    /**
     * Check if a dropdown type is cached.
     * 
     * @param name The name to check
     * @return true if cached, false otherwise
     */
    public static boolean isCached(String name) {
        return cache.containsKey(name);
    }
    
    /**
     * Remove a specific dropdown type from cache.
     * 
     * @param name The name to remove from cache
     * @return The removed dropdown type, or null if not found
     */
    public static DynamicDropdownType removeFromCache(String name) {
        return cache.remove(name);
    }
}

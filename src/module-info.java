/**
 * Court Management System Module
 * Compatible with Apache POI for Word document export
 */
module Summer_HW_sol {
    requires java.desktop;
    requires java.base;
    
    // Exports all packages for external access
    exports view;
    exports view.admin;
    exports view.judge;  
    exports view.lawyer;
    exports view.common;
    exports model;
    exports control;
    exports enums;
    exports exceptions;
    exports utils;
    exports autopilot;
}

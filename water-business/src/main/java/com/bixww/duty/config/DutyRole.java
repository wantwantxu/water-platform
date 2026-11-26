package com.bixww.duty.config;

public enum DutyRole {
    LEADER("带班领导"),
    MAIN("主班"),
    DEPUTY("副班");
    
    private final String description;
    
    DutyRole(String description) {
        this.description = description;
    }
    
    public static DutyRole from(String value) {
        for (DutyRole role : DutyRole.values()) {
            if (role.name().equalsIgnoreCase(value)) {
                return role;
            }
        }
        return MAIN; // 默认值
    }
}
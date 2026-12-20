package com.rescue.modules.user.model;

import com.rescue.modules.shared.Entity;

public class LookupItem implements Entity {
    public static final String[] CATEGORIES = {"Species", "Skill", "Event Type"};

    private int id;
    private String category;
    private String value;

    public LookupItem(int id, String category, String value) {
        this.id = id;
        this.category = category;
        this.value = value;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
}
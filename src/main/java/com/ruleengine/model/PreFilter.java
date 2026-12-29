package com.ruleengine.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PreFilter {

    @NotBlank(message = "Pre-filter sort attribute must not be blank")
    private String sortAttribute;

    @NotNull(message = "Pre-filter sort direction must not be null")
    private SortDirection sortDirection = SortDirection.ASC;

    @NotNull(message = "Pre-filter selection must not be null")
    private Selection selection = Selection.FIRST;

    @Min(value = 0, message = "Pre-filter limit must not be negative")
    private int limit;

    public enum SortDirection {
        ASC,
        DESC
    }

    public enum Selection {
        FIRST,
        LAST
    }

    public PreFilter() {
    }

    public String getSortAttribute() {
        return sortAttribute;
    }

    public void setSortAttribute(String sortAttribute) {
        this.sortAttribute = sortAttribute;
    }

    public SortDirection getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(SortDirection sortDirection) {
        this.sortDirection = sortDirection;
    }

    public Selection getSelection() {
        return selection;
    }

    public void setSelection(Selection selection) {
        this.selection = selection;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }
}

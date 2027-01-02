package com.ruleengine.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Configuration for selecting a subset of a row collection before rule evaluation. */
public class PreFilter {

    /** Selects the first or last N rows from the ordered collection. */
    public enum Selection {
        FIRST,
        LAST
    }

    // @clause:ASHOK-2701:REQ-001 identifies the collection and row attribute used for ordering.
    @NotBlank
    private String collectionField;

    @NotBlank
    private String sortAttribute;

    // @clause:ASHOK-2701:REQ-002 records the requested first-or-last row selection.
    @NotNull
    @Min(0)
    private Integer n;

    @NotNull
    private Selection selection;

    /** Returns the top-level data field containing the rows to filter. */
    public String getCollectionField() {
        return collectionField;
    }

    /** Sets the top-level data field containing the rows to filter. */
    public void setCollectionField(String collectionField) {
        this.collectionField = collectionField;
    }

    /** Returns the field path used to order rows. */
    public String getSortAttribute() {
        return sortAttribute;
    }

    /** Sets the field path used to order rows. */
    public void setSortAttribute(String sortAttribute) {
        this.sortAttribute = sortAttribute;
    }

    /** Returns the requested number of rows. */
    public Integer getN() {
        return n;
    }

    /** Sets the requested non-negative number of rows. */
    public void setN(Integer n) {
        this.n = n;
    }

    /** Returns whether selection takes the first or last rows. */
    public Selection getSelection() {
        return selection;
    }

    /** Sets whether selection takes the first or last rows. */
    public void setSelection(Selection selection) {
        this.selection = selection;
    }
}

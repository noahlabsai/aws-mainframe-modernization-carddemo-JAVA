package com.cardemo.bms;

/**
 * Base class for BMS screen field attributes.
 * Maps the COBOL BMS field structure: length(L), flag(F), attribute(A), input(I),
 * and output fields: color(C), protection(P), highlight(H), validation(V), output(O).
 */
public class BaseScreenField {
    private int length;       // field length (L suffix in COBOL)
    private char flag;        // field flag (F suffix)
    private char attribute;   // field attribute byte (A suffix)
    private String input;     // input value (I suffix)
    private char color;       // output color (C suffix)
    private char protection;  // output protection (P suffix)
    private char highlight;   // output highlight (H suffix)
    private char validation;  // output validation (V suffix)
    private String output;    // output value (O suffix)

    public BaseScreenField(int maxLen) {
        this.length = 0;
        this.flag = ' ';
        this.attribute = ' ';
        this.input = "";
        this.color = ' ';
        this.protection = ' ';
        this.highlight = ' ';
        this.validation = ' ';
        this.output = "";
    }

    // Getters and setters
    public int getLength() { return length; }
    public void setLength(int length) { this.length = length; }
    public char getFlag() { return flag; }
    public void setFlag(char flag) { this.flag = flag; }
    public char getAttribute() { return attribute; }
    public void setAttribute(char attribute) { this.attribute = attribute; }
    public String getInput() { return input; }
    public void setInput(String input) { this.input = input; }
    public char getColor() { return color; }
    public void setColor(char color) { this.color = color; }
    public char getProtection() { return protection; }
    public void setProtection(char protection) { this.protection = protection; }
    public char getHighlight() { return highlight; }
    public void setHighlight(char highlight) { this.highlight = highlight; }
    public char getValidation() { return validation; }
    public void setValidation(char validation) { this.validation = validation; }
    public String getOutput() { return output; }
    public void setOutput(String output) { this.output = output; }
}

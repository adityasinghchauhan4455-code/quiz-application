package com.example.quizapp.dto;

/** Data coming from the "add / edit question" form. */
public class QuestionForm {
    private String text;
    private String a;
    private String b;
    private String c;
    private String d;
    private int correct;
    private String explanation;

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getA() { return a; }
    public void setA(String a) { this.a = a; }
    public String getB() { return b; }
    public void setB(String b) { this.b = b; }
    public String getC() { return c; }
    public void setC(String c) { this.c = c; }
    public String getD() { return d; }
    public void setD(String d) { this.d = d; }
    public int getCorrect() { return correct; }
    public void setCorrect(int correct) { this.correct = correct; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}

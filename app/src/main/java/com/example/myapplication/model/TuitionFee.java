package com.example.myapplication.model;

import com.google.gson.annotations.SerializedName;

public class TuitionFee {
    @SerializedName("fee_id")
    private int feeId;

    @SerializedName("student_code")
    private String studentCode;

    @SerializedName("student_name")
    private String studentName;

    @SerializedName("title")
    private String title;

    @SerializedName("amount")
    private long amount;

    @SerializedName("due_date")
    private String dueDate;

    @SerializedName("status")
    private String status;

    @SerializedName("paid_at")
    private String paidAt;

    @SerializedName("reconcile_note")
    private String reconcileNote;

    @SerializedName("reconciled_by")
    private Integer reconciledBy;

    @SerializedName("created_at")
    private String createdAt;

    public TuitionFee() {
    }

    public int getFeeId() {
        return feeId;
    }

    public void setFeeId(int feeId) {
        this.feeId = feeId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(String paidAt) {
        this.paidAt = paidAt;
    }

    public String getReconcileNote() {
        return reconcileNote;
    }

    public void setReconcileNote(String reconcileNote) {
        this.reconcileNote = reconcileNote;
    }

    public Integer getReconciledBy() {
        return reconciledBy;
    }

    public void setReconciledBy(Integer reconciledBy) {
        this.reconciledBy = reconciledBy;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}

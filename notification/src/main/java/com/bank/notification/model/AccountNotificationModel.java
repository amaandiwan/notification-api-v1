package com.bank.notification.model;

import java.time.LocalDate;

public class AccountNotificationModel {

    private String accountId;
    private String accountStatus;
    private String accountType;
    private Float balance;
    private String branchName;
    private String ifscCode;
    private Float dailyLimit;
    private Boolean transactionBlock;
    private LocalDate accountCloseDate;

    public String getAccountId() {
        return accountId;
    }
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getAccountStatus() {
        return accountStatus;
    }
    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public String getAccountType() {
        return accountType;
    }
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public Float getBalance() {
        return balance;
    }
    public void setBalance(Float balance) {
        this.balance = balance;
    }

    public String getBranchName() {
        return branchName;
    }
    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getIfscCode() {
        return ifscCode;
    }
    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }

    public Float getDailyLimit() {
        return dailyLimit;
    }
    public void setDailyLimit(Float dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public Boolean getTransactionBlock() {
        return transactionBlock;
    }
    public void setTransactionBlock(Boolean transactionBlock) {
        this.transactionBlock = transactionBlock;
    }

    public LocalDate getAccountCloseDate() {
        return accountCloseDate;
    }
    public void setAccountCloseDate(LocalDate accountCloseDate) {
        this.accountCloseDate = accountCloseDate;
    }
}

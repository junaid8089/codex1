package com.perfect.scoreconnect.Model;

public class UserDetailsListItem {
    private String userId;
    private String UserName;
    private boolean isSelected;

    public UserDetailsListItem(){}

    public UserDetailsListItem(String userId, String userName) {
        this.userId = userId;
        UserName = userName;
    }

    public UserDetailsListItem(String userId, String userName, boolean isSelected) {
        this.userId = userId;
        UserName = userName;
        this.isSelected = isSelected;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}

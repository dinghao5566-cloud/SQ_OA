package com.chat.uikit.dh;

public class UserBean {
    public String name;
    public String icon;
    public String num;
    public String sex;
    public String email;
    public String job;
    public String part;
    public String enterprise;
    public String id;
    public boolean is_file=false;

    public boolean isIs_file() {
        return is_file;
    }

    public void setIs_file(boolean is_file) {
        this.is_file = is_file;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getNum() {
        return num;
    }

    public void setNum(String num) {
        this.num = num;
    }
}

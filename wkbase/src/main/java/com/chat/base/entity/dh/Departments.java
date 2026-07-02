package com.chat.base.entity.dh;

import java.io.Serializable;
import java.util.List;

public class Departments implements Serializable {
    public String name;
    public String dept_id;
    public String parent_id;
    public String short_no;
    public String sort_num;
    public String org_id;
    public String is_created_group;
    public Boolean selected = false;
    public List<Employees> employees;
    public List<Departments> children;

    public Boolean getSelected() {
        return selected;
    }

    public void setSelected(Boolean selected) {
        this.selected = selected;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDept_id() {
        return dept_id;
    }

    public void setDept_id(String dept_id) {
        this.dept_id = dept_id;
    }

    public String getParent_id() {
        return parent_id;
    }

    public void setParent_id(String parent_id) {
        this.parent_id = parent_id;
    }

    public String getShort_no() {
        return short_no;
    }

    public void setShort_no(String short_no) {
        this.short_no = short_no;
    }

    public String getSort_num() {
        return sort_num;
    }

    public void setSort_num(String sort_num) {
        this.sort_num = sort_num;
    }

    public String getOrg_id() {
        return org_id;
    }

    public void setOrg_id(String org_id) {
        this.org_id = org_id;
    }

    public String getIs_created_group() {
        return is_created_group;
    }

    public void setIs_created_group(String is_created_group) {
        this.is_created_group = is_created_group;
    }


    public List<Employees> getEmployees() {
        return employees;
    }

    public void setEmployees(List<Employees> employees) {
        this.employees = employees;
    }

    public List<Departments> getChildren() {
        return children;
    }

    public void setChildren(List<Departments> children) {
        this.children = children;
    }
}

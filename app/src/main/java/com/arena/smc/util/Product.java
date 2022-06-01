package com.arena.smc.util;

public class Product {
	  
	 String product_id = null;
	 String product_name = null;
	 String selected = "false";
	  
	 public Product(String product_id, String product_name, String selected) {
	  super();
	  this.product_id = product_id;
	  this.product_name = product_name;
	  this.selected = selected;
	 }
	  
	 public String getProductID() {
	  return product_id;
	 }
	 public void setProductID(String product_id) {
	  this.product_id = product_id;
	 }
	 public String getProductName() {
	  return product_name;
	 }
	 public void setProductName(String product_name) {
	  this.product_name = product_name;
	 }
	 
	 public String isSelected() {
	  return selected;
	 }
	 public void setSelected(String selected) {
	  this.selected = selected;
	 }
	  
	}

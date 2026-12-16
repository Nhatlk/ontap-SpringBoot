package com.edu.lab.dto;

//public class SystemOverview {
  public record SystemOverview(String systemName, String systemVersion, String systemStatus) {
    public SystemOverview(){
      this("Ontap System", System.getProperty("java.version"), "Running");
    }
  }
//}

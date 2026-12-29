package com.edu.lab.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Accounts")
public class Account {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY )
  private Integer id;

  @Column(name = "username", columnDefinition = "NVACHAR(50)", nullable = false , unique =  true)
  private String username;

  @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "fullname", columnDefinition = "NVARCHAR(100)", nullable = false)
    private String fullname;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "role", columnDefinition = "NVARCHAR(20)", nullable = false)
    private String role; // ADMIN / CONSULTANT / STUDENT

    @Column(name = "active", nullable = false)
    private Boolean active;

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    public boolean isConsultant() {
        return "CONSULTANT".equalsIgnoreCase(this.role);
    }
}

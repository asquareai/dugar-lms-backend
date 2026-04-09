package com.dugar.dugarlms20.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "menus")
@Data
public class Menu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long menuId;

    private String menuName;
    private Long parentId; // Ensure this is exactly "parentId"
    private String urlPath;
    private String icon;
    private Integer displayOrder;
}
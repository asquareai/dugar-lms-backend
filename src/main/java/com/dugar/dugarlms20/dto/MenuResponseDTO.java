package com.dugar.dugarlms20.dto;

import lombok.Data;
import java.util.List;

@Data
public class MenuResponseDTO {
    private Long menuId;
    private String menuName;
    private String urlPath;
    private String icon;
    private List<MenuResponseDTO> subMenus;
    private PermissionsDTO permissions;

    @Data
    public static class PermissionsDTO {
        private boolean canView;
        private boolean canAdd;
        private boolean canEdit;
        private boolean canDelete;
    }
}
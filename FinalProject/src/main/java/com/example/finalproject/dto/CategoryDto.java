package com.example.finalproject.dto;

import com.example.finalproject.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString
public class CategoryDto {
    private Long id;
    private String name;
    private Long parentId;

    public static CategoryDto createCategoryDto(Category category) {
        Long categoryParentId = null;
        if (category.getParent() != null) {
            categoryParentId = category.getParent().getId();
        }
        return new CategoryDto(
                category.getId(),
                category.getName(),
                categoryParentId
        );
    }
}

package com.project.SpringQuizApp1.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RightResponse {

    private Integer id;

    private String response;
}
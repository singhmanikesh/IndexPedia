package com.wikisearch.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
public class Document {
    private int id;
    private String title;
    private String text;


}

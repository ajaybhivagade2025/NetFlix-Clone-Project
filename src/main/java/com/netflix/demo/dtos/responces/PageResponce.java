package com.netflix.demo.dtos.responces;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResponce<T> {

    private List<T> content;
    private long totoalElementes;
    private long totoalPage;
    private int number;
    private int size;

}

package com.netflix.demo.util;

import com.netflix.demo.dtos.responces.PageResponce;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.List;
import java.util.function.Function;

public class PaginationUtils{

    private PaginationUtils(){

    }

    public static org.springframework.data.domain.Pageable createPageRequest(int page,int size,String sortBy){
        return PageRequest.of(page,size, Sort.by(Sort.Direction.DESC,sortBy));
    }
    public static org.springframework.data.domain.Pageable createPageRequest(int page, int size){
        return PageRequest.of(page,size);
    }
    public static <T,R> PageResponce<R> toPageResponce(Page<T> page, Function<T,R>mapper){
        List<R> content=page.getContent().stream().map(mapper).toList();

        return new PageResponce<>(content,page.getTotalPages(),page.getNumber(),page.getSize(), page.getNumberOfElements());
    }

    public static <R> PageResponce<R> toPageResponse(Page<?> page,List<R> mappedContent){
        return new PageResponce<>(
                mappedContent,
                page.getTotalElements(),
               page.getTotalPages(),
                page.getNumber(),
                page.getSize()
        );
    }



}

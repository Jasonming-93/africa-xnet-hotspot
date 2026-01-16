package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class PageResponse<T> {
    private long total;       // 总记录数
    private int pages;        // 总页数
    private List<T> data;     // 当前页数据

    public PageResponse(long total, int pages, List<T> data) {
        this.total = total;
        this.pages = pages;
        this.data = data;
    }
}

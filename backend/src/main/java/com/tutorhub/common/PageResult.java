package com.tutorhub.common;

import lombok.Data;

import java.util.List;

/**
 * 分页结果
 */
@Data
public class PageResult<T> {

    private long total;

    private List<T> list;

    private PageResult() {
    }

    public static <T> PageResult<T> of(long total, List<T> list) {
        PageResult<T> r = new PageResult<>();
        r.total = total;
        r.list = list;
        return r;
    }
}

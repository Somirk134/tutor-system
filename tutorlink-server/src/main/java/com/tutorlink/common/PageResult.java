package com.tutorlink.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

/**
 * 分页响应体 {list, total}
 */
@Data
public class PageResult<T> {

    private List<T> list;
    private long total;

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> r = new PageResult<>();
        r.list = page.getRecords();
        r.total = page.getTotal();
        return r;
    }

    public static <T> PageResult<T> of(List<T> list, long total) {
        PageResult<T> r = new PageResult<>();
        r.list = list;
        r.total = total;
        return r;
    }
}

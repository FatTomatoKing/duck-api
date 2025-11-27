package com.ebusiness.mp.mybatis;

import com.baomidou.mybatisplus.core.metadata.IPage;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Data;

@Data
public final class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 4844284098660612408L;

    private List<T> list;

    private Long total;

    public PageResult() {
    }

    public PageResult(List<T> list, Long total) {
        this.list = list;
        this.total = total;
    }

    public PageResult(Long total) {
        this.list = new ArrayList<>();
        this.total = total;
    }

    public PageResult(IPage<T> ipage) {
        this(ipage.getRecords(), ipage.getTotal());
    }

    private List<T> safeGetList() {
        return Optional.ofNullable(getList()).orElseGet(Collections::emptyList);
    }

    public void forEach(Consumer<T> action) {
        safeGetList().forEach(action);
    }

    public PageResult<T> peek(Consumer<T> action) {
        forEach(action);
        return this;
    }

    public <R> PageResult<R> map(Function<T, R> mapper) {
        PageResult<R> pageVO = new PageResult<>();
        pageVO.setTotal(getTotal());
        pageVO.setList(safeGetList().stream().map(mapper).collect(Collectors.toList()));
        return pageVO;
    }

    public static <T> PageResult<T> of(List<T> list, Long total) {
        return new PageResult<>(list, total);
    }

    public static <T> PageResult<T> of(IPage<T> iPage) {
        PageResult<T> pageVO = new PageResult<>();
        pageVO.setTotal(iPage.getTotal());
        pageVO.setList(iPage.getRecords());
        return pageVO;
    }

    public static <T> PageResult<T> empty() {
        return new PageResult<>(0L);
    }

    public static <T> PageResult<T> empty(Long total) {
        return new PageResult<>(total);
    }

}

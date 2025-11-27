package com.ebusiness.rouyi.page;

import java.util.ArrayList;
import java.util.List;

/**
 * 内存分页工具类
 *
 * @author vz
 * @since 2025-10-24
 */
public class MemPageUtils {

    /**
     * 内存分页
     * @param dataList 完整数据集
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页条数
     * @return 分页后的数据
     */
    public static <T> List<T> page(List<T> dataList, int pageNum, int pageSize) {
        // 校验参数
        if (dataList == null || dataList.isEmpty()) {
            return new ArrayList<>();
        }
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize <= 0) {
            pageSize = 10; // 默认每页10条
        }

        // 计算起始和结束索引
        int total = dataList.size();
        int startIndex = (pageNum - 1) * pageSize;

        // 起始索引超过总条数，返回空集合
        if (startIndex >= total) {
            return new ArrayList<>();
        }

        // 结束索引不超过总条数
        int endIndex = Math.min(startIndex + pageSize, total);

        // 截取子列表（注意：subList是视图，如需独立集合可new ArrayList<>(subList)）
        return dataList.subList(startIndex, endIndex);
    }

}

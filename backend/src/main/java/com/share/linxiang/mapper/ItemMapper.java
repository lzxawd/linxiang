package com.share.linxiang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.share.linxiang.entity.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ItemMapper extends BaseMapper<Item> {

    /**
     * 分页查询分类下的可借用物品
     */
    @Select("SELECT * FROM item WHERE category_id = #{categoryId} AND status = 1 ORDER BY create_time DESC")
    IPage<Item> selectByCategory(Page<Item> page, @Param("categoryId") Long categoryId);

    /**
     * 分页关键字搜索可借用物品
     */
    @Select("SELECT * FROM item WHERE status = 1 AND (title LIKE CONCAT('%',#{keyword},'%') OR description LIKE CONCAT('%',#{keyword},'%')) ORDER BY create_time DESC")
    IPage<Item> searchByKeyword(Page<Item> page, @Param("keyword") String keyword);

    /**
     * 首页最新可借用物品
     */
    @Select("SELECT * FROM item WHERE status = 1 ORDER BY create_time DESC LIMIT #{limit}")
    java.util.List<Item> selectLatestAvailable(@Param("limit") int limit);
}

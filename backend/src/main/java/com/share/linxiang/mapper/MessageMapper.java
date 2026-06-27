package com.share.linxiang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.share.linxiang.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 查询某订单的聊天消息（type=4），按时间正序
     */
    @Select("SELECT * FROM message WHERE related_id = #{orderId} AND type = 4 ORDER BY create_time ASC")
    List<Message> selectChatMessages(@Param("orderId") Long orderId);

    /**
     * 将某订单下发给指定用户的所有未读聊天消息标为已读
     */
    @Update("UPDATE message SET is_read = 1 WHERE related_id = #{orderId} AND user_id = #{userId} AND type = 4 AND is_read = 0")
    void markChatAsRead(@Param("orderId") Long orderId, @Param("userId") Long userId);

    /**
     * 获取用户参与聊天的所有订单ID列表（有 type=4 消息的订单）
     */
    @Select("SELECT DISTINCT related_id FROM message WHERE (user_id = #{userId} OR sender_id = #{userId}) AND type = 4 AND related_id IS NOT NULL")
    List<Long> selectChatOrderIds(@Param("userId") Long userId);

    /**
     * 获取某订单最新一条聊天消息
     */
    @Select("SELECT * FROM message WHERE related_id = #{orderId} AND type = 4 ORDER BY create_time DESC LIMIT 1")
    Message selectLatestChatMessage(@Param("orderId") Long orderId);

    /**
     * 统计用户在某订单的未读聊天消息数
     */
    @Select("SELECT COUNT(*) FROM message WHERE related_id = #{orderId} AND user_id = #{userId} AND type = 4 AND is_read = 0")
    Integer countUnreadChat(@Param("orderId") Long orderId, @Param("userId") Long userId);

    /**
     * 统计用户所有未读聊天消息总数
     */
    @Select("SELECT COUNT(*) FROM message WHERE user_id = #{userId} AND type = 4 AND is_read = 0")
    Integer countTotalUnreadChat(@Param("userId") Long userId);
}

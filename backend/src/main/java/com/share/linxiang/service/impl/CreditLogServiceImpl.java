package com.share.linxiang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.linxiang.entity.CreditLog;
import com.share.linxiang.mapper.CreditLogMapper;
import com.share.linxiang.service.CreditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CreditLogServiceImpl implements CreditLogService {

    @Autowired
    private CreditLogMapper creditLogMapper;

    @Override
    public List<CreditLog> getCreditLogs(Long userId) {
        LambdaQueryWrapper<CreditLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CreditLog::getUserId, userId)
               .orderByDesc(CreditLog::getCreateTime);
        return creditLogMapper.selectList(wrapper);
    }
}

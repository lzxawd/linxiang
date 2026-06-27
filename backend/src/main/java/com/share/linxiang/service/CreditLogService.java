package com.share.linxiang.service;

import com.share.linxiang.entity.CreditLog;
import java.util.List;

public interface CreditLogService {
    List<CreditLog> getCreditLogs(Long userId);
}

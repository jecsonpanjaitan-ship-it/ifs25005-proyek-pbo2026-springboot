package org.delcom.jeckspringbootulos.domain.repository;

import java.util.List;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;

public interface IUlosLogRepository extends IRepository<UlosLog, Integer> {

    List<UlosLog> findByUlosId(Integer ulosId);

    List<UlosLog> findByUserId(Integer userId);
}

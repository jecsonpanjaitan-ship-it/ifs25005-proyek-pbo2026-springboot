package org.delcom.jeckspringbootulos.domain.repository;

import java.util.List;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;

public interface IUlosRepository extends IRepository<Ulos, Integer> {

    List<Ulos> search(String nameQuery, String type, UlosCondition condition);
}
